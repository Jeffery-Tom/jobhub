# JobHub AI 2.0 · 简历分析 Agent

独立 Python 微服务（FastAPI + LangChain + DeepSeek），7 个 Agent 分 4 阶段协作分析 PDF 简历，SSE 流式输出四维度评分报告。

## 架构

```
前端/Java:9060 ──POST /analyze/resume──▶ 本服务 :8000
                     （SSE 逐帧转发）       │
                                            ▼
                          ┌─────────────────────────────┐
                          │ 阶段1（串行） ①解析Agent       │
                          │ 阶段2（并行） ②市场调研        │
                          │              ③项目审查        │
                          │              ⑤排版审查        │
                          │ 阶段3（串行） ④技能匹配        │
                          │ 阶段4（串行） ⑥评分 → ⑦总编   │
                          └─────────────────────────────┘
```

- **联网搜索**：阶段 2 的市场调研 Agent 调用 `mcp_server.py` 暴露的 LangChain Tool（`web_search` 百度、`web_fetch` 抓正文）获取目标岗位要求与优秀简历范例；搜索/抓取失败静默降级，流程不中断。
- **持久化**：本服务不连数据库。Java 负责文件落盘与报告入库：Java 在转发流时收到 `done` 帧即自行解析落库，前端收到 `done` 后的 POST 仅作幂等兜底。

## 目录结构

```
ai/
├── main.py               # FastAPI 入口：POST /analyze/resume（SSE）、GET /health
├── config.py             # .env 配置（DeepSeek key/base/model/temperature）
├── mcp_server.py         # MCP Server：web_search / web_fetch 两个 Tool
│                         # 另提供 LangChain @tool 包装（进程内直调用）
├── agent/
│   ├── prompts.py        # 7 个 Agent 的 Prompt 模板
│   └── orchestrator.py   # 4 阶段流水线（async generator，yield SSE 事件）
├── tools/
│   ├── pdf_parser.py     # pdfplumber 提取 PDF 纯文本（扫描版报错，不引 OCR）
│   ├── search.py         # baidusearch 封装
│   └── web_fetch.py      # httpx + BeautifulSoup 提取网页正文
└── services/
    └── llm.py            # ChatDeepSeek 工厂
```

## 启动

```bash
cd ai
python -m venv venv
.\venv\Scripts\Activate.ps1     # Windows 激活
pip install -r requirements.txt
copy .env.example .env           # 填入 DEEPSEEK_API_KEY
uvicorn main:app --port 8000
```

## SSE 事件协议

```
event: step     data: {"step": "parsing", "stage": "1/4", "message": "正在解析简历..."}
event: result   data: {"step": "market_research", "content": {...}}
event: done     data: {"report": {"summary", "highlights", "suggestions", "scores", "details"}}
event: error    data: {"message": "..."}
```

`step` 的取值：`parsing / market_research / project_review / layout_audit / skill_match / scoring / editing`。

## 测试

```bash
# 服务健康
curl.exe http://localhost:8000/health

# 直接分析（SSE 流）
curl.exe -N -X POST http://localhost:8000/analyze/resume ^
  -H "Content-Type: application/json" ^
  -d "{\"pdf_path\":\"D:/path/to/resume.pdf\",\"target_position\":\"Java后端实习生\"}"

# MCP Server 独立运行（stdio）
python mcp_server.py
```

## 设计取舍

| 决策 | 原因 |
|------|------|
| LangChain Chain + asyncio，不用 LangGraph | 流程是直线流水线，无分支/循环/人工确认，LangGraph 过重 |
| 自建 MCP Server 但进程内走 @tool 直调 | 同进程走 stdio 协议零收益；MCP 版本保留给外部 Client 接入 |
| 不用本地向量库 | 岗位标准来自实时联网搜索，本地库覆盖不全且维护成本高 |
| 搜索失败降级而非中断 | 联网搜索是加分项，Prompt 中要求无参考时基于行业经验并标注 |
| LLM 输出宽松解析 + 总编兜底 | 非法 JSON 时把原始文本传给总编 Agent 重新组织，流水线不为格式问题中断 |
