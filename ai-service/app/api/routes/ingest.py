from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession

from app.models.schemas import IngestRequest
from app.db.database import get_db
from app.services.rag_pipeline import ingest_repository

router = APIRouter()

@router.post("/ingest")
async def ingest_repo(
    request: IngestRequest,
    db: AsyncSession = Depends(get_db)
):
    try:
        result = await ingest_repository(
            repo_url=request.repo_url,
            db=db
        )

        return {
            "status": "success",
            "session_id": request.session_id,
            "data": result
        }

    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=f"Ingestion failed: {str(e)}"
        )