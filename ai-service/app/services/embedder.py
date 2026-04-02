from sentence_transformers import SentenceTransformer
from app.config import settings

# Load model once at startup — not on every request
# This takes a few seconds the first time as it downloads the model (~90MB)
model = SentenceTransformer(settings.embedding_model)

def generate_embedding(text: str) -> list[float]:
    """
    Converts a single text string into a vector embedding.
    Returns a list of 384 floats.
    """
    embedding = model.encode(text, normalize_embeddings=True)
    return embedding.tolist()


def generate_embeddings_batch(chunks: list[dict]) -> list[dict]:
    """
    Takes a list of { file_path, chunk_text } dicts,
    adds an embedding to each one.
    Returns list of { file_path, chunk_text, embedding } dicts.
    """
    texts = [chunk["chunk_text"] for chunk in chunks]

    print(f"Generating embeddings for {len(texts)} chunks...")

    # Batch processing is much faster than one by one
    embeddings = model.encode(
        texts,
        normalize_embeddings=True,
        batch_size=32,
        show_progress_bar=True
    )

    for i, chunk in enumerate(chunks):
        chunk["embedding"] = embeddings[i].tolist()

    print("Embeddings generated successfully.")
    return chunks