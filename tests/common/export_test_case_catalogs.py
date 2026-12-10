# tests/common/export_test_case_catalogs.py
"""
Exports structured pre-execution catalogs for all 4 testing pillars into `test-cases/`:
  - appium_test_cases.xlsx (+ .csv)
  - selenium_test_cases.xlsx (+ .csv)
  - load_test_cases.xlsx (+ .csv)
  - dast_test_cases.xlsx (+ .csv)
"""
from __future__ import annotations

import csv
import sys
from pathlib import Path

import openpyxl
from openpyxl.styles import Font, PatternFill
from openpyxl.utils import get_column_letter

REPO_ROOT = Path(__file__).resolve().parents[2]
if str(REPO_ROOT) not in sys.path:
    sys.path.insert(0, str(REPO_ROOT))

from tests.appium.data.mobile_test_catalog import build_mobile_test_catalog
from tests.dast.security_catalog import build_security_test_catalog
from tests.load.test_cases.load_test_catalog import build_load_test_catalog
from tests.selenium.data.web_test_catalog import build_web_test_catalog


def _write_table(xlsx_path: Path, csv_path: Path, title: str, headers: list[str], rows: list[list]):
    xlsx_path.parent.mkdir(parents=True, exist_ok=True)
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = title[:31]
    ws.append(headers)
    for c in ws[1]:
        c.fill = PatternFill("solid", fgColor="12122B")
        c.font = Font(color="FFFFFF", bold=True)
    for r in rows:
        ws.append(r)
    for col in ws.columns:
        letter = get_column_letter(col[0].column)
        ws.column_dimensions[letter].width = 34
    wb.save(xlsx_path)

    with open(csv_path, "w", encoding="utf-8", newline="") as fp:
        w = csv.writer(fp)
        w.writerow(headers)
        w.writerows(rows)


def main() -> int:
    out = REPO_ROOT / "test-cases"
    web_specs = build_web_test_catalog()
    _write_table(
        out / "selenium_test_cases.xlsx",
        out / "selenium_test_cases.csv",
        "Selenium Web Cases",
        ["Test ID", "Module", "Category", "Test Name", "Objective", "Preconditions", "Steps", "Test Data", "Expected Result", "Priority", "Severity", "Route"],
        [[s.test_id, s.module, s.category, s.name, s.objective, s.preconditions, s.steps, s.test_data, s.expected, s.priority, s.severity, s.route] for s in web_specs],
    )

    mob_specs = build_mobile_test_catalog()
    _write_table(
        out / "appium_test_cases.xlsx",
        out / "appium_test_cases.csv",
        "Appium Mobile Cases",
        ["Test ID", "Module", "Category", "Test Name", "Objective", "Preconditions", "Steps", "Test Data", "Expected Result", "Priority", "Severity"],
        [[s.test_id, s.module, s.category, s.name, s.objective, s.preconditions, s.steps, s.test_data, s.expected, s.priority, s.severity] for s in mob_specs],
    )

    load_specs = build_load_test_catalog()
    _write_table(
        out / "load_test_cases.xlsx",
        out / "load_test_cases.csv",
        "Load Test Cases",
        ["Test ID", "Module", "Scenario", "Endpoint", "Users", "Spawn Rate", "Duration (s)", "Threshold Avg (ms)", "Threshold P95 (ms)", "Priority"],
        [[s.test_id, s.module, s.scenario, s.endpoint, s.users, s.spawn_rate, s.duration_s, s.threshold_avg_ms, s.threshold_p95_ms, s.priority] for s in load_specs],
    )

    sec_specs = build_security_test_catalog()
    _write_table(
        out / "dast_test_cases.xlsx",
        out / "dast_test_cases.csv",
        "Security & DAST Cases",
        ["Test ID", "Category", "Title", "Objective", "Preconditions", "Steps", "Test Data", "Expected Result", "CWE", "OWASP", "Severity", "Target"],
        [[s.test_id, s.category, s.title, s.objective, s.preconditions, s.steps, s.test_data, s.expected_result, s.cwe, s.owasp, s.severity, s.target] for s in sec_specs],
    )
    print(f"Exported catalogs: Selenium={len(web_specs)}, Appium={len(mob_specs)}, Load={len(load_specs)}, DAST={len(sec_specs)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
