# tests/selenium/pages/base_page.py
from __future__ import annotations

from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

from tests.selenium.utils.helpers import wait_for_document_ready


class BasePage:
    def __init__(self, driver, base_url: str, timeout: int = 12):
        self.driver = driver
        self.base_url = base_url.rstrip("/")
        self.timeout = timeout

    def open(self, route: str = "/"):
        target = f"{self.base_url}{route if route.startswith('/') else '/' + route}"
        self.driver.get(target)
        wait_for_document_ready(self.driver, self.timeout)
        return self

    def title(self) -> str:
        return self.driver.title or ""

    def current_url(self) -> str:
        return self.driver.current_url or ""

    def body_text(self) -> str:
        el = WebDriverWait(self.driver, self.timeout).until(
            EC.presence_of_element_located((By.TAG_NAME, "body"))
        )
        return el.text or ""

    def wait_text_nonempty(self) -> str:
        WebDriverWait(self.driver, self.timeout).until(
            lambda d: len((d.find_element(By.TAG_NAME, "body").text or "").strip()) > 0
        )
        return self.body_text()

    def set_viewport(self, width: int, height: int):
        self.driver.set_window_size(width, height)

    def horizontal_overflow_px(self) -> int:
        return int(
            self.driver.execute_script(
                "return Math.max(0, document.documentElement.scrollWidth - window.innerWidth);"
            )
            or 0
        )

    def css_var(self, var_name: str) -> str:
        return (
            self.driver.execute_script(
                "return getComputedStyle(document.documentElement).getPropertyValue(arguments[0]).trim();",
                var_name,
            )
            or ""
        )

    def find_all(self, css_selector: str):
        return self.driver.find_elements(By.CSS_SELECTOR, css_selector)

    def click_first(self, css_selector: str) -> bool:
        els = self.find_all(css_selector)
        if not els:
            return False
        self.driver.execute_script("arguments[0].scrollIntoView({block:'center'});", els[0])
        els[0].click()
        return True
