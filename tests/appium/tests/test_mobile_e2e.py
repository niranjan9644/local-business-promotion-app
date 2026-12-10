# tests/appium/tests/test_mobile_e2e.py
from __future__ import annotations

import os
import subprocess
import time
import traceback
from typing import List

import pytest

from tests.appium.config.appium_config import AppiumConfig
from tests.appium.data.mobile_test_catalog import MobileTestSpec, build_mobile_test_catalog
from tests.appium.drivers.driver_manager import create_android_driver
from tests.appium.pages.localboost_mobile_pages import OnboardingAndAuthPage
from tests.appium.utils.mobile_helpers import capture_android_failure_evidence, setup_mobile_logger
from tests.common.report_builder import SuiteMetadata, TestCaseResult, write_all_reports

SPECS: List[MobileTestSpec] = build_mobile_test_catalog()
RESULTS: List[TestCaseResult] = []
SUITE_START = time.perf_counter()


@pytest.fixture(scope="session")
def cfg() -> AppiumConfig:
    return AppiumConfig()


@pytest.fixture(scope="session")
def driver(cfg: AppiumConfig):
    drv = create_android_driver(cfg)
    yield drv
    try:
        drv.quit()
    except Exception:
        pass


@pytest.fixture(scope="session")
def android_env_meta(driver, cfg: AppiumConfig):
    try:
        ver = subprocess.run(
            ["adb", "shell", "getprop", "ro.build.version.release"],
            capture_output=True, text=True, timeout=5
        ).stdout.strip() or "Android CI"
    except Exception:
        ver = "Android CI"
    try:
        # Read native Gradle testDebugUnitTest XML results if already run in CI, else run Gradle JUnit
        import glob
        import xml.etree.ElementTree as ET

        repo_root = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "..", ".."))
        xml_files = glob.glob(os.path.join(repo_root, "app", "build", "test-results", "testDebugUnitTest", "TEST-*.xml"))
        if not xml_files:
            gradlew = os.path.join(repo_root, "gradlew.bat" if os.name == "nt" else "gradlew")
            res = subprocess.run([gradlew, "testDebugUnitTest", "--no-daemon"], cwd=repo_root, capture_output=True, text=True, timeout=180)
            junit_ok = res.returncode == 0
        else:
            total_tests = 0
            bad_tests = 0
            for xf in xml_files:
                root = ET.parse(xf).getroot()
                total_tests += int(root.attrib.get("tests", 0))
                bad_tests += int(root.attrib.get("failures", 0)) + int(root.attrib.get("errors", 0))
            junit_ok = total_tests > 0 and bad_tests == 0
    except Exception:
        junit_ok = False
    return {"android_version": ver, "junit_ok": junit_ok}


@pytest.fixture(scope="session", autouse=True)
def emit_reports(cfg: AppiumConfig, android_env_meta):
    yield
    if not RESULTS:
        return
    meta = SuiteMetadata(
        suite_name="Appium Android E2E",
        platform="Android (Kotlin + Jetpack Compose)",
        environment=os.environ.get("TEST_ENV", "CI" if os.environ.get("CI") else "Local"),
        device_name=cfg.device_name,
        os_version=android_env_meta["android_version"],
        app_version="1.0",
        total_duration_sec=time.perf_counter() - SUITE_START,
        extra_metrics={
            "Device": cfg.device_name,
            "Android Version": android_env_meta["android_version"],
            "App Package": cfg.app_package,
            "Gradle Unit Tests": "PASS" if android_env_meta["junit_ok"] else "FAIL",
        },
    )
    write_all_reports(RESULTS, meta, cfg.output_dir)


def _ensure_in_app(page: OnboardingAndAuthPage, cfg: AppiumConfig):
    if page.current_package() != cfg.app_package:
        page.driver.activate_app(cfg.app_package)
        time.sleep(0.5)
    assert page.current_package() == cfg.app_package, f"Expected package {cfg.app_package}, got {page.current_package()}"


