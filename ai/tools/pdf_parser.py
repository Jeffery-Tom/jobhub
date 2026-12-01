"""PDF 解析：pdfplumber 提取纯文本。不引入 OCR，扫描版直接报错提示。"""

import pdfplumber


class PDFParseError(Exception):
    """PDF 无法解析：文件损坏、加密，或扫描版（无文字层）。"""


def parse_pdf(file_path: str) -> str:
    """提取 PDF 纯文本。解析失败或提取不到文字时抛 PDFParseError。"""
    try:
        with pdfplumber.open(file_path) as pdf:
            pages = [page.extract_text() or "" for page in pdf.pages]
    except Exception as e:
        raise PDFParseError(f"PDF 解析失败：{e}") from e

    text = "\n".join(pages).strip()
    if not text:
        raise PDFParseError("未能从 PDF 中提取到文字，可能是扫描版简历（暂不支持）")
    return text
