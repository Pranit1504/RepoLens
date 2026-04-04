# Phase 2 — RAG Pipeline

## Overview
This phase builds the core AI functionality of RepoLens — the Retrieval-Augmented Generation (RAG) pipeline. By the end of this phase, the AI service can ingest any public GitHub repository and answer natural language questions about its codebase.

---

## Two Flows Built

### Flow 1 — Ingestion
```
GitHub URL → Download ZIP → Parse code files → Chunk → Embed → Store in pgvector
```

### Flow 2 — Query
```
User question → Embed question → Vector similarity search → Build prompt → Groq LLM → Answer
```

---

## Files Created

| File | Purpose |
|---|---|
| `app/models/schemas.py` | Request/response data shapes |
| `app/db/database.py` | Embeddings table model added |
| `app/services/github_service.py` | Downloads repo as ZIP, parses code files |
| `app/services/chunker.py` | Splits code files into chunks |
| `app/services/embedder.py` | Converts chunks to vector embeddings |
| `app/services/vector_store.py` | Stores and searches vectors in pgvector |
| `app/services/llm_service.py` | Calls Groq LLM with context + question |
| `app/services/rag_pipeline.py` | Orchestrates the full pipeline |
| `app/api/routes/ingest.py` | POST /api/ingest endpoint |
| `app/api/routes/query.py` | POST /api/query endpoint |

---

## 1. Schemas — `app/models/schemas.py`

Defines the shape of data going in and out of API endpoints.

```python
class IngestRequest(BaseModel):
    repo_url: str
    session_id: str

class IngestResponse(BaseModel):
    message: str
    repo_name: str
    chunks_stored: int

class QueryRequest(BaseModel):
    question: str
    repo_name: str
    session_id: str

class QueryResponse(BaseModel):
    answer: str
    repo_name: str
    sources: Optional[List[str]] = []
```

---

## 2. Database Table — `app/db/database.py`

Added `RepoEmbedding` table to store code chunks and their vector representations.

```python
class RepoEmbedding(Base):
    __tablename__ = "repo_embeddings"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    repo_name: Mapped[str] = mapped_column(String, nullable=False)
    file_path: Mapped[str] = mapped_column(String, nullable=False)
    chunk_text: Mapped[str] = mapped_column(String, nullable=False)
    embedding: Mapped[list] = mapped_column(Vector(384), nullable=False)
```

`Vector(384)` matches the output dimension of the `all-MiniLM-L6-v2` embedding model.

---

## 3. GitHub Service — `app/services/github_service.py`

Downloads a GitHub repo as a ZIP file directly into memory — no temp folder or disk writes.

Key decisions:
- Uses `httpx` async HTTP client for non-blocking download
- Automatically tries `main` branch first, falls back to `master`
- Skips hidden folders, `node_modules`, `__pycache__`, `target` etc.
- Supports 20+ file extensions: `.py`, `.java`, `.js`, `.ts`, `.go` etc.
- ZIP processed entirely in memory via `io.BytesIO`

```python
zip_url = f"{base_url}/archive/refs/heads/main.zip"
# Falls back to master if main returns 404
```

---

## 4. Chunker — `app/services/chunker.py`

Splits code files into smaller pieces that fit within embedding model token limits.

Key decisions:
- Chunk size: 2000 characters (~500 tokens)
- Chunk overlap: 200 characters (preserves context at boundaries)
- Language-aware splitting for Python, Java, JS, Go, Rust etc.
- Falls back to generic character splitter for JSON, YAML, SQL etc.

```python
# Language-aware — splits at function/class boundaries first
RecursiveCharacterTextSplitter.from_language(language="python", ...)

# Generic fallback
RecursiveCharacterTextSplitter(chunk_size=2000, chunk_overlap=200)
```

---

## 5. Embedder — `app/services/embedder.py`

Converts text chunks into 384-dimensional vectors using a local model.

Key decisions:
- Model: `all-MiniLM-L6-v2` — lightweight (~90MB), runs locally, no API needed
- Model loaded once at startup — reused for all requests
- `normalize_embeddings=True` — ensures fair similarity comparisons
- Batch processing — all chunks embedded in one call, ~5-10x faster than one by one

```python
model = SentenceTransformer(settings.embedding_model)

embeddings = model.encode(
    texts,
    normalize_embeddings=True,
    batch_size=32,
    show_progress_bar=True
)
```

---

