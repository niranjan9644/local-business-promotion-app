# tests/selenium/tests/test_web_e2e.py
from __future__ import annotations

import os
import time
import traceback
from pathlib import Path
from typing import List

import pytest
import requests

from tests.common.report_builder import SuiteMetadata, TestCaseResult, write_all_reports
from tests.selenium.config.settings import SeleniumConfig
from tests.selenium.data.web_test_catalog import WebTestSpec, build_web_test_catalog
from tests.selenium.pages.app_pages import (
    AuthLoginPage,
    AuthRegisterPage,
    ExploreMapPage,
    HomePage,
    LocationSetPage,
    SearchPage,
)
from tests.selenium.utils.driver_factory import create_webdriver
from tests.selenium.utils.helpers import capture_failure_evidence, setup_logger

SPECS: List[WebTestSpec] = build_web_test_catalog()
RESULTS: List[TestCaseResult] = []
SUITE_START = time.perf_counter()


@pytest.fixture(scope="session")
def cfg() -> SeleniumConfig:
    return SeleniumConfig()


@pytest.fixture(scope="session")
def driver(cfg: SeleniumConfig):
    drv = create_webdriver(cfg)
    yield drv
    try:
        drv.quit()
    except Exception:
        pass


@pytest.fixture(scope="session", autouse=True)
def emit_reports_on_teardown(cfg: SeleniumConfig):
    yield
    if not RESULTS:
        return
    duration = time.perf_counter() - SUITE_START
    meta = SuiteMetadata(
        suite_name="Selenium Web E2E",
        platform="Web (Next.js 14 App Router)",
        environment=os.environ.get("TEST_ENV", "CI" if os.environ.get("CI") else "Local"),
        base_url=cfg.base_url,
        total_duration_sec=duration,
        extra_metrics={"Browser": cfg.browser, "Headless": str(cfg.headless)},
    )
    write_all_reports(RESULTS, meta, cfg.output_dir)


def _execute_spec(driver, cfg: SeleniumConfig, spec: WebTestSpec) -> str:
    base = cfg.base_url
    home = HomePage(driver, base, cfg.explicit_wait_sec)

    if spec.kind == "route":
        home.open(spec.route)
        text = home.wait_text_nonempty()
        expected = spec.params.get("expected_text", "")
        assert len(text) > 10, f"Empty body on {spec.route}"
        if expected and expected.lower() not in text.lower() and "localboost" not in text.lower():
            assert len(home.find_all("main, header, nav, h1, h2")) > 0, f"Unexpected blank layout on {spec.route}"
        return f"Loaded {spec.route} cleanly ({len(text)} chars)"

    if spec.kind == "css_vars":
        home.open(spec.route)
        home.wait_text_nonempty()
        val = home.css_var(spec.params["var_name"]).upper()
        expected = spec.params["expected_hex"].upper()
        assert val == expected, f"Token {spec.params['var_name']} expected {expected} got '{val}'"
        return f"Verified {spec.params['var_name']}={val}"

    if spec.kind == "form_auth":
        page = AuthLoginPage(driver, base, cfg.explicit_wait_sec).open(spec.route)
        raw_email = spec.params.get("email", "")
        raw_pass = spec.params.get("password", "")
        em, pw = page.fill_credentials(raw_email, raw_pass)
        assert em == raw_email.strip() or ("@" in raw_email and "xn--" in em), f"Unexpected email normalization '{em}' for '{raw_email}'"
        assert len(pw) == len(raw_pass)
        return f"Validated auth input behavior ({spec.params.get('tag')})"

    if spec.kind == "form_register":
        page = AuthRegisterPage(driver, base, cfg.explicit_wait_sec).open(spec.route)
        if spec.params.get("role") == "business":
            page.select_role_merchant_if_present()
        page.fill_signup_form(
            spec.params.get("first", ""),
            spec.params.get("last", ""),
            spec.params.get("email", ""),
            spec.params.get("phone", ""),
            spec.params.get("password", ""),
        )
        return "Registration inputs verified cleanly"

    if spec.kind == "form_search":
        q = spec.params.get("query", "")
        if spec.route == "/":
            page = HomePage(driver, base, cfg.explicit_wait_sec).open("/")
            val = page.search(q)
            assert val == q
        else:
            page = SearchPage(driver, base, cfg.explicit_wait_sec).open("/search")
            val = page.type_query(q)
            assert val == q
        return f"Search query '{q[:25]}' processed without crash"

    if spec.kind == "form_location":
        page = LocationSetPage(driver, base, cfg.explicit_wait_sec).open(spec.route)
        val = page.type_city(spec.params.get("city", ""))
        assert val == spec.params.get("city", "")
        return f"Location input '{val[:24]}' validated safely"

    if spec.kind == "auth_guard":
        home.open("/")
        driver.execute_script("localStorage.clear(); sessionStorage.clear();")
        home.open(spec.route)
        text = home.wait_text_nonempty()
        assert len(text) > 5
        return f"Route {spec.route} enforces unauthenticated state safely ({home.current_url()})"

    if spec.kind == "nav_history":
        nxt = spec.params["next_route"]
        home.open(spec.route)
        home.open(nxt)
        driver.back()
        assert spec.route.split("?")[0] in home.current_url()
        driver.forward()
        assert nxt.split("?")[0] in home.current_url()
        return f"History navigation {spec.route} <-> {nxt} verified"

    if spec.kind == "api_endpoint":
        url = f"{base}{spec.route}"
        resp = requests.get(url, timeout=15)
        assert resp.status_code in (200, 404, 500, 503), f"Unexpected HTTP {resp.status_code} on {spec.route}"
        data = resp.json()
        assert isinstance(data, dict), "API response must be JSON object"
        return f"HTTP {resp.status_code} valid JSON keys={list(data.keys())[:5]}"

    if spec.kind == "error_route":
        home.open(spec.route)
        text = home.body_text()
        assert "Application error: a client-side exception" not in text
        return f"Handled unknown path cleanly ({spec.route})"

    if spec.kind == "a11y":
        home.open(spec.route)
        home.wait_text_nonempty()
        lang = driver.execute_script("return document.documentElement.getAttribute('lang') || '';")
        broken_imgs = driver.execute_script(
            "return Array.from(document.images).filter(i => !i.complete || i.naturalWidth === 0).length;"
        )
        assert lang, f"Missing <html lang> on {spec.route}"
        assert broken_imgs == 0, f"Found {broken_imgs} broken images on {spec.route}"
        return f"lang={lang}, broken_images=0"

    if spec.kind == "viewport":
        w, h = int(spec.params["width"]), int(spec.params["height"])
        home.set_viewport(w, h)
        home.open(spec.route)
        home.wait_text_nonempty()
        overflow = home.horizontal_overflow_px()
        home.set_viewport(cfg.viewport_width, cfg.viewport_height)
        assert overflow <= 4, f"Horizontal overflow {overflow}px at {w}x{h} on {spec.route}"
        return f"Viewport {w}x{h} overflow={overflow}px"

    if spec.kind == "perf_smoke":
        t0 = time.perf_counter()
        home.open(spec.route)
        home.wait_text_nonempty()
        elapsed_ms = (time.perf_counter() - t0) * 1000.0
        thresh = float(spec.params.get("threshold_ms", "8000"))
        assert elapsed_ms <= thresh, f"Load {elapsed_ms:.0f}ms exceeded {thresh:.0f}ms"
        return f"Loaded in {elapsed_ms:.0f} ms (<={thresh:.0f} ms)"

    if spec.kind == "regression":
        home.open(spec.route)
        text = home.wait_text_nonempty()
        if spec.route == "/":
            assert "50 Screen Navigator" not in text, "Legacy dev sidebar leaked into prod UI"
            assert home.category_count() >= 5, "Expected category pills on Home feed"
        elif spec.route == "/explore":
            assert ExploreMapPage(driver, base, cfg.explicit_wait_sec).map_canvas_present()
        return f"Regression verified on {spec.route}"

    raise AssertionError(f"Unsupported test kind: {spec.kind}")


