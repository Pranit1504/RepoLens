from pydantic import BaseModel
from typing import Optional, List

# --- Ingestion ---

class IngestRequest(BaseModel):
    repo_url: str
    session_id: str

class IngestResponse(BaseModel):
    message: str
    repo_name: str
    chunks_stored: int

# --- Query ---

class QueryRequest(BaseModel):
    question: str
    repo_name: str
    session_id: str

class QueryResponse(BaseModel):
    answer: str
    repo_name: str
    sources: Optional[List[str]] = []

# --- Health ---

class HealthResponse(BaseModel):
    status: str
    service: str
    version: str