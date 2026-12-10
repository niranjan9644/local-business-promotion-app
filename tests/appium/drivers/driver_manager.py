# tests/appium/drivers/driver_manager.py
from __future__ import annotations

from appium import webdriver
from appium.options.android import UiAutomator2Options

from tests.appium.config.appium_config import AppiumConfig


def create_android_driver(cfg: AppiumConfig) -> webdriver.Remote:
    opts = UiAutomator2Options()
    opts.platform_name = cfg.platform_name
    opts.automation_name = cfg.automation_name
    opts.device_name = cfg.device_name
    opts.app_package = cfg.app_package
    opts.app_activity = cfg.app_activity
    opts.new_command_timeout = cfg.command_timeout
    opts.auto_grant_permissions = True
    opts.no_reset = False
    opts.set_capability("appium:appWaitActivity", "*")
    opts.set_capability("appium:uiautomator2ServerInstallTimeout", 60000)
    opts.set_capability("appium:adbExecTimeout", 45000)
    opts.set_capability("appium:unicodeKeyboard", True)
    opts.set_capability("appium:resetKeyboard", True)
    opts.set_capability("appium:disableWindowAnimation", True)
    if cfg.apk_path:
        from pathlib import Path

        if Path(cfg.apk_path).exists():
            opts.app = cfg.apk_path

    driver = webdriver.Remote(cfg.server_url, options=opts)
    driver.implicitly_wait(0)
    return driver
