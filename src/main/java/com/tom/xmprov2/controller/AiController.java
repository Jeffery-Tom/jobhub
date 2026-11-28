package com.tom.xmprov2.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.common.UserContext;
import com.tom.xmprov2.dto.ResumeAnalysisDTO;
import com.tom.xmprov2.entity.ResumeAnalysis;
import com.tom.xmprov2.entity.Vo.ResumeReportVO;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.ResumeAnalysisMapper;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 简历分析 Agent 入口。
 * Java 负责：文件落地 + 记录存取 + 鉴权归属校验 + 把 Python 的 SSE 流转发回前端。
 * AI 逻辑全在 Python（8000），Python 不连 MySQL。
 */
@RestController
@RequestMapping("/api/resume")
public class AiController {

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private ResumeAnalysisMapper resumeAnalysisMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Value("${ai.python.base-url}")
    private String pythonBaseUrl;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB

    /** SSE 代理是阻塞读流，放固定大小线程池：不占 Tomcat 请求线程，也避免无界线程耗尽资源 */
    private final ExecutorService executor = Executors.newFixedThreadPool(8);

    // ==================== 上传 ====================

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file,
                         @Valid @ModelAttribute ResumeAnalysisDTO dto) {
        if (file == null || file.isEmpty()) {
            throw new CustomException("400", "请选择要上传的简历文件");
        }

        // 只收 PDF（解析器只支持 PDF 文字层）
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!"pdf".equals(ext)) {
            throw new CustomException("400", "简历仅支持 PDF 格式");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new CustomException("400", "文件大小不能超过 5MB");
        }

        // UUID 重命名落盘到 uploads/resume/
        String filename = UUID.randomUUID().toString().replace("-", "") + ".pdf";
        File dir = new File(uploadDir, "resume");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dir.toPath().resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new CustomException("500", "文件上传失败");
        }

        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setUserId(UserContext.get().longValue());
        analysis.setOriginalFile("resume/" + filename);
        analysis.setTargetPosition(dto.getTargetPosition() == null ? "" : dto.getTargetPosition());
        analysis.setStatus("UPLOADED");
        resumeAnalysisMapper.insert(analysis);

        return Result.success(Map.of("id", analysis.getId()));
    }

    // ==================== 分析（SSE 代理） ====================

    @GetMapping("/analyze/{id}")
    public SseEmitter analyze(@PathVariable Long id) {
        ResumeAnalysis analysis = getOwned(id);

        // 转成绝对路径给 Python（两个进程工作目录不同）
        String pdfPath = new File(uploadDir, analysis.getOriginalFile()).getAbsolutePath();
        resumeAnalysisMapper.updateStatus(id, "ANALYZING");

        // 超时 10 分钟（正常分析 20-60 秒）
        SseEmitter emitter = new SseEmitter(10 * 60 * 1000L);
        executor.execute(() -> streamFromPython(analysis, pdfPath, emitter));
        return emitter;
    }

    /** 阻塞线程：读 Python 的 SSE 流，按帧解析后原样转发给前端 */
    private void streamFromPython(ResumeAnalysis analysis, String pdfPath, SseEmitter emitter) {
        try {
            RequestCallback callback = request -> {
                request.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                objectMapper.writeValue(request.getBody(), Map.of(
                        "pdf_path", pdfPath,
                        "target_position", analysis.getTargetPosition() == null
                                ? "" : analysis.getTargetPosition()));
            };

            restTemplate.execute(pythonBaseUrl + "/analyze/resume", HttpMethod.POST, callback, response -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.getBody(), StandardCharsets.UTF_8))) {
                    String eventName = "message";
                    StringBuilder data = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isEmpty()) {
                            emitFrame(emitter, eventName, data);
                            handleFrame(analysis, eventName, data);
                            eventName = "message";
                            data.setLength(0);
                        } else if (line.startsWith("event:")) {
                            eventName = line.substring(6).trim();
                        } else if (line.startsWith("data:")) {
                            if (data.length() > 0) {
                                data.append('\n');
                            }
                            data.append(line.substring(5).trim());
                        }
                    }
                    emitFrame(emitter, eventName, data); // 兜底：结尾没空行的残帧
                    handleFrame(analysis, eventName, data);
                }
                return null;
            });
            emitter.complete();
        } catch (Exception e) {
            // Python 没启动 / 中途挂掉；前端已断开时 send 会抛 IOException，同样走到这里
            resumeAnalysisMapper.updateStatus(analysis.getId(), "FAILED");
            try {
                emitter.send(SseEmitter.event().name("error")
                        .data("{\"message\":\"AI 服务不可用，请确认 Python 服务已启动\"}"));
                emitter.complete();
            } catch (Exception ignored) {
                emitter.completeWithError(e);
            }
        }
    }

    private void emitFrame(SseEmitter emitter, String eventName, StringBuilder data) throws IOException {
        if (data.length() == 0) {
            return;
        }
        emitter.send(SseEmitter.event().name(eventName).data(data.toString()));
    }

    /** 按事件名处理：error 标记失败；done 自行解析 report 落库，不再依赖前端回传 */
    private void handleFrame(ResumeAnalysis analysis, String eventName, StringBuilder data) {
        if ("error".equals(eventName)) {
            resumeAnalysisMapper.updateStatus(analysis.getId(), "FAILED");
        } else if ("done".equals(eventName)) {
            try {
                Map<?, ?> frame = objectMapper.readValue(data.toString(), Map.class);
                if (frame.get("report") instanceof Map<?, ?> report) {
                    persistReport(analysis, report);
                }
            } catch (Exception e) {
                // done 帧异常时标记失败，避免记录卡在 ANALYZING
                resumeAnalysisMapper.updateStatus(analysis.getId(), "FAILED");
            }
        }
    }

    // ==================== 报告存取 ====================

    /** 前端收到 done 事件后把最终报告提交过来（Java 已在 done 帧落库，这里作兜底/幂等重写） */
    @PostMapping("/report/{id}")
    public Result saveReport(@PathVariable Long id, @RequestBody Map<String, Object> report) {
        persistReport(getOwned(id), report);
        return Result.success();
    }

    /** 解析 report 的四维评分并落库，状态置 DONE */
    private void persistReport(ResumeAnalysis analysis, Map<?, ?> report) {
        analysis.setReportJson(toJson(report));
        Object scoresObj = report.get("scores");
        if (scoresObj instanceof Map<?, ?> scores) {
            analysis.setScoreTotal(toDouble(scores.get("total")));
            analysis.setScoreCompleteness(toDouble(scores.get("completeness")));
            analysis.setScoreProfessional(toDouble(scores.get("professional")));
            analysis.setScoreMatch(toDouble(scores.get("match")));
            analysis.setScoreLayout(toDouble(scores.get("layout")));
        }
        resumeAnalysisMapper.updateReport(analysis);
    }

    /** 当前用户的历史分析记录（不含报告正文） */
    @GetMapping("/reports")
    public Result reports() {
        List<ResumeReportVO> list = new ArrayList<>();
        for (ResumeAnalysis a : resumeAnalysisMapper.selectByUserId(UserContext.get().longValue())) {
            list.add(toVO(a, false));
        }
        return Result.success(list);
    }

    /** 单条分析详情（含完整报告） */
    @GetMapping("/report/{id}")
    public Result report(@PathVariable Long id) {
        return Result.success(toVO(getOwned(id), true));
    }

    // ==================== 私有工具 ====================

    /** 按 id 查记录并校验归属（水平越权防护：只能操作自己的分析） */
    private ResumeAnalysis getOwned(Long id) {
        ResumeAnalysis analysis = resumeAnalysisMapper.selectById(id);
        if (analysis == null) {
            throw new CustomException("404", "分析记录不存在");
        }
        if (!analysis.getUserId().equals(UserContext.get().longValue())) {
            throw new CustomException("403", "无权访问该分析记录");
        }
        return analysis;
    }

    private ResumeReportVO toVO(ResumeAnalysis a, boolean withReport) {
        ResumeReportVO vo = new ResumeReportVO();
        vo.setId(a.getId());
        vo.setTargetPosition(a.getTargetPosition());
        vo.setStatus(a.getStatus());
        vo.setScoreTotal(a.getScoreTotal());
        vo.setScoreCompleteness(a.getScoreCompleteness());
        vo.setScoreProfessional(a.getScoreProfessional());
        vo.setScoreMatch(a.getScoreMatch());
        vo.setScoreLayout(a.getScoreLayout());
        vo.setCreatedAt(a.getCreatedAt());
        if (withReport && a.getReportJson() != null) {
            try {
                vo.setReport(objectMapper.readValue(a.getReportJson(), Object.class));
            } catch (Exception e) {
                vo.setReport(a.getReportJson());
            }
        }
        return vo;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new CustomException("500", "报告格式错误");
        }
    }

    private Double toDouble(Object v) {
        return v instanceof Number n ? n.doubleValue() : null;
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}
