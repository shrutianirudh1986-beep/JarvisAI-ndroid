import pytest
from fastapi.testclient import TestClient
from pydantic import ValidationError

from app.config import Settings
from app.main import MAX_FAILURES, create_app

TOKEN = "t" * 40
AUTH = {"Authorization": f"Bearer {TOKEN}"}


def client(**extra) -> TestClient:
    settings = Settings(_env_file=None, app_access_token=TOKEN, **{"gemini_api_key": "", **extra})
    return TestClient(create_app(settings))


def test_health_is_public():
    assert client().get("/health").json() == {"status": "ok"}


def test_status_requires_the_right_token():
    c = client()
    assert c.get("/v1/status").status_code == 401
    assert c.get("/v1/status", headers={"Authorization": "Bearer wrong"}).status_code == 401
    assert c.get("/v1/status", headers=AUTH).json() == {
        "version": "0.1.0", "gemini_configured": False}


def test_status_reports_key_without_revealing_it():
    response = client(gemini_api_key="secret-key").get("/v1/status", headers=AUTH)
    assert response.json()["gemini_configured"] is True
    assert "secret-key" not in response.text


def test_repeated_failures_are_blocked():
    c = client()
    for _ in range(MAX_FAILURES):
        assert c.get("/v1/status").status_code == 401
    assert c.get("/v1/status", headers=AUTH).status_code == 429


def test_short_token_is_refused():
    with pytest.raises(ValidationError):
        Settings(_env_file=None, app_access_token="short")


def test_api_docs_are_off():
    assert client().get("/openapi.json").status_code == 404
