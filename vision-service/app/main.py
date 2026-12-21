"""FastAPI entrypoint for the CardAssistant vision service (environment skeleton).

This repository contains only the technical environment scaffold – no product
logic is implemented yet. The module exposes a single liveness endpoint used
by Docker HEALTHCHECK and the CI pipeline.
"""

from __future__ import annotations

from fastapi import FastAPI
from pydantic import BaseModel

from app import __version__

app = FastAPI(
    title="CardAssistant Vision Service",
    description="Szkielet środowiska serwisu wizyjnego (bez kodu produktu).",
    version=__version__,
)


class HealthResponse(BaseModel):
    status: str
    service: str
    version: str


@app.get("/health", response_model=HealthResponse, tags=["system"])
def health() -> HealthResponse:
    """Liveness probe used by CI, containers and deployment checks."""
    return HealthResponse(status="ok", service="cardassistant-vision", version=__version__)
