from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health() -> None:
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {
        "status": "ok",
        "service": "cardassistant-vision",
        "version": "0.1.0",
    }


def test_info_lists_supported_games() -> None:
    response = client.get("/api/v1/info")
    assert response.status_code == 200
    body = response.json()
    assert body["supported_games"] == ["makao", "tysiac"]
    assert "never persisted" in body["privacy"]


def test_analyze_validates_game() -> None:
    response = client.post(
        "/api/v1/analyze",
        json={"frame_id": "f-001", "game": "brydz", "image_base64": "a" * 32},
    )
    assert response.status_code == 422


def test_analyze_skeleton_returns_empty_detections() -> None:
    response = client.post(
        "/api/v1/analyze",
        json={"frame_id": "f-001", "game": "makao", "image_base64": "a" * 32},
    )
    assert response.status_code == 200
    assert response.json()["detections"] == []