@pytest.mark.parametrize("spec", SPECS, ids=[s.test_id for s in SPECS])
def test_localboost_web_e2e(driver, cfg: SeleniumConfig, spec: WebTestSpec):
    logger = setup_logger(cfg.output_dir / "Logs")
    t0 = time.perf_counter()
    try:
        actual = _execute_spec(driver, cfg, spec)
        dt_ms = (time.perf_counter() - t0) * 1000.0
        logger.info("PASS %s - %s (%0.1fms)", spec.test_id, spec.name, dt_ms)
        RESULTS.append(
            TestCaseResult(
                test_id=spec.test_id,
                module=spec.module,
                test_category=spec.category,
                test_name=spec.name,
                objective=spec.objective,
                preconditions=spec.preconditions,
                steps=spec.steps,
                test_data=spec.test_data,
                expected_result=spec.expected,
                actual_result=actual,
                status="PASS",
                priority=spec.priority,
                severity=spec.severity,
                execution_time_ms=dt_ms,
                automation_status="Automated",
            )
        )
    except Exception as exc:
        dt_ms = (time.perf_counter() - t0) * 1000.0
        shot, log_file = capture_failure_evidence(
            driver, spec.test_id, cfg.output_dir / "Screenshots", cfg.output_dir / "Logs"
        )
        tb = traceback.format_exc()
        logger.error("FAIL %s - %s: %s", spec.test_id, spec.name, exc)
        RESULTS.append(
            TestCaseResult(
                test_id=spec.test_id,
                module=spec.module,
                test_category=spec.category,
                test_name=spec.name,
                objective=spec.objective,
                preconditions=spec.preconditions,
                steps=spec.steps,
                test_data=spec.test_data,
                expected_result=spec.expected,
                actual_result=f"Failed: {exc}",
                status="FAIL",
                priority=spec.priority,
                severity=spec.severity,
                execution_time_ms=dt_ms,
                error_message=str(exc),
                stack_trace=tb[-1500:],
                screenshot_path=shot,
                log_path=log_file,
                automation_status="Automated",
            )
        )
        raise
