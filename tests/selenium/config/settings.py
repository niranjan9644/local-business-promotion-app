# tests/selenium/config/settings.py
from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class SeleniumConfig:
    base_url: str = os.environ.get("BASE_URL", "http://127.0.0.1:3000").rstrip("/")
    browser: str = os.environ.get("BROWSER", "chrome").lower()
    headless: bool = os.environ.get("HEADLESS", "true").lower() in ("1", "true", "yes")
    implicit_wait_sec: int = int(os.environ.get("IMPLICIT_WAIT_SEC", "2"))
    explicit_wait_sec: int = int(os.environ.get("EXPLICIT_WAIT_SEC", "12"))
    page_load_timeout_sec: int = int(os.environ.get("PAGE_LOAD_TIMEOUT_SEC", "25"))
    viewport_width: int = int(os.environ.get("VIEWPORT_WIDTH", "1440"))
    viewport_height: int = int(os.environ.get("VIEWPORT_HEIGHT", "900"))
    output_dir: Path = Path(
        os.environ.get(
            "SELENIUM_REPORT_DIR",
            str(Path(__file__).resolve().parents[3] / "Test Results" / "selenium"),
        )
    )
