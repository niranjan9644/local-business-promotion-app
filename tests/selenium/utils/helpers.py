# tests/selenium/utils/helpers.py
from __future__ import annotations

import logging
from pathlib import Path
from selenium.common.exceptions import TimeoutException
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait


def setup_logger(log_dir: Path) -> logging.Logger:
    log_dir.mkdir(parents=True, exist_ok=True)
    logger = logging.getLogger("localboost.selenium")
    logger.setLevel(logging.INFO)
    if not logger.handlers:
        fh = logging.FileHandler(log_dir / "selenium_execution.log", encoding="utf-8")
        fh.setFormatter(logging.Formatter("%(asctime)s [%(levelname)s] %(message)s"))
        logger.addHandler(fh)
    return logger


def wait_for_document_ready(driver, timeout: int = 12):
    WebDriverWait(driver, timeout).until(
        lambda d: d.execute_script("return document.readyState") == "complete"
    )


def wait_visible(driver, by: By, locator: str, timeout: int = 12):
    return WebDriverWait(driver, timeout).until(EC.visibility_of_element_located((by, locator)))


def capture_failure_evidence(driver, test_id: str, screenshot_dir: Path, log_dir: Path) -> tuple[str, str]:
    screenshot_dir.mkdir(parents=True, exist_ok=True)
    log_dir.mkdir(parents=True, exist_ok=True)
    shot_file = screenshot_dir / f"{test_id}.png"
    log_file = log_dir / f"{test_id}_browser.log"
    try:
        driver.save_screenshot(str(shot_file))
    except Exception:
        pass
    try:
        entries = driver.get_log("browser")
        log_file.write_text("\n".join(str(e) for e in entries), encoding="utf-8")
    except Exception:
        log_file.write_text(f"URL={getattr(driver, 'current_url', '')}\n", encoding="utf-8")
    return str(shot_file), str(log_file)
