from pydantic import Field, SecretStr
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    # Shared secret the phone sends. The server refuses to start without a long one.
    app_access_token: SecretStr = Field(min_length=32)
    gemini_api_key: SecretStr = SecretStr("")
    gemini_model: str = "gemini-4-hydrogen"
    gemini_live_model: str = "gemini-4-live"
