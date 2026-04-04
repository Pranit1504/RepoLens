from openai import OpenAI
from app.config import settings

# Groq uses OpenAI-compatible API — just different base_url
client = OpenAI(
    api_key=settings.openai_api_key,
    base_url="https://api.groq.com/openai/v1"
)

def build_prompt(question: str, context_chunks: list[dict]) -> str:
    """
    Builds the context string from retrieved code chunks.
    """
    context_parts = []

    for i, chunk in enumerate(context_chunks, 1):
        context_parts.append(
            f"--- Chunk {i} from {chunk['file_path']} "
            f"(similarity: {chunk['similarity']}) ---\n"
            f"{chunk['chunk_text']}"
        )

    context = "\n\n".join(context_parts)

    return f"""You are an expert code assistant helping developers understand a GitHub repository.

You have been given the following relevant code chunks retrieved from the repository:

{context}

Based on the code above, answer the following question clearly and concisely.
If the answer is not found in the provided code chunks, say so honestly.
Always mention which file the relevant code is from.

Question: {question}"""


async def get_llm_response(
    question: str,
    context_chunks: list[dict]
) -> str:
    """
    Sends question + context to OpenAI and returns the answer.
    """
    if not context_chunks:
        return "No relevant code chunks found in the repository for your question."

    prompt = build_prompt(question, context_chunks)

    print(f"Sending request to OpenAI ({settings.llm_model})...")

    response = client.chat.completions.create(
        model=settings.llm_model,
        max_tokens=1024,
        messages=[
            {
                "role": "system",
                "content": (
                    "You are RepoLens, an AI assistant that helps developers "
                    "understand codebases. Answer based strictly on the code "
                    "provided. Be concise and cite relevant file paths."
                )
            },
            {
                "role": "user",
                "content": prompt
            }
        ]
    )

    answer = response.choices[0].message.content
    print("OpenAI response received.")
    return answer