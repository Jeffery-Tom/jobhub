"""基于 MCP 协议封装搜索引擎工具。

两种使用方式：
1. stdio 模式独立运行（`python mcp_server.py`），任何 MCP Client 可接入；
2. 进程内直接调用下面的 LangChain @tool 包装（orchestrator 用这种，
   MCP 协议开销对本地同进程调用没有意义）。
"""

import json

from langchain_core.tools import tool
from mcp.server.mcpserver import MCPServer

from tools.search import baidu_search
from tools.web_fetch import fetch_page

mcp = MCPServer("resume-analyzer-tools")


@mcp.tool()
def web_search(query: str, num: int = 5) -> str:
    """百度搜索，返回前 N 条结果，JSON 数组（title/url/snippet）。"""
    return json.dumps(baidu_search(query, num), ensure_ascii=False)


@mcp.tool()
def web_fetch(url: str) -> str:
    """抓取指定 URL 的网页正文（纯文本，最多 3000 字）。"""
    return fetch_page(url)


# ---- LangChain Tool 包装：orchestrator 进程内直接调用 ----

@tool
def web_search_tool(query: str, num: int = 5) -> str:
    """百度搜索，返回前 N 条结果（title/url/snippet JSON）。"""
    return json.dumps(baidu_search(query, num), ensure_ascii=False)


@tool
def web_fetch_tool(url: str) -> str:
    """抓取指定 URL 的网页正文（纯文本，最多 3000 字）。"""
    return fetch_page(url)


if __name__ == "__main__":
    mcp.run()  # 默认 stdio 传输
