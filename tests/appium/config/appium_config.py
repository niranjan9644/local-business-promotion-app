# tests/appium/config/appium_config.py
from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class AppiumConfig:
    server_url: str = os.environ.get("APPIUM_SERVER_URL", "http://127.0.0.1:4723")
    platform_name: str = "Android"
    automation_name: str = "UiAutomator2"
    device_name: str = os.environ.get("ANDROID_DEVICE_NAME", "emulator-5554")
    app_package: str = os.environ.get("APP_PACKAGE", "com.example.localbusinesspromotionapp")
    app_activity: str = os.environ.get("APP_ACTIVITY", ".MainActivity")
    apk_path: str = os.environ.get(
        "ANDROID_APK_PATH",
        str(Path(__file__).resolve().parents[3] / "app" / "build" / "outputs" / "apk" / "debug" / "app-debug.apk"),
    )
    command_timeout: int = int(os.environ.get("NEW_COMMAND_TIMEOUT", "120"))
    explicit_wait_sec: int = int(os.environ.get("APPIUM_WAIT_SEC", "12"))
    output_dir: Path = Path(
        os.environ.get(
            "APPIUM_REPORT_DIR",
            str(Path(__file__).resolve().parents[3] / "Test Results" / "appium"),
        )
    )
