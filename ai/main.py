"""FastAPI AI 服务：提供 RAG 搜索 + 索引重建。

启动：uvicorn main:app --port 8000
"""
from fastapi import FastAPI
from pydantic import BaseModel

import rag

app = FastAPI(title="xm-pro-v2 AI 服务")


class SearchReq(BaseModel):
    query: str


@app.get("/")
def health():
    return {"status": "ok", "service": "xm-pro-v2-ai"}


@app.post("/ai/search")
def ai_search(req: SearchReq):
    """RAG 搜索：Java 端 /ai/search 转发到这里"""
    return rag.search(req.query)


@app.post("/index/rebuild")
def index_rebuild():
    """重建索引：调 Java GET /position/all 拉全量上架职位，embed 后写入 Chroma"""
    count = rag.rebuild_index()
    return {"code": "200", "msg": f"索引重建完成，共 {count} 条职位", "count": count}
