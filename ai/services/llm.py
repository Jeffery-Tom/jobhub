"""LangChain ChatDeepSeek 工厂。"""

from langchain_deepseek import ChatDeepSeek
import config


def get_llm(temperature: float | None = None):
    """返回 ChatDeepSeek 实例。全局复用，不每次新建。"""
    return ChatDeepSeek(
        model=config.DEEPSEEK_MODEL,
        api_key=config.DEEPSEEK_API_KEY,
        api_base=config.DEEPSEEK_BASE_URL,
        temperature=temperature if temperature is not None else config.LLM_TEMPERATURE,
    )