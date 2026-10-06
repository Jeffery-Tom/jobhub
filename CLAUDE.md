# xm-pro-v2 项目约定与关键决策

BOSS直聘类招聘平台。作者是大三学生，目标「中小厂实习简历项目」。要求：需求不要太高、能本地跑通、可演示。

## 技术栈（已定，不要改）

- **后端**：Spring Boot 3.5.7 + Java 21 + Maven + MyBatis 3.0.3（注解 + XML）+ MySQL 8 + Redis + JWT（jjwt 0.12.3）+ PageHelper。无 Spring Security（自建拦截器）。
- **前端**：Vue 3 + Vite + Element Plus + Pinia + Axios + Vue Router + ECharts。
- **AI 服务**：Python FastAPI + **LangChain + LangGraph** + DeepSeek（OpenAI 兼容，`base_url` 指向 DeepSeek）+ Chroma 向量库 + bge-small-zh-v1.5 embedding。不用 Ollama（本地模型）、不用 pgvector（业务用 MySQL）。

## 架构

- **Java（唯一业务入口/鉴权网关）+ Python（AI agent）双服务**。
- 数据流：前端 Vue3(5173) → `/api/*` → Vite proxy → Java(9060)。AI 走 Java `/ai/search` → RestTemplate → Python(8000) `/ai/search`。
- Python 不直连 MySQL：`POST /index/rebuild` 用 httpx 调 Java `GET /position/all` 拉全量上架职位建索引。

## AI 三件套（LangChain/LangGraph）

1. AI 搜索 = RAG 问答（LangChain 链：embed → Chroma 检索 top-K → 拼 prompt → DeepSeek 生成 + 来源）。
2. AI 模拟面试 = LangGraph 状态机（多轮追问）。
3. AI 求职小助手（简历优化/推荐公司/面试 FAQ）= LangGraph 多工具 agent。

首版只做 AI 搜索（非流式）；模拟面试、小助手留扩展位。

## 文件存储 / 简历 / 数据

- 文件上传：**本地磁盘** `uploads/` 目录 + 静态映射 `/uploads/**`。
- 简历：**在线结构化简历（user 表字段）+ 附件 PDF（`resume_file` 字段）**。

## 已定优化项

- 参数校验 + DTO 分层（`spring-boot-starter-validation`）。
- 数据看板（ECharts）：`/stats/hr`（职位浏览/投递）、`/stats/seeker`（投递状态分布）。

## 明确不做（避免过度设计）

- Docker、单元测试、Swagger、SSE 流式（后续扩展位）、Spring Security。

## 代码约定（已核实）

- 统一返回 `Result{code:String, msg, data:Object}`，成功 code="200"，失败抛 `CustomException(code,msg)`，`GlobalExceptionHandler` 统一处理。
- Service 无接口+Impl，直接 `@Service` + `@Resource` 注入 Mapper。
- 鉴权：`LoginInterceptor` 拦 `/**`，token 在 `Authorization: Bearer xxx`；`UserContext.get()` 取 userId、`getRole()` 取 SEEKER/HR。**新增公开接口要在 `WebConfig.excludePathPatterns` 加路径；需登录接口默认被拦、不用加**。
- Mapper：简单 SQL 用 `@Select/@Update` 注解，联表/动态/insert 写 `resources/mapper/*.xml`（驼峰参数、`useGeneratedKeys` 回填 id）。
- 联表查公司名：`p.*, c.name as company_name` → 映射 `Position.companyName`。
- VO 放 `com.tom.xmprov2.entity.Vo` 包（已有 `LoginVO`）。
- 端口：Java 9060、前端 5173、Python 8000。

## 开发流程（重要）

- **按阶段推进，每完成一个阶段就停下与用户核对，不一口气全做完。**
- 方案有多个可行选择或用户没明说时，先问（AskUserQuestion），不自作主张。
- 省 token：短会话、聚焦任务、只读必要文件、写完不回显大段代码。
