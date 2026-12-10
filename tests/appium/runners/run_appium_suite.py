# tests/appium/runners/run_appium_suite.py
from __future__ import annotations

import os
import sys
from pathlib import Path

import pytest


def main() -> int:
    repo_root = Path(__file__).resolve().parents[3]
    sys.path.insert(0, str(repo_root))
    os.environ.setdefault("PYTHONPATH", str(repo_root))
    test_file = str(Path(__file__).resolve().parents[1] / "tests" / "test_mobile_e2e.py")
    xml_out = repo_root / "Test Results" / "appium" / "junit.xml"
    xml_out.parent.mkdir(parents=True, exist_ok=True)
    return pytest.main([test_file, "-v", "--reruns", "1", f"--junitxml={xml_out}"])


if __name__ == "__main__":
    raise SystemExit(main())
