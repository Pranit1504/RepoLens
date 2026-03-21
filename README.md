# RepoLens

> A lens into any GitHub repository. Ask questions about a codebase in plain English and get context-aware answers powered by RAG and Claude.

---

## What is RepoLens?

RepoLens is an AI-powered developer tool that lets you have a conversation with any GitHub repository. Point it at a repo URL, and you can ask questions like:

- *"How does authentication work in this project?"*
- *"Where is the database connection configured?"*
- *"Explain the payment flow step by step."*

It uses **Retrieval-Augmented Generation (RAG)** to semantically search the codebase and provide answers grounded in the actual source code — not hallucinations.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React 18 + Tailwind CSS + Vite |
| Backend | Java 17 + Spring Boot 3 |
| AI Service | Python 3.11 + FastAPI + LangChain |
| Database | PostgreSQL 16 + pgvector |
| LLM | Claude (Anthropic) / Ollama (local) |
| Embeddings | sentence-transformers (local) |

---

## Features

- **Natural language code search** — ask questions, get answers from real code
- **Conversation memory** — context is maintained across messages in a session
- **Multi-session support** — chat with multiple repositories simultaneously
- **Pluggable LLM** — swap between Claude and local Ollama with a config change
- **pgvector semantic search** — fast, accurate code chunk retrieval

---


Built by [Your Name](https://github.com/your-username) as a portfolio project demonstrating RAG architecture, polyglot microservices, and LLM integration.
