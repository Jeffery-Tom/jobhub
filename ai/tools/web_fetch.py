"""网页正文抓取：httpx 请求 + BeautifulSoup 提取纯文本。"""

import httpx
from bs4 import BeautifulSoup

_HEADERS = {
    "User-Agent": (
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
        "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"
    )
}

_MAX_CHARS = 3000


def fetch_page(url: str, timeout: int = 10) -> str:
    """抓取网页并提取正文，截断 3000 字。抓取失败返回空字符串，不抛异常。"""
    try:
        resp = httpx.get(url, timeout=timeout, follow_redirects=True, headers=_HEADERS)
        resp.raise_for_status()
        soup = BeautifulSoup(resp.text, "lxml")
        for tag in soup(["script", "style", "nav", "header", "footer", "noscript", "aside"]):
            tag.decompose()
        text = soup.get_text(separator="\n", strip=True)
        return text[:_MAX_CHARS]
    except Exception:
        return ""