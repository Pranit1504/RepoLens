from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select, delete, text
from app.db.database import RepoEmbedding
from pgvector.sqlalchemy import Vector
import json

async def store_embeddings(
    repo_name: str,
    chunks: list[dict],
    db: AsyncSession
) -> int:
    """
    Stores all chunk embeddings into the repo_embeddings table.
    Clears existing embeddings for this repo first to avoid duplicates.
    Returns count of chunks stored.
    """
    # Delete existing embeddings for this repo
    await db.execute(
        delete(RepoEmbedding).where(RepoEmbedding.repo_name == repo_name)
    )

    # Insert all new chunks
    for chunk in chunks:
        embedding_record = RepoEmbedding(
            repo_name=repo_name,
            file_path=chunk["file_path"],
            chunk_text=chunk["chunk_text"],
            embedding=chunk["embedding"]
        )
        db.add(embedding_record)

    await db.flush()
    print(f"Stored {len(chunks)} embeddings for repo: {repo_name}")
    return len(chunks)


async def similarity_search(
    query_embedding: list[float],
    repo_name: str,
    db: AsyncSession,
    top_k: int = 5
) -> list[dict]:
    """
    Finds the top-K most similar chunks to the query embedding.
    Uses pgvector cosine distance operator (<=>).
    Returns list of { file_path, chunk_text, similarity } dicts.
    """
    # pgvector cosine distance — lower is more similar
    results = await db.execute(
        select(
            RepoEmbedding.file_path,
            RepoEmbedding.chunk_text,
            RepoEmbedding.embedding.cosine_distance(query_embedding).label("distance")
        )
        .where(RepoEmbedding.repo_name == repo_name)
        .order_by("distance")
        .limit(top_k)
    )

    rows = results.fetchall()

    return [
        {
            "file_path": row.file_path,
            "chunk_text": row.chunk_text,
            "similarity": round(1 - row.distance, 4)
        }
        for row in rows
    ]