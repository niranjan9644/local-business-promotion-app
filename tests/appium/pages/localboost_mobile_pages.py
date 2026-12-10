# tests/appium/pages/localboost_mobile_pages.py
from __future__ import annotations

from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support.ui import WebDriverWait

from tests.appium.pages.base_mobile_page import BaseMobilePage


class OnboardingAndAuthPage(BaseMobilePage):
    def advance_past_splash_and_onboarding(self) -> str:
        if self.find_edit_texts() or self.find_by_text_contains("Select your portal"):
            return self.page_source()
        WebDriverWait(self.driver, 10).until(
            lambda d: len(d.page_source or "") > 100
        )
        for _ in range(4):
            if self.find_edit_texts() or self.find_by_text_contains("Select your portal"):
                break
            if self.click_text_if_present("Skip"):
                break
            if self.click_text_if_present("Get Started"):
                break
            if self.click_text_if_present("Next"):
                continue
        return self.page_source()

    def open_shopper_signin(self) -> bool:
        self.advance_past_splash_and_onboarding()
        return self.click_text_if_present("Continue as Shopper")

    def open_business_signin(self) -> bool:
        self.advance_past_splash_and_onboarding()
        return self.click_text_if_present("Continue as Business Owner")

    def open_shopper_signup(self) -> bool:
        self.advance_past_splash_and_onboarding()
        return self.click_text_if_present("Create Shopper Account")

    def open_business_signup(self) -> bool:
        self.advance_past_splash_and_onboarding()
        return self.click_text_if_present("Register Business Account")

    def enter_first_text_fields(self, values: list[str]) -> int:
        fields = self.find_edit_texts()
        filled = 0
        for field, val in zip(fields, values):
            try:
                field.click()
                field.clear()
                if val:
                    field.send_keys(val)
                filled += 1
            except Exception:
                pass
        return filled

    def count_accessibility_nodes(self) -> int:
        nodes = self.driver.find_elements(AppiumBy.XPATH, "//*[@clickable='true']")
        return len(nodes)
