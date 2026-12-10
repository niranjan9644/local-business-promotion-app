# tests/selenium/utils/driver_factory.py
from __future__ import annotations

import os
import shutil
from selenium import webdriver
from selenium.webdriver.chrome.options import Options as ChromeOptions
from selenium.webdriver.edge.options import Options as EdgeOptions

from tests.selenium.config.settings import SeleniumConfig


def create_webdriver(cfg: SeleniumConfig):
    if cfg.browser == "edge":
        opts = EdgeOptions()
        if cfg.headless:
            opts.add_argument("--headless=new")
        opts.add_argument("--no-sandbox")
        opts.add_argument("--disable-dev-shm-usage")
        opts.add_argument(f"--window-size={cfg.viewport_width},{cfg.viewport_height}")
        driver = webdriver.Edge(options=opts)
    else:
        opts = ChromeOptions()
        if cfg.headless:
            opts.add_argument("--headless=new")
        opts.add_argument("--no-sandbox")
        opts.add_argument("--disable-dev-shm-usage")
        opts.add_argument("--disable-gpu")
        opts.add_argument(f"--window-size={cfg.viewport_width},{cfg.viewport_height}")
        opts.set_capability("goog:loggingPrefs", {"browser": "ALL"})
        # Detect Chromium/Chrome binary across Linux CI and Windows local machines
        for candidate in (
            "/usr/bin/chromium",
            "/usr/bin/chromium-browser",
            "/usr/bin/google-chrome",
            r"C:\Program Files\Google\Chrome\Application\chrome.exe",
            r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
            shutil.which("chrome"),
            shutil.which("google-chrome"),
        ):
            if candidate and os.path.exists(candidate):
                opts.binary_location = candidate
                break
        driver = webdriver.Chrome(options=opts)

    driver.implicitly_wait(cfg.implicit_wait_sec)
    driver.set_page_load_timeout(cfg.page_load_timeout_sec)
    return driver
