"""Entrypoint for DELIVERIQ AI Agent FastAPI application."""

from fastapi import FastAPI

from app.api.routes import router

app = FastAPI(
    title="DELIVERIQ AI Agent Service",
    version="0.1.0",
    description="Stateful multilingual NDR resolution workflow service.",
)
app.include_router(router)
