from fastapi import FastAPI
from contextlib import asynccontextmanager
from app.db.database import init_db
from app.api.routes import ingest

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

app.include_router(ingest.router, prefix="/api", tags=["Ingestion"])

@app.get("/health")
async def health_check():
    return {
        "status": "ok",
        "service": "RepoLens AI Service",
        "version": "0.1.0"
    }