# tests/selenium/pages/app_pages.py
from __future__ import annotations

from selenium.webdriver.common.by import By
from selenium.webdriver.common.keys import Keys
from selenium.webdriver.support.ui import WebDriverWait

from tests.selenium.pages.base_page import BasePage


class HomePage(BasePage):
    ROUTE = "/"
    SEARCH_INPUT = "input[placeholder*='Search cafes']"
    CATEGORY_PILLS = "button.cat-pill"
    NEARBY_CONTAINER = "#nearby-businesses-list"

    def search(self, term: str):
        inputs = self.find_all(self.SEARCH_INPUT)
        if not inputs:
            inputs = self.find_all("input[type='text']")
        assert inputs, "Search input not found on HomePage"
        inp = inputs[0]
        inp.clear()
        inp.send_keys(term)
        return inp.get_attribute("value")

    def category_count(self) -> int:
        return len(self.find_all(self.CATEGORY_PILLS))

    def has_nearby_container(self) -> bool:
        return len(self.find_all(self.NEARBY_CONTAINER)) > 0


class AuthLoginPage(BasePage):
    ROUTE = "/auth/login"

    def fill_credentials(self, email: str, password: str):
        email_inp = self.find_all("input[type='email']")
        pass_inp = self.find_all("input[type='password']")
        assert email_inp and pass_inp, "Login inputs missing on /auth/login"
        email_inp[0].clear()
        email_inp[0].send_keys(email)
        pass_inp[0].clear()
        pass_inp[0].send_keys(password)
        return email_inp[0].get_attribute("value"), pass_inp[0].get_attribute("value")

    def submit(self):
        btns = self.find_all("button[type='submit']")
        assert btns, "Submit button missing on /auth/login"
        btns[0].click()


class AuthRegisterPage(BasePage):
    ROUTE = "/auth/register"

    def select_role_merchant_if_present(self):
        for btn in self.find_all("button"):
            if "Business" in (btn.text or "") or "Merchant" in (btn.text or ""):
                btn.click()
                return True
        return False

    def fill_signup_form(self, first: str, last: str, email: str, phone: str, password: str):
        inputs = self.find_all("input")
        assert len(inputs) >= 4, f"Expected registration inputs, found {len(inputs)}"
        email_els = self.find_all("input[type='email']")
        pass_els = self.find_all("input[type='password']")
        if email_els:
            email_els[0].clear()
            email_els[0].send_keys(email)
        if pass_els:
            pass_els[0].clear()
            pass_els[0].send_keys(password)
        text_els = self.find_all("input[type='text']")
        if len(text_els) >= 1:
            text_els[0].clear()
            text_els[0].send_keys(first)
        if len(text_els) >= 2:
            text_els[1].clear()
            text_els[1].send_keys(last)
        tel_els = self.find_all("input[type='tel']")
        if tel_els:
            tel_els[0].clear()
            tel_els[0].send_keys(phone)


class ExploreMapPage(BasePage):
    ROUTE = "/explore"

    def map_canvas_present(self) -> bool:
        WebDriverWait(self.driver, self.timeout).until(
            lambda d: len(d.find_elements(By.CSS_SELECTOR, ".leaflet-container, main, aside")) > 0
        )
        return len(self.find_all(".leaflet-container")) > 0 or len(self.find_all("aside")) > 0


class DealsPage(BasePage):
    ROUTE = "/deals"


class CategoriesPage(BasePage):
    ROUTE = "/categories"


class SearchPage(BasePage):
    ROUTE = "/search"

    def type_query(self, query: str):
        inputs = self.find_all("input[type='text'], input[type='search']")
        assert inputs, "Search input missing on /search"
        inputs[0].clear()
        inputs[0].send_keys(query)
        inputs[0].send_keys(Keys.RETURN)
        return inputs[0].get_attribute("value")


class LocationSetPage(BasePage):
    ROUTE = "/location/set"

    def type_city(self, city: str):
        inputs = self.find_all("input")
        assert inputs, "Location search input missing on /location/set"
        inputs[0].clear()
        inputs[0].send_keys(city)
        return inputs[0].get_attribute("value")
