"""FastAPI entrypoint for the CardAssistant vision service (environment skeleton).

The production inference pipeline (card/hand detection and card classification)
is delivered in a later iteration. This module exposes the service contract:
health check, service metadata and a validation stub for analyse requests.
"""

from __future__ import annotations

from fastapi import FastAPI, HTTPException, status
from pydantic import BaseModel, Field

from app import __version__

app = FastAPI(
    title="CardAssistant Vision Service",
    description="Serwis wizyjny do rozpoznawania kart na stole (szkielet środowiska).",
    version=__version__,
)

SUPPORTED_GAMES = ("makao", "tysiac")


class HealthResponse(BaseModel):
    status: str
    service: str
    version: str


class AnalyzeRequest(BaseModel):
    frame_id: str = Field(min_length=1, max_length=64)
    game: str = Field(default="makao")
    image_base64: str = Field(min_length=16, description="Klatka z kamery (base64 JPEG/PNG)")


class AnalyzeResponse(BaseModel):
    frame_id: str
    game: str
    detections: list[dict[str, object]]
    model_version: str


@app.get("/health", response_model=HealthResponse, tags=["system"])
def health() -> HealthResponse:
    """Liveness/readiness probe used by CI, containers and deployment checks."""
    return HealthResponse(status="ok", service="cardassistant-vision", version=__version__)


@app.get("/api/v1/info", tags=["system"])
def info() -> dict[str, object]:
    """Return service metadata and the product contract expected by the Android app."""
    return {
        "service": "cardassistant-vision",
        "version": __version__,
        "supported_games": list(SUPPORTED_GAMES),
        "privacy": "Frames are processed in memory and never persisted.",
    }


@app.post("/api/v1/analyze", response_model=AnalyzeResponse, tags=["vision"])
def analyze(payload: AnalyzeRequest) -> AnalyzeResponse:
    """Validate an analyse request.

    The real detector is not implemented in the environment skeleton yet, so the
    endpoint validates the contract and returns an empty detection list.
    """
    if payload.game not in SUPPORTED_GAMES:
        raise HTTPException(
            status_code=422,
            detail=f"Unsupported game. Supported: {', '.join(SUPPORTED_GAMES)}",
        )
    return AnalyzeResponse(
        frame_id=payload.frame_id,
        game=payload.game,
        detections=[],
        model_version="skeleton-0.1.0",
    )
