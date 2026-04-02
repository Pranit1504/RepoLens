from sqlalchemy.ext.asyncio import AsyncSession
from app.services.github_service import fetch_repo_files, extract_repo_name
from app.services.chunker import chunk_files
from app.services.embedder import generate_embeddings_batch, generate_embedding
from app.services.vector_store import store_embeddings, similarity_search
from app.services.llm_service import get_llm_response


async def ingest_repository(repo_url: str, db: AsyncSession) -> dict:
    """
    Full ingestion pipeline:
    1. Download repo as ZIP
    2. Parse code files
    3. Chunk files
    4. Generate embeddings
    5. Store in pgvector
    """
    print(f"\n--- Starting ingestion for {repo_url} ---")

    # Step 1 — Download and parse repo
    repo_name, code_files = await fetch_repo_files(repo_url)

    if not code_files:
        raise ValueError(f"No supported code files found in {repo_url}")

    # Step 2 — Chunk all files
    chunks = chunk_files(code_files)

    if not chunks:
        raise ValueError("No chunks generated from code files")

    # Step 3 — Generate embeddings for all chunks
    chunks_with_embeddings = generate_embeddings_batch(chunks)

    # Step 4 — Store in pgvector
    chunks_stored = await store_embeddings(repo_name, chunks_with_embeddings, db)

    print(f"--- Ingestion complete for {repo_name} ---\n")

    return {
        "repo_name": repo_name,
        "chunks_stored": chunks_stored
    }


async def query_repository(
    question: str,
    repo_name: str,
    db: AsyncSession
) -> dict:
    """
    Full query pipeline:
    1. Embed the question
    2. Search for similar chunks in pgvector
    3. Send chunks + question to OpenAI
    4. Return answer
    """
    print(f"\n--- Processing query for {repo_name} ---")
    print(f"Question: {question}")

    # Step 1 — Embed the question
    query_embedding = generate_embedding(question)

    # Step 2 — Find most relevant chunks
    relevant_chunks = await similarity_search(
        query_embedding=query_embedding,
        repo_name=repo_name,
        db=db,
        top_k=5
    )

    if not relevant_chunks:
        return {
            "answer": "No relevant code found for your question. "
                      "Make sure the repository has been ingested first.",
            "sources": []
        }

    # Step 3 — Get answer from OpenAI
    answer = await get_llm_response(question, relevant_chunks)

    # Step 4 — Collect source file paths
    sources = list(set(chunk["file_path"] for chunk in relevant_chunks))

    print(f"--- Query complete ---\n")

    return {
        "answer": answer,
        "sources": sources
    }