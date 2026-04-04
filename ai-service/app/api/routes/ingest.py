from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.ext.asyncio import AsyncSession
from app.db.database import get_db
from app.models.schemas import IngestRequest, IngestResponse
from app.services.rag_pipeline import ingest_repository

router = APIRouter()

@router.post("/ingest", response_model=IngestResponse)
async def ingest_repo(
    request: IngestRequest,
    db: AsyncSession = Depends(get_db)
):
    """
    Accepts a GitHub repo URL, runs the full ingestion pipeline
    and stores embeddings in pgvector.
    """
    try:
        result = await ingest_repository(
            repo_url=request.repo_url,
            db=db
        )

        return IngestResponse(
            message="Repository ingested successfully",
            repo_name=result["repo_name"],
            chunks_stored=result["chunks_stored"]
        )

    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))

    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Ingestion failed: {str(e)}")