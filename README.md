# JobHub 直聘平台

仿 BOSS 直聘的双角色招聘平台后端，支持求职者投递简历、HR 发布职位与处理投递的全流程。

## 技术栈

- Spring Boot 3.5.7 + Java 21
- MyBatis 3.0.3 + MySQL 8
- Redis（Spring Data Redis）
- JWT（jjwt 0.12.3）
- BCrypt 密码加密
- PageHelper 分页
- Lombok
- **微服务架构**：Java 主服务 + Python AI 服务（FastAPI + LangChain + Chroma + DeepSeek）分离部署

## 功能模块

| 模块 | 说明 |
|---|---|
| 用户 | 双角色注册登录（SEEKER 求职者 / HR 招聘者），JWT 鉴权 |
| 公司 | 公司 CRUD，HR 与公司绑定，浏览量统计 |
| 职位 | 职位发布、分页列表、条件筛选、上下架 |
| 投递 | 投递简历、状态流转、防重复投递 |
| 简历 | 求职者简历信息维护、文件（头像/简历）上传、HR 细粒度查看求职者简历 |
| AI 搜索 | 基于 RAG 的语义职位搜索，Java 网关转发至 Python 服务 |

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

**7. AI 智能搜索（RAG + 微服务）**
采用 Java + Python 微服务架构：Java 主服务提供 `/ai/search` 网关，通过 RestTemplate 转发至 Python(FastAPI) 服务；Python 侧基于 bge 向量嵌入将职位文本向量化存入 Chroma 向量库，检索 top-K 最相关职位作为上下文交由 DeepSeek 生成带引用的回答，规避大模型幻觉。职位更新通过 `/index/rebuild` 重建索引。Java 不碰 AI、Python 不碰数据库，职责隔离、故障互不波及。

## 数据库

核心表：`user`、`company`、`position`、`application`，完整建表脚本见 [schema.sql](./schema.sql)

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
ai/               # Python AI 微服务（FastAPI + LangChain + Chroma + DeepSeek）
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

AI 搜索由独立的 Python 微服务实现，需单独启动。

1. 进入 `ai/` 目录，创建虚拟环境并安装依赖

```bash
cd ai
python -m venv venv
.\venv\Scripts\Activate.ps1        # Windows PowerShell 激活
pip install -r requirements.txt    # 首次会下载 torch，耗时较长
```

2. 配置密钥：复制 `ai/.env.example` 为 `ai/.env`，填入 `DEEPSEEK_API_KEY`（**不要提交 `.env`**，已加入 `.gitignore`）。

3. 设置国内模型镜像（下载 bge 向量模型用，需在启动前的同一终端设置）

```powershell
$env:HF_ENDPOINT = "https://hf-mirror.com"
```

4. 启动服务并建索引（建索引前需先启动 Java 主服务 :9060）

```bash
uvicorn main:app --port 8000
# 另开终端调用建索引
curl.exe -X POST http://localhost:8000/index/rebuild
```

5. 测试搜索

```bash
curl.exe -X POST http://localhost:8000/ai/search -H "Content-Type: application/json" -d "{\"query\":\"南昌 Java 实习\"}"
```

> 也可直接访问 Java 网关：`GET http://localhost:9060/ai/search?query=南昌 Java 实习`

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
| GET | `/position/all` | 全量上架职位（供 AI 建索引拉取） | 否 |
| GET | `/ai/search` | AI 语义搜索网关（转发至 Python 服务） | 否 |

> 以下为 Python AI 服务（:8000）暴露的接口，由 Java 网关或前端直接调用：

| 方法 | 路径（Python:8000） | 说明 |
|---|---|---|
| POST | `/ai/search` | AI 语义搜索，返回 `{answer, sources}`（bge 向量检索 + DeepSeek 生成） |
| POST | `/index/rebuild` | 重建向量索引（拉取 Java 全量职位并向量化存入 Chroma） |
