"""JobHub AI 2.0 — 简历分析 Agent FastAPI 入口"""

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import StreamingResponse
from pydantic import BaseModel

from agent.orchestrator import analyze_resume

app = FastAPI(title="JobHub AI 2.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


class AnalyzeReq(BaseModel):
    pdf_path: str          # Java 存好文件后传来的本地路径
    target_position: str = ""


@app.post("/analyze/resume")
async def analyze(req: AnalyzeReq):
    """SSE 流式返回 7 Agent 分析结果。事件：step / result / done / error"""
    return StreamingResponse(
        analyze_resume(req.pdf_path, req.target_position),
        media_type="text/event-stream",
        headers={
            "Cache-Control": "no-cache",
            "X-Accel-Buffering": "no",   # 禁用 nginx 类代理缓冲，保证逐条推送
        },
    )


@app.get("/health")
def health():
    return {"status": "ok"}
