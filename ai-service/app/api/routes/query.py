from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from app.db.database import get_db
from app.models.schemas import QueryRequest, QueryResponse
from app.services.rag_pipeline import query_repository

router = APIRouter()

@router.post("/query", response_model=QueryResponse)
async def query_repo(
    request: QueryRequest,
    db: AsyncSession = Depends(get_db)
):
    """
    Accepts a question and repo name, runs the full RAG query pipeline
    and returns an answer with source file references.
    """
    try:
        result = await query_repository(
            question=request.question,
            repo_name=request.repo_name,
            db=db
        )

        return QueryResponse(
            answer=result["answer"],
            repo_name=request.repo_name,
            sources=result["sources"]
        )

    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Query failed: {str(e)}")