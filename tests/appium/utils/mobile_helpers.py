# tests/appium/utils/mobile_helpers.py
from __future__ import annotations

import logging
import subprocess
from pathlib import Path
from typing import Tuple


def setup_mobile_logger(log_dir: Path) -> logging.Logger:
    log_dir.mkdir(parents=True, exist_ok=True)
    logger = logging.getLogger("localboost.appium")
    logger.setLevel(logging.INFO)
    if not logger.handlers:
        fh = logging.FileHandler(log_dir / "appium_execution.log", encoding="utf-8")
        fh.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
        logger.addHandler(fh)
    return logger


def capture_android_failure_evidence(
    driver, test_id: str, screenshot_dir: Path, log_dir: Path
) -> Tuple[str, str]:
    screenshot_dir.mkdir(parents=True, exist_ok=True)
    log_dir.mkdir(parents=True, exist_ok=True)
    shot_file = screenshot_dir / f"{test_id}.png"
    log_file = log_dir / f"{test_id}_logcat.txt"
    try:
        driver.save_screenshot(str(shot_file))
    except Exception:
        pass
    try:
        res = subprocess.run(["adb", "logcat", "-d", "-t", "120"], capture_output=True, text=True, timeout=8)
        log_file.write_text(res.stdout or res.stderr, encoding="utf-8")
    except Exception as exc:
        log_file.write_text(f"logcat unavailable: {exc}\n", encoding="utf-8")
    return str(shot_file), str(log_file)
