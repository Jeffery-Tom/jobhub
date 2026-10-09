# AI 服务（AI 搜索 / RAG）

Java 负责业务与鉴权，AI 检索问答在这个独立的 Python 服务里跑。

数据流：前端 → Java `/ai/search` → Python `/ai/search`；建索引时 Python `/index/rebuild` → Java `GET /position/all`。

## 技术栈

- FastAPI + LangChain（RAG 链）+ Chroma 向量库
- DeepSeek（OpenAI 兼容）+ bge-small-zh-v1.5 本地 embedding

## 本地跑通

1. 建虚拟环境装依赖（首次装 torch 较久）

```bash
cd ai
python -m venv venv
# Windows:
venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

pip install -r requirements.txt
```

2. 配置（国内先设 HuggingFace 镜像，否则下模型会超时）

```bash
# Windows:
set HF_ENDPOINT=https://hf-mirror.com
# Linux/Mac:
export HF_ENDPOINT=https://hf-mirror.com

# 复制配置并填 key
copy .env.example .env   # Linux/Mac: cp .env.example .env
```

编辑 `.env`，把 `DEEPSEEK_API_KEY` 换成真实 key。

3. 启动服务

```bash
uvicorn main:app --port 8000
```

4. 建索引（首次或职位有变化时执行一次）

```bash
curl -X POST http://localhost:8000/index/rebuild
```

5. 测试搜索

```bash
curl -X POST http://localhost:8000/ai/search -H "Content-Type: application/json" -d "{\"query\":\"北京有哪些 Java 实习岗\"}"
```

返回 `{answer, sources}`。Java 端统一入口是 `GET http://localhost:9060/ai/search?query=...`。

## 后续扩展位

- 模拟面试：LangGraph 状态机（多轮追问）
- 求职小助手：LangGraph 多工具 agent（简历优化/推荐公司/面试 FAQ）
