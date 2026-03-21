# Phase 1 — Project Setup & Environment

## Overview
This phase covers the initial setup of the RepoLens project — folder structure, database, Python environment, and the first running FastAPI service.

---

## 1. Project Structure

Created a monorepo with three services and shared root files:

```
repolens/
├── ai-service/        # Python FastAPI — RAG pipeline & AI logic
│   └── app/
│       ├── api/routes/
│       ├── services/
│       ├── models/
│       └── db/
├── backend/           # Java Spring Boot — REST APIs & session management
├── frontend/          # React — Chat UI
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

Each folder inside `ai-service/app/` contains an `__init__.py` file which tells Python to treat it as an importable package.

---

## 2. Database — PostgreSQL + pgvector (Docker)

We use Docker to run PostgreSQL locally — no manual installation needed.

**`docker-compose.yml`** at the project root:
```yaml
version: '3.8'
services:
  postgres:
    image: pgvector/pgvector:pg16
    container_name: repolens-db
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: repolens
    ports:
      - "5432:5432"
    volumes:
      - repolens_pgdata:/var/lib/postgresql/data
volumes:
  repolens_pgdata:
```

**Start the database:**
```cmd
docker-compose up -d
```

**Verify it's running:**
```cmd
docker ps
```

The image `pgvector/pgvector:pg16` comes with the pgvector extension pre-installed — no manual setup required.

---

## 3. Python Environment

We use Python 3.12 with a virtual environment to isolate project dependencies.

```cmd
cd ai-service
py -3.12 -m venv venv
venv\Scripts\activate
python -m pip install --upgrade pip
pip install -r requirements.txt
```

**`requirements.txt`:**
```txt
fastapi==0.115.0
uvicorn==0.30.6
sqlalchemy==2.0.35
asyncpg==0.29.0
pgvector==0.3.5
langchain==0.3.7
langchain-community==0.3.7
langchain-anthropic==0.3.0
anthropic==0.40.0
gitpython==3.1.43
python-dotenv==1.0.1
pydantic==2.10.0
pydantic-settings==2.6.1
```

---

## 4. Environment Variables

**`ai-service/.env`:**
```env
ANTHROPIC_API_KEY=your_api_key_here
DATABASE_URL=postgresql+asyncpg://postgres:postgres@localhost:5432/repolens
EMBEDDING_MODEL=all-MiniLM-L6-v2
LLM_PROVIDER=claude
LLM_MODEL=claude-haiku-4-5-20251001
```

| Variable | Purpose |
|---|---|
| `ANTHROPIC_API_KEY` | Authenticates requests to Claude API |
| `DATABASE_URL` | Full connection string to local PostgreSQL |
| `EMBEDDING_MODEL` | Local sentence-transformers model for embeddings |
| `LLM_PROVIDER` | Switch between `claude` and `ollama` |
| `LLM_MODEL` | Specific model — Haiku for dev, Sonnet for demo |

---

## 5. Configuration — `app/config.py`

Reads all `.env` values and exposes them as a single `settings` object used across the entire service.

```python
from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    anthropic_api_key: str = ""
    database_url: str = ""
    embedding_model: str = "all-MiniLM-L6-v2"
    llm_provider: str = "claude"
    llm_model: str = "claude-haiku-4-5-20251001"

    class Config:
        env_file = ".env"

settings = Settings()
```

---

## 6. Database Connection — `app/db/database.py`

Sets up the async SQLAlchemy engine, session factory, and initializes pgvector extension on startup.

```python
from sqlalchemy.ext.asyncio import create_async_engine, async_sessionmaker
from sqlalchemy.orm import DeclarativeBase
from sqlalchemy import text
from app.config import settings

engine = create_async_engine(settings.database_url, echo=True)
AsyncSessionLocal = async_sessionmaker(engine, expire_on_commit=False)

class Base(DeclarativeBase):
    pass

async def get_db():
    async with AsyncSessionLocal() as session:
        try:
            yield session
            await session.commit()
        except Exception:
            await session.rollback()
            raise

async def init_db():
    async with engine.begin() as conn:
        await conn.execute(text("CREATE EXTENSION IF NOT EXISTS vector"))
        await conn.run_sync(Base.metadata.create_all)
    print("Database initialized successfully")
```

---

## 7. FastAPI Entry Point — `app/main.py`

Starts the FastAPI app, initializes the database on startup, and exposes a `/health` endpoint.

```python
from fastapi import FastAPI
from contextlib import asynccontextmanager
from app.db.database import init_db

@asynccontextmanager
async def lifespan(app: FastAPI):
    await init_db()
    yield

app = FastAPI(
    title="RepoLens AI Service",
    description="RAG pipeline for GitHub repository analysis",
    version="0.1.0",
    lifespan=lifespan
)

@app.get("/health")
async def health_check():
    return {
        "status": "ok",
        "service": "RepoLens AI Service",
        "version": "0.1.0"
    }
```

**Start the server:**
```cmd
uvicorn app.main:app --reload --port 8000
```

---

## 8. Verification

| URL | Expected result |
|---|---|
| `http://localhost:8000/health` | `{"status": "ok", ...}` |
| `http://localhost:8000/docs` | Swagger UI with all endpoints |

---

## 9. Git

**`.gitignore`** at project root covers:
- Python: `__pycache__/`, `venv/`, `.env`
- Java: `target/`, `application-local.properties`
- Node: `node_modules/`, `dist/`

**Initial commit:**
```cmd
git add .
git commit -m "phase 1: project setup, FastAPI service, PostgreSQL running"
git push origin main
```

---

## Summary

| Component | Technology | Status |
|---|---|---|
| Folder structure | Monorepo — 3 services | Done |
| Database | PostgreSQL 16 + pgvector via Docker | Running on :5432 |
| Python environment | Python 3.12 + venv | Done |
| Dependencies | requirements.txt installed | Done |
| Config | .env + pydantic-settings | Done |
| DB connection | SQLAlchemy async + pgvector init | Done |
| API server | FastAPI + uvicorn | Running on :8000 |

**Next → Phase 2: RAG Pipeline** — repo ingestion, chunking, embeddings, vector search.