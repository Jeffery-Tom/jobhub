# JobHub 直聘平台

仿 BOSS 直聘的双角色招聘平台，支持求职者投递简历、HR 发布职位与处理投递的全流程，并内置 **AI 简历分析 Agent**（7 Agent 协作 + 联网搜索 + SSE 流式报告）。

## 技术栈

- Spring Boot 3.5.7 + Java 21
- MyBatis 3.0.3 + MySQL 8
- Redis（Spring Data Redis）
- JWT（jjwt 0.12.3）
- BCrypt 密码加密
- PageHelper 分页
- Lombok
- **微服务架构**：Java 主服务 + Python AI 服务（FastAPI + LangChain + DeepSeek + MCP）分离部署
- **前端**：Vue 3 + Vite + Element Plus + Vue Router + Axios + ECharts

## 功能模块

| 模块 | 说明 |
|---|---|
| 用户 | 双角色注册登录（SEEKER 求职者 / HR 招聘者），JWT 鉴权 |
| 公司 | 公司 CRUD，HR 与公司绑定，浏览量统计 |
| 职位 | 职位发布、分页列表、条件筛选、上下架 |
| 投递 | 投递简历、状态流转、防重复投递 |
| 简历 | 求职者简历信息维护、文件（头像/简历）上传、HR 细粒度查看求职者简历 |
| AI 简历分析 | 上传 PDF 简历，7 个 AI Agent 协作产出四维度评分报告（SSE 流式），支持历史记录 |

## 核心设计

**1. JWT 无状态鉴权**
登录成功后签发 token（payload 携带 userId 与 role），请求经拦截器校验签名与有效期，解析出的用户信息存入 ThreadLocal，业务层随时取用，请求结束后清理避免线程复用导致串号。

**2. 密码安全**
使用 BCrypt 加盐哈希存储，慢哈希 + 随机盐，防彩虹表与暴力破解。

**3. 水平越权防护**
用户身份一律从 token 解析（UserContext），不信任前端传参；修改/删除操作校验数据归属，HR 只能操作自己的公司与职位。

**4. 投递幂等**
数据库唯一索引 `(user_id, position_id)` 保证同一用户对同一职位只能有一条记录，捕获 `DuplicateKeyException` 返回友好提示，解决并发下"先查后插"的竞态问题；插入记录与投递数自增由 `@Transactional` 保证一致性。

**5. 投递状态机**
预定义合法流转路径（待处理→已查看→邀约面试/不合适），非法流转直接拒绝，避免业务数据错乱。

**6. Redis 缓存**
职位详情采用 Cache-Aside 模式：读时先缓存后数据库，写时先更新数据库再删除缓存。空值缓存防缓存穿透，随机过期时间防缓存雪崩。

**7. AI 简历分析 Agent（多智能体 + MCP + SSE）**
用户上传 PDF 简历后，Python 侧 7 个 Agent 分 4 阶段协作：①解析（PDF → 结构化 JSON）→ ②市场调研 / ③项目审查（STAR 法则）/ ⑤排版审查（三者并行，asyncio）→ ④技能匹配（对标联网搜索到的岗位要求）→ ⑥四维评分（完整性 25% / 专业性 30% / 匹配度 30% / 排版 15%）→ ⑦总编汇总裁决。
联网搜索通过**自建 MCP Server** 暴露 `web_search`（百度）/ `web_fetch` 两个 Tool，搜索失败静默降级、不中断分析；每个阶段进度经 SSE 实时推给前端，用户等待时间 ≈ 最慢 Agent 而非全部之和。
Java 侧只做鉴权网关与 SSE 逐帧转发（SseEmitter），Python 不连 MySQL；分析结果持久化在 `resume_analysis` 表，前端收到 `done` 事件后回传入库。上传、查看、越权全部校验归属。

## 数据库

核心表：`user`、`company`、`position`、`application`、`resume_analysis`，完整建表脚本见 [schema.sql](./schema.sql)；已有库增量升级见 [db_resume_analysis.sql](./db_resume_analysis.sql)

`application` 表建有唯一索引，是投递幂等的基础：

```sql
ALTER TABLE application ADD UNIQUE KEY uk_user_position (user_id, position_id);
```

## 实测数据

本机环境（预热后多轮取平均，使用 Apifox 测试）：

| 指标 | 数值 |
|---|---|
| 职位详情接口（查询数据库）平均响应时间 | 19 ms |
| 职位详情接口（命中 Redis 缓存）平均响应时间 | 6 ms |
| 性能提升 | 约 68% |
| 缓存命中率 | 88%+ |

> 测试方法：先预热排除 JVM 冷启动影响，再通过删除缓存构造"查库路径"，两种路径各请求 5 次后取平均对比。

## 项目结构

```
com.tom.xmprov2
├── common        # Result 统一响应、工具类
├── config        # WebConfig（拦截器注册、跨域配置）
├── controller    # 接口层
├── service       # 业务逻辑层
├── mapper        # 数据访问接口
├── entity        # 实体与 VO
├── exception     # 自定义异常与全局异常处理
├── interceptor   # JWT 登录拦截器
└── utils         # JwtUtil、UserContext（ThreadLocal）
ai/               # Python AI 微服务（FastAPI + LangChain + DeepSeek + MCP，7 Agent 流水线）
frontend/         # Vue 3 前端（上传页 / 报告页 / 历史记录）
```

