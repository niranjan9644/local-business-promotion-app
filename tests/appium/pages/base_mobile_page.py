# tests/appium/pages/base_mobile_page.py
from __future__ import annotations

from typing import List
from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait


class BaseMobilePage:
    def __init__(self, driver, wait_sec: int = 12):
        self.driver = driver
        self.wait = WebDriverWait(driver, wait_sec)

    def current_package(self) -> str:
        return self.driver.current_package or ""

    def current_activity(self) -> str:
        return self.driver.current_activity or ""

    def page_source(self) -> str:
        return self.driver.page_source or ""

    def find_by_text_contains(self, text: str) -> List:
        xpath = f"//*[contains(@text, \"{text}\") or contains(@content-desc, \"{text}\")]"
        return self.driver.find_elements(AppiumBy.XPATH, xpath)

    def click_text_if_present(self, text: str) -> bool:
        els = self.find_by_text_contains(text)
        if not els:
            return False
        els[0].click()
        return True

    def find_edit_texts(self) -> List:
        return self.driver.find_elements(AppiumBy.CLASS_NAME, "android.widget.EditText")

    def press_back(self):
        self.driver.press_keycode(4)

    def window_size(self) -> dict:
        return self.driver.get_window_size()

    def swipe_vertical(self, up: bool = True):
        sz = self.window_size()
        x = sz["width"] // 2
        y1 = int(sz["height"] * (0.75 if up else 0.30))
        y2 = int(sz["height"] * (0.28 if up else 0.78))
        self.driver.swipe(x, y1, x, y2, 350)
