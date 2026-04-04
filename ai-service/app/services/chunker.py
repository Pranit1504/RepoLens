from langchain.text_splitter import RecursiveCharacterTextSplitter
from pathlib import Path

# Chunk size tuned for code — 500 tokens ~ 2000 characters
CHUNK_SIZE = 2000
CHUNK_OVERLAP = 200

# Language-aware splitters — tries to split at logical boundaries
# e.g. class definitions, functions, before falling back to characters
LANGUAGE_SPLITTERS = {
    ".py":   "python",
    ".js":   "js",
    ".ts":   "js",
    ".jsx":  "js",
    ".tsx":  "js",
    ".java": "java",
    ".cpp":  "cpp",
    ".c":    "cpp",
    ".h":    "cpp",
    ".go":   "go",
    ".rb":   "ruby",
    ".rs":   "rust",
    ".kt":   "kotlin",
    ".cs":   "csharp",
}

def get_splitter(file_extension: str) -> RecursiveCharacterTextSplitter:
    """
    Returns a language-aware splitter if available,
    otherwise falls back to generic character splitter.
    """
    language = LANGUAGE_SPLITTERS.get(file_extension)

    if language:
        try:
            return RecursiveCharacterTextSplitter.from_language(
                language=language,
                chunk_size=CHUNK_SIZE,
                chunk_overlap=CHUNK_OVERLAP
            )
        except Exception:
            pass

    # Fallback for .md, .json, .yml, .sql etc.
    return RecursiveCharacterTextSplitter(
        chunk_size=CHUNK_SIZE,
        chunk_overlap=CHUNK_OVERLAP
    )


def chunk_files(code_files: list[dict]) -> list[dict]:
    """
    Takes a list of { file_path, content } dicts,
    splits each file into chunks.
    Returns list of { file_path, chunk_text } dicts.
    """
    all_chunks = []

    for file in code_files:
        file_path = file["file_path"]
        content = file["content"]
        extension = Path(file_path).suffix

        splitter = get_splitter(extension)
        chunks = splitter.split_text(content)

        for chunk in chunks:
            if chunk.strip():
                all_chunks.append({
                    "file_path": file_path,
                    "chunk_text": chunk
                })

    print(f"Total chunks created: {len(all_chunks)}")
    return all_chunks