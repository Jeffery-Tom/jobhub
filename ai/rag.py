"""RAG 检索增强问答：embed → Chroma 检索 top-K → 拼 prompt → DeepSeek 生成。

这是「AI 三件套」里的第一件——AI 搜索。模拟面试、求职小助手留待后续用 LangGraph 扩展。
"""
import httpx
from langchain_community.embeddings import HuggingFaceEmbeddings
from langchain_community.vectorstores import Chroma
from langchain_core.documents import Document
from langchain_openai import ChatOpenAI

import config

# 全局单例：模型加载很慢，只加载一次
_embedding = None
_llm = None


def get_embedding():
    """本地 bge-small-zh-v1.5，首次调用会从 HuggingFace 下载模型（国内设 HF_ENDPOINT=https://hf-mirror.com）"""
    global _embedding
    if _embedding is None:
        _embedding = HuggingFaceEmbeddings(
            model_name=config.EMBEDDING_MODEL,
            encode_kwargs={"normalize_embeddings": True},  # bge 用余弦相似度，需归一化
        )
    return _embedding


def get_llm():
    """DeepSeek（OpenAI 兼容接口）"""
    global _llm
    if _llm is None:
        _llm = ChatOpenAI(
            model=config.DEEPSEEK_MODEL,
            api_key=config.DEEPSEEK_API_KEY,
            base_url=config.DEEPSEEK_BASE_URL,
            temperature=0.3,
        )
    return _llm


def _build_documents(positions):
    """把 Java 返回的职位列表转成 LangChain Document，正文拼成一段可检索文本"""
    docs = []
    for p in positions:
        text = (
            f"职位：{p.get('title', '')}\n"
            f"公司：{p.get('companyName') or p.get('company_name', '')}\n"
            f"薪资：{p.get('salary', '')}\n"
            f"城市：{p.get('city', '')}\n"
            f"经验要求：{p.get('experience', '')}\n"
            f"学历要求：{p.get('education', '')}\n"
            f"职位描述：{p.get('description', '')}"
        )
        docs.append(Document(
            page_content=text,
            metadata={
                "id": p.get("id"),
                "title": p.get("title"),
                "company": p.get("companyName") or p.get("company_name", ""),
                "salary": p.get("salary"),
                "city": p.get("city"),
            },
        ))
    return docs


def rebuild_index():
    """从 Java 拉全量上架职位，重建向量索引，返回条数"""
    resp = httpx.get(f"{config.JAVA_BASE_URL}/position/all", timeout=30)
    resp.raise_for_status()
    positions = resp.json().get("data") or []

    docs = _build_documents(positions)
    if not docs:
        return 0

    # 先删旧集合再重建，避免重复数据
    try:
        Chroma(persist_directory=config.CHROMA_DIR, embedding_function=get_embedding()).delete_collection()
    except Exception:
        pass
    Chroma.from_documents(docs, get_embedding(), persist_directory=config.CHROMA_DIR)
    return len(docs)


def search(query):
    """RAG 搜索：检索 + 生成，返回 {answer, sources}"""
    store = Chroma(persist_directory=config.CHROMA_DIR, embedding_function=get_embedding())
    hits = store.similarity_search(query, k=config.TOP_K)

    if not hits:
        return {"answer": "没找到相关职位，换个关键词试试？", "sources": []}

    # 拼上下文 + prompt
    context = "\n\n".join(f"[{i + 1}] {d.page_content}" for i, d in enumerate(hits))
    prompt = (
        "你是招聘网站的求职助手，请严格根据下面的职位信息回答用户问题，不要编造。\n"
        "回答要简洁，分点说明，并在最后列出相关职位（职位名+公司+薪资）。\n\n"
        f"职位信息：\n{context}\n\n"
        f"用户问题：{query}"
    )

    answer = get_llm().invoke(prompt).content
    sources = [d.metadata for d in hits]
    return {"answer": answer, "sources": sources}
