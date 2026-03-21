from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    anthropic_api_key: str = ""
    database_url: str = ""
    embedding_model: str = "all-MiniLM-L6-v2"
    llm_provider: str = "claude"
    llm_model: str = "claude-haiku-4-5-20251001"

    class Config:
        env_file = ".env"

settings = Settings()