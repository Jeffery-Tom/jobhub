"""主编排：4 阶段 7 Agent 简历分析流水线。

一个 async generator，每完成一步 yield 一条 SSE 格式字符串：
    event: step    {"step": "...", "stage": "1/4", "message": "..."}
    event: result  {"step": "...", "content": {...}}
    event: done    {"report": {...}}
    event: error   {"message": "..."}

当前阶段 2 为串行（Step 7 再改为 asyncio 并行）。
"""

import asyncio
import json
import re
from typing import AsyncGenerator

from agent import prompts
from services.llm import get_llm
from tools.pdf_parser import PDFParseError, parse_pdf
from mcp_server import web_fetch_tool, web_search_tool


# ---------- 工具函数 ----------

def _sse(event: str, data: dict) -> str:
    return f"event: {event}\ndata: {json.dumps(data, ensure_ascii=False)}\n\n"


def _fill(template: str, **kwargs) -> str:
    """精确替换 {xxx} 占位符（字符串原样，其他类型转 JSON）。"""
    for key, value in kwargs.items():
        if not isinstance(value, str):
            value = json.dumps(value, ensure_ascii=False)
        template = template.replace("{" + key + "}", value)
    return template


def _extract_json(text: str):
    """从 LLM 输出中宽松地提取 JSON：去代码块围栏 → 直接解析 → 截取首尾花括号。"""
    text = text.strip()
    fence = re.search(r"```(?:json)?\s*(.*?)```", text, re.S)
    if fence:
        text = fence.group(1).strip()
    try:
        return json.loads(text)
    except Exception:
        start, end = text.find("{"), text.rfind("}")
        if start != -1 and end > start:
            try:
                return json.loads(text[start:end + 1])
            except Exception:
                pass
    return None


def _invoke_json(prompt: str, temperature: float) -> tuple[dict | None, str]:
    """调用 LLM，返回 (解析后的 JSON 或 None, 原始文本)。同步函数，调用方放线程里跑。"""
    llm = get_llm(temperature)
    try:
        resp = llm.bind(response_format={"type": "json_object"}).invoke(prompt)
    except Exception:
        # 模型/网关不支持 response_format 时降级为普通调用
        resp = llm.invoke(prompt)
    raw = resp.content if isinstance(resp.content, str) else str(resp.content)
    return _extract_json(raw), raw


def _search_context(target_position: str) -> str:
    """联网搜索目标岗位要求与优秀简历范例。失败静默降级为「无」。

    通过 mcp_server.py 暴露的 LangChain Tool 调用（MCP Server 的进程内包装），
    并对首条结果抓取正文做增强。
    """
    if not target_position:
        return "无"
    try:
        raw = web_search_tool.invoke(
            {"query": f"{target_position} 招聘要求 优秀简历 范例", "num": 5})
        results = json.loads(raw) if raw else []
    except Exception:
        results = []
    if not results:
        return "无"

    lines = [f"{i + 1}. {r.get('title', '')}：{r.get('snippet', '')}"
             for i, r in enumerate(results)]

    # 抓取首条结果正文做增强；抓取失败或命中反爬页时降级，仅保留摘要
    try:
        body = web_fetch_tool.invoke({"url": results[0].get("url", "")})
        if body and len(body) > 200 and "百度安全验证" not in body:
            lines.append(f"\n【首条结果正文摘要】{body[:500]}")
    except Exception:
        pass

    return "\n".join(lines)


async def _call(prompt: str, temperature: float) -> tuple[dict | None, str]:
    return await asyncio.to_thread(_invoke_json, prompt, temperature)


def _to_num(v):
    """把模型可能输出的数字/数字字符串统一成 float，失败返回 None。"""
    try:
        return float(v)
    except (TypeError, ValueError):
        return None


def _flatten_scores(scores) -> dict:
    """把评分统一成扁平 {total, completeness, professional, match, layout}。

    兼容两种结构：
    - 扁平（总编输出）：{total, completeness, professional, match, layout}
    - 嵌套（评分 Agent 输出）：{completeness: {score, reason}, ...}
    每个值统一转 float（兼容 "82.5" 这类字符串），无法转换的置 None。
    """
    if not isinstance(scores, dict):
        return {}
    flat = {}
    for key in ("completeness", "professional", "match", "layout"):
        v = scores.get(key)
        flat[key] = _to_num(v.get("score") if isinstance(v, dict) else v)
    flat["total"] = _to_num(scores.get("total"))
    return flat


# ---------- 主流水线 ----------

