package com.tom.xmprov2.controller;

import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@RestController
public class FileController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    // 允许上传的扩展名（图片 + 文档）
    private static final Set<String> ALLOWED_EXT = new HashSet<>(
            Arrays.asList("jpg", "png", "jpeg", "webp", "pdf", "doc", "docx"));

    private static final long MAX_SIZE = 5 * 1024 * 1024; // 5MB

    /** 上传文件（需登录），返回可访问的 URL 路径 */
    @PostMapping("/upload")
    public Result upload(@RequestParam(value = "file", required = false) MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CustomException("500", "请选择要上传的文件");
        }

        // 1. 校验扩展名（白名单，防上传 .jsp/.exe 等危险文件）
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".") + 1).toLowerCase();
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new CustomException("500", "仅支持 jpg/png/jpeg/webp/pdf/doc/docx 格式");
        }

        // 2. 校验大小
        if (file.getSize() > MAX_SIZE) {
            throw new CustomException("500", "文件大小不能超过 5MB");
        }

        // 3. UUID 重命名：避免同名覆盖，也避免用用户原始文件名（防路径穿越）
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 4. 落盘
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dir.toPath().resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new CustomException("500", "文件上传失败");
        }

        // 5. 返回可访问 URL（WebConfig 已把 /uploads/** 映射到该目录）
        return Result.success("/uploads/" + filename);
    }
}