## 快速开始

1. 创建数据库并导入表结构

```bash
mysql -u root -p -e "CREATE DATABASE job_hub DEFAULT CHARSET utf8mb4;"
mysql -u root -p job_hub < schema.sql
```

2. 修改 `src/main/resources/application.yml` 中的数据库连接、Redis 密码与 `jwt.secret`

3. 启动 Redis，运行 `XmProV2Application`

## Linux 部署

1. 打包

```bash
mvn clean package -DskipTests
```

2. 上传 jar 与建表脚本到服务器

```bash
scp target/xm-pro-v2-0.0.1-SNAPSHOT.jar user@服务器IP:/home/user/
scp schema.sql user@服务器IP:/home/user/
```

3. 服务器安装运行环境并导入数据

```bash
sudo apt install -y openjdk-21-jre-headless mysql-server redis-server
mysql -u root -p -e "CREATE DATABASE job_hub DEFAULT CHARSET utf8mb4;"
mysql -u root -p job_hub < schema.sql
```

4. 后台启动，日志输出至 app.log

```bash
nohup java -jar xm-pro-v2-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
tail -f app.log
```

5. 访问 `http://服务器IP:9060/position/list` 验证是否部署成功

> 代码有更新时，重新执行打包、上传并重启服务即可。

## AI 服务（Python）

简历分析 Agent 由独立的 Python 微服务实现，需单独启动。

1. 进入 `ai/` 目录，创建虚拟环境并安装依赖

```bash
cd ai
python -m venv venv
.\venv\Scripts\Activate.ps1        # Windows PowerShell 激活
pip install -r requirements.txt
```

2. 配置密钥：复制 `ai/.env.example` 为 `ai/.env`，填入 `DEEPSEEK_API_KEY`（**不要提交 `.env`**，已加入 `.gitignore`）。

3. 启动服务

```bash
uvicorn main:app --port 8000
```

4. 测试分析（传入本地 PDF 路径）

```bash
curl.exe -N -X POST http://localhost:8000/analyze/resume -H "Content-Type: application/json" -d "{\"pdf_path\":\"D:/path/to/resume.pdf\",\"target_position\":\"Java后端实习生\"}"
```

> 正常使用走 Java 网关 `GET /api/resume/analyze/{id}`（带登录 token），Java 将 SSE 流逐帧转发给前端。
> MCP Server 可独立运行：`python mcp_server.py`（stdio 模式，暴露 web_search / web_fetch 两个 Tool）。

## 前端（Vue 3）

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173，已配置代理转发 /api、/user、/uploads 到 :9060
```

## 主要接口

| 方法 | 路径 | 说明 | 需要登录 |
|---|---|---|---|
| POST | `/user/register` | 注册（需传 role：SEEKER / HR） | 否 |
| POST | `/user/login` | 登录，返回 token | 否 |
| GET | `/user/me` | 获取当前登录用户 | 是 |
| POST | `/company` | 创建公司 | HR |
| GET | `/company/list` | 公司列表 | 否 |
| GET | `/company/detail/{id}` | 公司详情 | 否 |
| PUT | `/company` | 修改公司 | HR（本人） |
| DELETE | `/company/{id}` | 删除公司 | HR（本人） |
| GET | `/position/list` | 职位列表（分页 + 多条件筛选） | 否 |
| GET | `/position/detail/{id}` | 职位详情（Redis 缓存） | 否 |
| POST | `/position` | 发布职位 | HR |
| PUT | `/position` | 修改职位 | HR（本人） |
| PUT | `/position/status/{id}/{status}` | 职位上下架 | HR（本人） |
| DELETE | `/position/{id}` | 删除职位 | HR（本人） |
| POST | `/application/{positionId}` | 投递简历 | SEEKER |
| GET | `/application/my` | 我投的职位 | SEEKER |
| GET | `/application/received` | 我收到的投递 | HR |
| PUT | `/application/status/{id}/{status}` | 处理投递（状态流转） | HR（本人） |
| PUT | `/user/profile` | 更新个人简历信息（仅本人，防篡改） | 是 |
| GET | `/user/resume/{userId}` | HR 查看求职者简历（细粒度越权校验） | HR |
| POST | `/upload` | 文件上传（头像/Logo/简历，扩展名白名单 + 大小限制） | 是 |
| GET | `/position/all` | 全量上架职位 | 否 |
| POST | `/api/resume/upload` | 上传 PDF 简历（multipart，≤5MB） | 是 |
| GET | `/api/resume/analyze/{id}` | 触发分析，SSE 流式返回（step/result/done/error） | 是（本人） |
| POST | `/api/resume/report/{id}` | 保存最终报告（前端收到 done 后回传） | 是（本人） |
| GET | `/api/resume/reports` | 我的历史分析记录 | 是 |
| GET | `/api/resume/report/{id}` | 单条分析详情（含报告） | 是（本人） |

> 以下为 Python AI 服务（:8000）暴露的接口：

| 方法 | 路径（Python:8000） | 说明 |
|---|---|---|
| POST | `/analyze/resume` | 7 Agent 简历分析，SSE 流式返回 |
| GET | `/health` | 健康检查 |