async def analyze_resume(
    pdf_path: str, target_position: str = ""
) -> AsyncGenerator[str, None]:
    target = target_position.strip() or "未指定（按通用互联网技术岗位标准分析）"

    # ===== 阶段 1：解析 =====
    yield _sse("step", {"step": "parsing", "stage": "1/4", "message": "正在解析简历..."})

    try:
        resume_text = await asyncio.to_thread(parse_pdf, pdf_path)
    except PDFParseError as e:
        yield _sse("error", {"message": str(e)})
        return
    except Exception as e:
        yield _sse("error", {"message": f"简历读取失败：{e}"})
        return

    resume_json, parse_raw = await _call(
        _fill(prompts.PARSE_PROMPT, resume_text=resume_text), 0.0
    )
    if resume_json is None:
        resume_json = {"raw": parse_raw}
    yield _sse("result", {"step": "parsing", "content": resume_json})

    # ===== 阶段 2：市场调研 / 项目审查 / 排版审查（三者并行） =====
    yield _sse("step", {"step": "market_research", "stage": "2/4",
                        "message": "正在联网搜索目标岗位要求与优秀简历范例..."})
    yield _sse("step", {"step": "project_review", "stage": "2/4",
                        "message": "正在用 STAR 法则审查项目经历..."})
    yield _sse("step", {"step": "layout_audit", "stage": "2/4",
                        "message": "正在审查简历排版与可读性..."})

    async def _run_market():
        search_ctx = await asyncio.to_thread(_search_context, target_position)
        return await _call(
            _fill(prompts.MARKET_PROMPT, target_position=target, search_results=search_ctx),
            0.3,
        )

    market_task = asyncio.create_task(_run_market())
    review_task = asyncio.create_task(
        _call(_fill(prompts.PROJECT_REVIEW_PROMPT, resume_json=resume_json), 0.3)
    )
    layout_task = asyncio.create_task(
        _call(_fill(prompts.LAYOUT_PROMPT, resume_text=resume_text), 0.3)
    )

    market_json, market_raw = await market_task
    yield _sse("result", {"step": "market_research",
                          "content": market_json if market_json is not None else market_raw})

    review_json, review_raw = await review_task
    yield _sse("result", {"step": "project_review",
                          "content": review_json if review_json is not None else review_raw})

    layout_json, layout_raw = await layout_task
    yield _sse("result", {"step": "layout_audit",
                          "content": layout_json if layout_json is not None else layout_raw})

    # ===== 阶段 3：技能匹配（依赖 ②③ 的输出） =====
    yield _sse("step", {"step": "skill_match", "stage": "3/4",
                        "message": "正在对标目标岗位的技能要求..."})
    match_json, match_raw = await _call(
        _fill(
            prompts.SKILL_MATCH_PROMPT,
            target_position=target,
            resume_json=resume_json,
            market_json=market_json if market_json is not None else market_raw,
        ),
        0.3,
    )
    yield _sse("result", {"step": "skill_match",
                          "content": match_json if match_json is not None else match_raw})

    # ===== 阶段 4：评分 → 总编 =====
    yield _sse("step", {"step": "scoring", "stage": "4/4", "message": "正在四维度评分..."})
    score_json, score_raw = await _call(
        _fill(
            prompts.SCORE_PROMPT,
            resume_json=resume_json,
            market_json=market_json if market_json is not None else market_raw,
            review_json=review_json if review_json is not None else review_raw,
            match_json=match_json if match_json is not None else match_raw,
            layout_json=layout_json if layout_json is not None else layout_raw,
        ),
        0.2,
    )
    yield _sse("result", {"step": "scoring",
                          "content": score_json if score_json is not None else score_raw})

    yield _sse("step", {"step": "editing", "stage": "4/4", "message": "总编正在汇总报告..."})
    editor_json, editor_raw = await _call(
        _fill(
            prompts.EDITOR_PROMPT,
            resume_json=resume_json,
            market_json=market_json if market_json is not None else market_raw,
            review_json=review_json if review_json is not None else review_raw,
            match_json=match_json if match_json is not None else match_raw,
            layout_json=layout_json if layout_json is not None else layout_raw,
            score_json=score_json if score_json is not None else score_raw,
        ),
        0.3,
    )

    # 总编失败或返回非对象（数组/标量）时的最终兜底：用评分结果拼装最小报告
    if not isinstance(editor_json, dict):
        editor_json = {
            "summary": (editor_raw or "")[:300],
            "highlights": [],
            "suggestions": [],
            "scores": score_json if isinstance(score_json, dict) else {},
        }

    report = {
        "target_position": target_position,
        "summary": editor_json.get("summary", ""),
        "highlights": editor_json.get("highlights", []),
        "suggestions": editor_json.get("suggestions", []),
        "scores": _flatten_scores(editor_json.get("scores", {})),
        "details": {
            "parsed": resume_json,
            "market": market_json if market_json is not None else market_raw,
            "review": review_json if review_json is not None else review_raw,
            "match": match_json if match_json is not None else match_raw,
            "layout": layout_json if layout_json is not None else layout_raw,
        },
    }
    yield _sse("done", {"report": report})
