"""全局配置：从 .env 读取，带默认值"""
import os

from dotenv import load_dotenv

load_dotenv()  # 读 ai/.env

# ---- DeepSeek（OpenAI 兼容）----
DEEPSEEK_API_KEY = os.getenv("DEEPSEEK_API_KEY", "sk-xxxxxxxx")  # TODO 填真实 key
DEEPSEEK_BASE_URL = os.getenv("DEEPSEEK_BASE_URL", "https://api.deepseek.com")
DEEPSEEK_MODEL = os.getenv("DEEPSEEK_MODEL", "deepseek-chat")

# ---- 本地 embedding（bge-small-zh-v1.5）----
EMBEDDING_MODEL = os.getenv("EMBEDDING_MODEL", "BAAI/bge-small-zh-v1.5")

# ---- Chroma 向量库持久化目录 ----
CHROMA_DIR = os.getenv("CHROMA_DIR", "./chroma_db")

# ---- Java 后端地址（建索引时拉全量职位）----
JAVA_BASE_URL = os.getenv("JAVA_BASE_URL", "http://localhost:9060")

# ---- 检索返回条数 ----
TOP_K = int(os.getenv("TOP_K", "5"))
