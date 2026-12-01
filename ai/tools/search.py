"""百度搜索封装。底层用 baidusearch 库，不自己写爬虫。"""

from baidusearch.baidusearch import search


def baidu_search(query: str, num: int = 5) -> list[dict]:
    """百度搜索，返回 [{"title", "url", "snippet"}, ...]。失败返回空列表，不抛异常。"""
    try:
        results = search(query, num_results=num)
    except Exception:
        return []
    if not results:
        return []
    return [
        {
            "title": r.get("title", ""),
            "url": r.get("url", ""),
            "snippet": r.get("abstract", ""),
        }
        for r in results
    ]