## 6. Vector Store — `app/services/vector_store.py`

Handles saving embeddings to and searching from pgvector.

Key decisions:
- Deletes existing embeddings for a repo before reinserting — prevents duplicates
- Uses cosine distance (`<=>`) for similarity search
- Returns top-5 most similar chunks by default
- Converts distance to similarity score: `similarity = 1 - distance`

```python
# Cosine distance search
select(...)
.order_by(RepoEmbedding.embedding.cosine_distance(query_embedding))
.limit(top_k)
```

---

## 7. LLM Service — `app/services/llm_service.py`

Calls Groq LLM with retrieved code chunks and user question.

Key decisions:
- Uses Groq (free tier) with OpenAI-compatible SDK — just a different `base_url`
- Model: `llama-3.1-8b-instant` — fast and free
- System prompt instructs model to cite file paths and stay grounded in code
- `max_tokens=1024` — enough for detailed answers without wasting credits

```python
client = OpenAI(
    api_key=settings.openai_api_key,
    base_url="https://api.groq.com/openai/v1"
)
```

Switching LLM providers requires only `.env` changes:

```env
# Groq (current)
OPENAI_API_KEY=groq_key
LLM_MODEL=llama-3.1-8b-instant

# OpenAI
OPENAI_API_KEY=openai_key
LLM_MODEL=gpt-3.5-turbo

# Remove base_url from client for OpenAI
```

---

## 8. RAG Pipeline — `app/services/rag_pipeline.py`

Orchestrates all services in the correct order.

### Ingestion flow
```python
repo_name, code_files = await fetch_repo_files(repo_url)
chunks = chunk_files(code_files)
chunks_with_embeddings = generate_embeddings_batch(chunks)
chunks_stored = await store_embeddings(repo_name, chunks_with_embeddings, db)
```

### Query flow
```python
query_embedding = generate_embedding(question)
relevant_chunks = await similarity_search(query_embedding, repo_name, db, top_k=5)
answer = await get_llm_response(question, relevant_chunks)
sources = list(set(chunk["file_path"] for chunk in relevant_chunks))
```

---

## 9. API Endpoints

### POST `/api/ingest`

```json
// Request
{
  "repo_url": "https://github.com/realpython/reader",
  "session_id": "test-session-1"
}

// Response
{
  "message": "Repository ingested successfully",
  "repo_name": "reader",
  "chunks_stored": 10
}
```

### POST `/api/query`

```json
// Request
{
  "question": "How does the reader module work?",
  "repo_name": "reader",
  "session_id": "test-session-1"
}

// Response
{
  "answer": "The reader module works by...",
  "repo_name": "reader",
  "sources": ["reader/__init__.py", "reader/feed.py"]
}
```

---

## Environment Variables

```env
OPENAI_API_KEY=your_groq_key_here
DATABASE_URL=postgresql+asyncpg://postgres:postgres@localhost:5432/repolens
EMBEDDING_MODEL=all-MiniLM-L6-v2
LLM_MODEL=llama-3.1-8b-instant
```

---

## Updated `requirements.txt`

```txt
fastapi==0.115.0
uvicorn==0.30.6
sqlalchemy==2.0.35
asyncpg==0.29.0
pgvector==0.3.5
langchain==0.3.7
langchain-community==0.3.7
langchain-openai==0.2.9
openai==1.54.0
sentence-transformers==3.3.1
gitpython==3.1.43
python-dotenv==1.0.1
pydantic==2.10.0
pydantic-settings==2.6.1
httpx==0.27.2
```

---

## Verification

Both endpoints tested successfully via Swagger UI at `http://localhost:8000/docs`:

| Test | Result |
|---|---|
| POST /api/ingest with `realpython/reader` | 10 chunks stored in pgvector |
| POST /api/query — "How does the reader module work?" | Intelligent answer returned with source files |

---

## Summary

| Component | Technology | Status |
|---|---|---|
| Repo ingestion | httpx ZIP download — no disk writes | Working |
| Code parsing | 20+ file extensions supported | Working |
| Chunking | LangChain language-aware splitter | Working |
| Embeddings | sentence-transformers all-MiniLM-L6-v2 | Working |
| Vector storage | pgvector cosine similarity search | Working |
| LLM | Groq llama-3.1-8b-instant (free) | Working |
| Ingest endpoint | POST /api/ingest | Working |
| Query endpoint | POST /api/query | Working |