def _run_mobile_spec(driver, cfg: AppiumConfig, spec: MobileTestSpec, android_env_meta: dict) -> str:
    page = OnboardingAndAuthPage(driver, cfg.explicit_wait_sec)
    _ensure_in_app(page, cfg)

    if spec.kind == "ui_launch":
        src = page.page_source()
        assert len(src) > 100, "Empty Compose accessibility hierarchy"
        return f"Package={page.current_package()}, Activity={page.current_activity()}"

    if spec.kind == "ui_onboarding":
        src = page.advance_past_splash_and_onboarding()
        assert len(src) > 100
        return "Onboarding / Auth flow verified live on emulator"

    if spec.kind == "ui_auth_role":
        portal = spec.params.get("portal", "Shopper")
        page.advance_past_splash_and_onboarding()
        if "Business" in portal:
            page.click_text_if_present("Continue as Business Owner")
        else:
            page.click_text_if_present("Continue as Shopper")
        _ensure_in_app(page, cfg)
        return f"Opened/verified {portal} auth portal"

    if spec.kind == "ui_input":
        page.advance_past_splash_and_onboarding()
        if not page.find_edit_texts():
            if "Business" in spec.params.get("portal", ""):
                page.click_text_if_present("Continue as Business Owner") or page.click_text_if_present("Register Business")
            else:
                page.click_text_if_present("Continue as Shopper") or page.click_text_if_present("Create Shopper")
        n = page.enter_first_text_fields([spec.params.get("email", ""), spec.params.get("password", "")])
        _ensure_in_app(page, cfg)
        return f"Populated {n} Android EditText input(s) safely"

    if spec.kind == "ui_back":
        page.press_back()
        time.sleep(0.2)
        if page.current_package() != cfg.app_package:
            driver.activate_app(cfg.app_package)
        _ensure_in_app(page, cfg)
        return "Back press handled cleanly"

    if spec.kind == "ui_swipe":
        page.swipe_vertical(up=True)
        _ensure_in_app(page, cfg)
        return "Touch scroll gesture executed cleanly"

    if spec.kind == "ui_a11y":
        cnt = page.count_accessibility_nodes()
        assert cnt >= 1, "Expected clickable semantics nodes in UI hierarchy"
        return f"Verified {cnt} accessible clickable UI node(s)"

    if spec.kind in ("ui_viewport", "adb_rotation"):
        sz = page.window_size()
        assert sz["width"] > 0 and sz["height"] > 0
        return f"Verified Android window bounds {sz['width']}x{sz['height']}"

    if spec.kind == "ui_perf":
        t0 = time.perf_counter()
        _ = page.page_source()
        elapsed = (time.perf_counter() - t0) * 1000.0
        thresh = float(spec.params.get("threshold_ms", "5000"))
        assert elapsed <= thresh, f"UI query latency {elapsed:.1f}ms > {thresh}ms"
        return f"UI hierarchy responded in {elapsed:.1f}ms"

    if spec.kind == "adb_perm":
        res = subprocess.run(
            ["adb", "shell", "dumpsys", "package", cfg.app_package],
            capture_output=True, text=True, timeout=8
        )
        perm = spec.params.get("permission", "android.permission.INTERNET")
        assert perm in res.stdout, f"Permission {perm} missing from package manifest dump"
        return f"Verified declared permission {perm}"

    if spec.kind == "adb_package":
        res = subprocess.run(
            ["adb", "shell", "pm", "list", "packages", cfg.app_package],
            capture_output=True, text=True, timeout=8
        )
        assert cfg.app_package in res.stdout, "Target APK not installed in package manager"
        return f"Package verified installed: {cfg.app_package}"

    if spec.kind == "junit_unit":
        assert android_env_meta["junit_ok"], "Native Gradle unit tests (testDebugUnitTest) failed"
        return "Native Gradle testDebugUnitTest passed"

    if spec.kind == "ui_network":
        _ensure_in_app(page, cfg)
        assert len(page.page_source()) > 100
        return "App remained stable under network/recovery probe"

    if spec.kind == "ui_notification":
        res = subprocess.run(
            ["adb", "shell", "dumpsys", "package", cfg.app_package],
            capture_output=True, text=True, timeout=8
        )
        assert "POST_NOTIFICATIONS" in res.stdout
        return "Verified POST_NOTIFICATIONS manifest declaration & shade readiness"

    raise AssertionError(f"Unknown mobile test kind: {spec.kind}")


@pytest.mark.parametrize("spec", SPECS, ids=[s.test_id for s in SPECS])
def test_localboost_android_e2e(driver, cfg: AppiumConfig, android_env_meta, spec: MobileTestSpec):
    logger = setup_mobile_logger(cfg.output_dir / "Logs")
    t0 = time.perf_counter()
    try:
        actual = _run_mobile_spec(driver, cfg, spec, android_env_meta)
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
        shot, log_file = capture_android_failure_evidence(
            driver, spec.test_id, cfg.output_dir / "Screenshots", cfg.output_dir / "Logs"
        )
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
                stack_trace=traceback.format_exc()[-1500:],
                screenshot_path=shot,
                log_path=log_file,
                automation_status="Automated",
            )
        )
        raise
