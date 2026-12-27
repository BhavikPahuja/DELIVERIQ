"""Configuration for DELIVERIQ AI Agent service."""

import os
from dataclasses import dataclass


@dataclass(frozen=True)
class Settings:
    port: int = int(os.getenv("AI_AGENT_PORT", "8001"))
    internal_token: str = os.getenv("AI_AGENT_INTERNAL_TOKEN", "")
    llm_provider: str = os.getenv("LLM_PROVIDER", "deterministic")
    llm_model: str = os.getenv("LLM_MODEL", "deterministic-v1")
    llm_temperature: float = float(os.getenv("LLM_TEMPERATURE", "0.0"))
    prompt_version: str = os.getenv("PROMPT_VERSION", "v1.0.0")
    log_level: str = os.getenv("LOG_LEVEL", "INFO")


settings = Settings()
