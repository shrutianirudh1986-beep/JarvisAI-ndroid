import secrets
import time
from collections import defaultdict, deque

from fastapi import Depends, FastAPI, HTTPException, Request
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from .config import Settings

VERSION = "0.1.0"
MAX_FAILURES = 10
WINDOW_SECONDS = 60
MAX_TRACKED_CLIENTS = 10_000


def create_app(settings: Settings | None = None) -> FastAPI:
    settings = settings or Settings()
    app = FastAPI(title="J.A.R.V.I.S. backend", version=VERSION,
                  docs_url=None, redoc_url=None, openapi_url=None)
    bearer = HTTPBearer(auto_error=False)
    # In memory, per process: enough for a single personal server.
    failures: dict[str, deque[float]] = defaultdict(deque)

    def authenticate(
        request: Request,
        credentials: HTTPAuthorizationCredentials | None = Depends(bearer),
    ) -> None:
        client = request.client.host if request.client else "unknown"
        now = time.monotonic()
        if len(failures) >= MAX_TRACKED_CLIENTS:
            failures.clear()
        recent = failures[client]
        while recent and now - recent[0] > WINDOW_SECONDS:
            recent.popleft()
        if len(recent) >= MAX_FAILURES:
            raise HTTPException(429, "Too many failed attempts")
        expected = settings.app_access_token.get_secret_value().encode()
        given = credentials.credentials.encode() if credentials else b""
        if not secrets.compare_digest(given, expected):
            recent.append(now)
            raise HTTPException(401, "Invalid access token",
                                headers={"WWW-Authenticate": "Bearer"})

    @app.get("/health")
    def health() -> dict:
        return {"status": "ok"}

    @app.get("/v1/status", dependencies=[Depends(authenticate)])
    def status() -> dict:
        return {
            "version": VERSION,
            "gemini_configured": bool(settings.gemini_api_key.get_secret_value()),
        }

    return app
