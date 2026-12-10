# tests/common/report_builder.py
"""
Enterprise QA Reporting Engine for LocalBoost (Web + Android).
Generates multi-sheet Excel workbooks, interactive HTML dashboards,
JSON execution payloads, Markdown summaries, and GitHub Step Summaries.
"""
from __future__ import annotations

import json
import os
from collections import defaultdict
from dataclasses import asdict, dataclass, field
from datetime import datetime, timezone
from html import escape
from pathlib import Path
from typing import Any, Dict, List, Optional

import openpyxl
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter


@dataclass
class TestCaseResult:
    __test__ = False
    test_id: str
    module: str
    test_category: str
    test_name: str
    objective: str
    preconditions: str
    steps: str
    test_data: str
    expected_result: str
    actual_result: str
    status: str  # PASS | FAIL | SKIPPED | BLOCKED
    priority: str = "P1"  # P0 | P1 | P2
    severity: str = "High"  # Critical | High | Medium | Low | Info
    execution_time_ms: float = 0.0
    error_message: str = ""
    stack_trace: str = ""
    screenshot_path: str = ""
    log_path: str = ""
    remarks: str = ""
    automation_status: str = "Automated"


@dataclass
class SuiteMetadata:
    suite_name: str  # Selenium | Appium | Load Testing | DAST Security
    platform: str  # Web (Next.js 14) | Android (Kotlin/Compose)
    environment: str = "CI"
    base_url: str = ""
    build_number: str = field(default_factory=lambda: os.environ.get("GITHUB_RUN_NUMBER", "local-1"))
    commit_sha: str = field(default_factory=lambda: os.environ.get("GITHUB_SHA", "local-dev")[:8])
    branch: str = field(default_factory=lambda: os.environ.get("GITHUB_REF_NAME", "master"))
    device_name: str = ""
    os_version: str = ""
    app_version: str = "1.0.0"
    timestamp: str = field(default_factory=lambda: datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC"))
    total_duration_sec: float = 0.0
    extra_metrics: Dict[str, Any] = field(default_factory=dict)


HEADER_FILL = PatternFill("solid", fgColor="12122B")
HEADER_FONT = Font(color="FFFFFF", bold=True, size=11)
ACCENT_FILL = PatternFill("solid", fgColor="F0632E")
PASS_FILL = PatternFill("solid", fgColor="DCFCE7")
PASS_FONT = Font(color="166534", bold=True)
FAIL_FILL = PatternFill("solid", fgColor="FEE2E2")
FAIL_FONT = Font(color="991B1B", bold=True)
SKIP_FILL = PatternFill("solid", fgColor="FEF3C7")
SKIP_FONT = Font(color="92400E", bold=True)
THIN_BORDER = Border(
    left=Side(style="thin", color="E5E7EB"),
    right=Side(style="thin", color="E5E7EB"),
    top=Side(style="thin", color="E5E7EB"),
    bottom=Side(style="thin", color="E5E7EB"),
)


def compute_metrics(results: List[TestCaseResult]) -> Dict[str, Any]:
    total = len(results)
    passed = sum(1 for r in results if r.status == "PASS")
    failed = sum(1 for r in results if r.status == "FAIL")
    skipped = sum(1 for r in results if r.status == "SKIPPED")
    blocked = sum(1 for r in results if r.status == "BLOCKED")
    executed = total - skipped - blocked
    pass_rate = round((passed / total) * 100.0, 2) if total else 0.0
    fail_rate = round((failed / total) * 100.0, 2) if total else 0.0

    by_module: Dict[str, Dict[str, int]] = defaultdict(lambda: {"total": 0, "passed": 0, "failed": 0, "skipped": 0, "blocked": 0})
    by_category: Dict[str, Dict[str, int]] = defaultdict(lambda: {"total": 0, "passed": 0, "failed": 0, "skipped": 0, "blocked": 0})

    for r in results:
        key = r.status.lower()
        for bucket, name in ((by_module, r.module), (by_category, r.test_category)):
            bucket[name]["total"] += 1
            if key == "pass":
                bucket[name]["passed"] += 1
            elif key == "fail":
                bucket[name]["failed"] += 1
            elif key == "skipped":
                bucket[name]["skipped"] += 1
            else:
                bucket[name]["blocked"] += 1

    return {
        "total": total,
        "executed": executed,
        "passed": passed,
        "failed": failed,
        "skipped": skipped,
        "blocked": blocked,
        "pass_rate": pass_rate,
        "fail_rate": fail_rate,
        "by_module": dict(by_module),
        "by_category": dict(by_category),
    }


def _style_header_row(ws, row_idx: int = 1):
    for cell in ws[row_idx]:
        cell.fill = HEADER_FILL
        cell.font = HEADER_FONT
        cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cell.border = THIN_BORDER
    ws.row_dimensions[row_idx].height = 24


def _auto_fit(ws, max_width: int = 55):
    for col in ws.columns:
        col_letter = get_column_letter(col[0].column)
        longest = 10
        for cell in col:
            val = str(cell.value or "")
            longest = max(longest, min(max_width, len(val.splitlines()[0]) + 3 if val else 10))
        ws.column_dimensions[col_letter].width = longest


def _write_case_rows(ws, rows: List[TestCaseResult]):
    headers = [
        "Test ID",
        "Module",
        "Test Category",
        "Test Name",
        "Objective",
        "Preconditions",
        "Steps",
        "Test Data",
        "Expected Result",
        "Actual Result",
        "Status",
        "Pass/Fail",
        "Priority",
        "Severity",
        "Execution Time (ms)",
        "Error/Failure Message",
        "Screenshot/Artifact",
        "Remarks",
        "Automation Status",
    ]
    ws.append(headers)
    _style_header_row(ws, 1)
    ws.freeze_panes = "A2"

    for r in rows:
        pass_fail = "Pass" if r.status == "PASS" else ("Fail" if r.status == "FAIL" else r.status.title())
        ws.append([
            r.test_id,
            r.module,
            r.test_category,
            r.test_name,
            r.objective,
            r.preconditions,
            r.steps,
            r.test_data,
            r.expected_result,
            r.actual_result,
            r.status,
            pass_fail,
            r.priority,
            r.severity,
            round(r.execution_time_ms, 2),
            r.error_message,
            r.screenshot_path or r.log_path,
            r.remarks,
            r.automation_status,
        ])
        row_cells = ws[ws.max_row]
        for cell in row_cells:
            cell.border = THIN_BORDER
            cell.alignment = Alignment(vertical="top", wrap_text=True)
        status_cell = row_cells[10]
        pf_cell = row_cells[11]
        if r.status == "PASS":
            status_cell.fill = pf_cell.fill = PASS_FILL
            status_cell.font = pf_cell.font = PASS_FONT
        elif r.status == "FAIL":
            status_cell.fill = pf_cell.fill = FAIL_FILL
            status_cell.font = pf_cell.font = FAIL_FONT
        else:
            status_cell.fill = pf_cell.fill = SKIP_FILL
            status_cell.font = pf_cell.font = SKIP_FONT

    _auto_fit(ws)


def generate_excel_reports(
    results: List[TestCaseResult],
    meta: SuiteMetadata,
    excel_dir: Path,
    extra_sheets: Optional[Dict[str, List[List[Any]]]] = None,
) -> Dict[str, Path]:
    excel_dir.mkdir(parents=True, exist_ok=True)
    metrics = compute_metrics(results)
    passed_rows = [r for r in results if r.status == "PASS"]
    failed_rows = [r for r in results if r.status == "FAIL"]
    skipped_rows = [r for r in results if r.status in ("SKIPPED", "BLOCKED")]

    # 1. Main multi-sheet workbook: Automation_Test_Report.xlsx
    main_wb = openpyxl.Workbook()
    ws_summary = main_wb.active
    ws_summary.title = "SUMMARY"
    readiness = "PASS" if metrics["failed"] == 0 and metrics["pass_rate"] >= 95.0 else "FAIL"

    summary_rows = [
        ("Suite", meta.suite_name),
        ("Platform", meta.platform),
        ("Environment", meta.environment),
        ("Base URL / Target", meta.base_url or meta.device_name or "CI Runner"),
        ("Build Number", meta.build_number),
        ("Commit SHA", meta.commit_sha),
        ("Branch", meta.branch),
        ("Timestamp", meta.timestamp),
        ("Total Tests", metrics["total"]),
        ("Executed", metrics["executed"]),
        ("Passed", metrics["passed"]),
        ("Failed", metrics["failed"]),
        ("Skipped", metrics["skipped"]),
        ("Blocked", metrics["blocked"]),
        ("Pass Percentage", f"{metrics['pass_rate']}%"),
        ("Execution Time (s)", round(meta.total_duration_sec, 2)),
        ("Deployment Readiness", readiness),
    ]
    ws_summary.append(["Metric", "Value"])
    _style_header_row(ws_summary, 1)
    for k, v in summary_rows:
        ws_summary.append([k, v])
        for c in ws_summary[ws_summary.max_row]:
            c.border = THIN_BORDER
    for k, v in meta.extra_metrics.items():
        ws_summary.append([str(k), str(v)])
        for c in ws_summary[ws_summary.max_row]:
            c.border = THIN_BORDER
    _auto_fit(ws_summary)

    ws_all = main_wb.create_sheet("Executed Test Cases")
    _write_case_rows(ws_all, results)

    ws_pass = main_wb.create_sheet("Passed Tests")
    _write_case_rows(ws_pass, passed_rows)

    ws_fail = main_wb.create_sheet("Failed Tests")
    _write_case_rows(ws_fail, failed_rows)

    ws_skip = main_wb.create_sheet("Skipped Tests")
    _write_case_rows(ws_skip, skipped_rows)

    ws_metrics = main_wb.create_sheet("Execution Metrics")
    ws_metrics.append(["Module", "Total", "Passed", "Failed", "Skipped", "Blocked", "Pass Rate (%)"])
    _style_header_row(ws_metrics, 1)
    for mod, m in sorted(metrics["by_module"].items()):
        pr = round((m["passed"] / m["total"]) * 100.0, 2) if m["total"] else 0.0
        ws_metrics.append([mod, m["total"], m["passed"], m["failed"], m["skipped"], m["blocked"], pr])
        for c in ws_metrics[ws_metrics.max_row]:
            c.border = THIN_BORDER
    _auto_fit(ws_metrics)

    ws_defects = main_wb.create_sheet("Defect Summary")
    ws_defects.append(["Test ID", "Module", "Severity", "Priority", "Test Name", "Error / Failure Reason", "Artifact"])
    _style_header_row(ws_defects, 1)
    if failed_rows:
        for f in failed_rows:
            ws_defects.append([f.test_id, f.module, f.severity, f.priority, f.test_name, f.error_message or f.actual_result, f.screenshot_path or f.log_path])
    else:
        ws_defects.append(["NONE", "-", "Info", "-", "Zero failures recorded", "All executed tests passed", "-"])
    for c in ws_defects[ws_defects.max_row]:
        c.border = THIN_BORDER
    _auto_fit(ws_defects)

    ws_rate = main_wb.create_sheet("Pass Rate Summary")
    ws_rate.append(["Category", "Total", "Passed", "Failed", "Pass Rate (%)"])
    _style_header_row(ws_rate, 1)
    for cat, m in sorted(metrics["by_category"].items()):
        pr = round((m["passed"] / m["total"]) * 100.0, 2) if m["total"] else 0.0
        ws_rate.append([cat, m["total"], m["passed"], m["failed"], pr])
        for c in ws_rate[ws_rate.max_row]:
            c.border = THIN_BORDER
    _auto_fit(ws_rate)

    if extra_sheets:
        for title, table in extra_sheets.items():
            ws_ex = main_wb.create_sheet(title[:31])
            for idx, row in enumerate(table, start=1):
                ws_ex.append(row)
                if idx == 1:
                    _style_header_row(ws_ex, 1)
                else:
                    for c in ws_ex[ws_ex.max_row]:
                        c.border = THIN_BORDER
            _auto_fit(ws_ex)

    main_path = excel_dir / "Automation_Test_Report.xlsx"
    main_wb.save(main_path)

    # Individual companion workbooks requested in deliverables
    def _save_single(filename: str, sheet_title: str, subset: List[TestCaseResult]) -> Path:
        wb = openpyxl.Workbook()
        ws = wb.active
        ws.title = sheet_title[:31]
        _write_case_rows(ws, subset)
        out = excel_dir / filename
        wb.save(out)
        return out

    passed_path = _save_single("Passed_Test_Cases.xlsx", "Passed Tests", passed_rows)
    failed_path = _save_single("Failed_Test_Cases.xlsx", "Failed Tests", failed_rows)

    summary_wb = openpyxl.Workbook()
    sws = summary_wb.active
    sws.title = "Execution Summary"
    for row in ws_summary.iter_rows(values_only=True):
        sws.append(list(row))
    _style_header_row(sws, 1)
    _auto_fit(sws)
    exec_sum_path = excel_dir / "Execution_Summary.xlsx"
    summary_wb.save(exec_sum_path)

    return {
        "main": main_path,
        "passed": passed_path,
        "failed": failed_path,
        "summary": exec_sum_path,
    }


def generate_html_reports(
    results: List[TestCaseResult],
    meta: SuiteMetadata,
    html_dir: Path,
    extra_html_section: str = "",
) -> Dict[str, Path]:
    html_dir.mkdir(parents=True, exist_ok=True)
    metrics = compute_metrics(results)
    status_badge = "PASS" if metrics["failed"] == 0 and metrics["pass_rate"] >= 95.0 else "FAIL"
    badge_bg = "#10B981" if status_badge == "PASS" else "#EF4444"

    module_rows_html = "\n".join(
        f"<tr><td>{escape(mod)}</td><td>{m['total']}</td><td class='ok'>{m['passed']}</td><td class='bad'>{m['failed']}</td><td>{m['skipped']}</td><td>{round((m['passed']/m['total'])*100,1) if m['total'] else 0}%</td></tr>"
        for mod, m in sorted(metrics["by_module"].items())
    )

    table_rows_html = "\n".join(
        f"""<tr data-status="{escape(r.status)}" data-mod="{escape(r.module)}">
<td><code>{escape(r.test_id)}</code></td>
<td>{escape(r.module)}</td>
<td>{escape(r.test_category)}</td>
<td>{escape(r.test_name)}</td>
<td><span class="pill {escape(r.status.lower())}">{escape(r.status)}</span></td>
<td>{escape(r.priority)}</td>
<td>{round(r.execution_time_ms, 1)} ms</td>
<td>{escape(r.actual_result[:160])}</td>
<td>{escape(r.error_message[:140])}</td>
</tr>"""
        for r in results
    )

    extra_cards = "".join(
        f"<div class='meta-chip'><span>{escape(str(k))}</span><strong>{escape(str(v))}</strong></div>"
        for k, v in meta.extra_metrics.items()
    )

    html = f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>LocalBoost QA — {escape(meta.suite_name)} Execution Report</title>
  <style>
    :root {{ --primary: #F0632E; --gold: #D4AF37; --navy1: #12122B; --navy2: #1A1A3D; --cream: #FBF7F0; }}
    * {{ box-sizing: border-box; }}
    body {{ margin: 0; font-family: 'Segoe UI', system-ui, sans-serif; background: var(--cream); color: #111827; }}
    header {{ background: linear-gradient(135deg, var(--navy1), var(--navy2)); color: #fff; padding: 28px 32px; border-bottom: 4px solid var(--primary); }}
    .hdr-top {{ display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; }}
    .badge {{ background: {badge_bg}; color: #fff; font-weight: 800; padding: 8px 18px; border-radius: 999px; font-size: 14px; }}
    .meta-row {{ display: flex; flex-wrap: wrap; gap: 12px; margin-top: 16px; }}
    .meta-chip {{ background: rgba(255,255,255,0.1); padding: 8px 14px; border-radius: 12px; font-size: 12px; }}
    .meta-chip span {{ display: block; color: rgba(255,255,255,0.7); font-size: 10px; text-transform: uppercase; }}
    main {{ max-width: 1320px; margin: 24px auto; padding: 0 20px 48px; }}
    .kpi-grid {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 14px; margin-bottom: 24px; }}
    .kpi {{ background: #fff; border: 1px solid #E5E7EB; border-radius: 16px; padding: 18px; box-shadow: 0 2px 6px rgba(0,0,0,0.03); }}
    .kpi small {{ color: #6B7280; font-weight: 700; text-transform: uppercase; font-size: 11px; }}
    .kpi h2 {{ margin: 6px 0 0; font-size: 28px; }}
    .ok {{ color: #166534; }} .bad {{ color: #991B1B; }}
    .card {{ background: #fff; border: 1px solid #E5E7EB; border-radius: 18px; padding: 20px; margin-bottom: 22px; overflow-x: auto; }}
    table {{ width: 100%; border-collapse: collapse; font-size: 13px; }}
    th {{ background: var(--navy1); color: #fff; text-align: left; padding: 10px 12px; position: sticky; top: 0; }}
    td {{ padding: 9px 12px; border-bottom: 1px solid #F3F4F6; vertical-align: top; }}
    .pill {{ padding: 3px 9px; border-radius: 999px; font-size: 11px; font-weight: 800; }}
    .pill.pass {{ background: #DCFCE7; color: #166534; }}
    .pill.fail {{ background: #FEE2E2; color: #991B1B; }}
    .pill.skipped, .pill.blocked {{ background: #FEF3C7; color: #92400E; }}
    .controls {{ display: flex; gap: 10px; margin-bottom: 14px; flex-wrap: wrap; }}
    input, select {{ padding: 8px 12px; border: 1px solid #D1D5DB; border-radius: 10px; font-size: 13px; }}
  </style>
</head>
<body>
  <header>
    <div class="hdr-top">
      <div>
        <div style="color: var(--primary); font-weight: 800; font-size: 12px; letter-spacing: 1px;">⚡ LOCALBOOST ENTERPRISE QA</div>
        <h1 style="margin: 4px 0 0; font-size: 26px;">{escape(meta.suite_name)} — Execution Report</h1>
      </div>
      <div class="badge">OVERALL: {status_badge} ({metrics['pass_rate']}%)</div>
    </div>
    <div class="meta-row">
      <div class="meta-chip"><span>Platform</span><strong>{escape(meta.platform)}</strong></div>
      <div class="meta-chip"><span>Environment</span><strong>{escape(meta.environment)}</strong></div>
      <div class="meta-chip"><span>Target</span><strong>{escape(meta.base_url or meta.device_name or 'CI Runner')}</strong></div>
      <div class="meta-chip"><span>Build / Commit</span><strong>#{escape(meta.build_number)} ({escape(meta.commit_sha)})</strong></div>
      <div class="meta-chip"><span>Duration</span><strong>{round(meta.total_duration_sec, 2)} s</strong></div>
      <div class="meta-chip"><span>Timestamp</span><strong>{escape(meta.timestamp)}</strong></div>
      {extra_cards}
    </div>
  </header>
  <main>
    <section class="kpi-grid">
      <div class="kpi"><small>Total Test Cases</small><h2>{metrics['total']}</h2></div>
      <div class="kpi"><small>Executed</small><h2>{metrics['executed']}</h2></div>
      <div class="kpi"><small>Passed</small><h2 class="ok">{metrics['passed']}</h2></div>
      <div class="kpi"><small>Failed</small><h2 class="bad">{metrics['failed']}</h2></div>
      <div class="kpi"><small>Skipped / Blocked</small><h2>{metrics['skipped'] + metrics['blocked']}</h2></div>
      <div class="kpi"><small>Pass Percentage</small><h2>{metrics['pass_rate']}%</h2></div>
    </section>

    {extra_html_section}

    <section class="card">
      <h3 style="margin-top:0;">Module Pass Rate Breakdown</h3>
      <table>
        <thead><tr><th>Module</th><th>Total</th><th>Passed</th><th>Failed</th><th>Skipped</th><th>Pass Rate</th></tr></thead>
        <tbody>{module_rows_html}</tbody>
      </table>
    </section>

    <section class="card">
      <h3 style="margin-top:0;">Detailed Test Case Results ({metrics['total']})</h3>
      <div class="controls">
        <input id="searchInput" type="search" placeholder="Filter by ID, name, or module..." oninput="filterRows()" />
        <select id="statusSelect" onchange="filterRows()">
          <option value="">All Statuses</option>
          <option value="PASS">PASS</option>
          <option value="FAIL">FAIL</option>
          <option value="SKIPPED">SKIPPED</option>
        </select>
      </div>
      <table>
        <thead><tr><th>Test ID</th><th>Module</th><th>Category</th><th>Test Name</th><th>Status</th><th>Priority</th><th>Duration</th><th>Actual Result</th><th>Error</th></tr></thead>
        <tbody id="caseBody">{table_rows_html}</tbody>
      </table>
    </section>
  </main>
  <script>
    function filterRows() {{
      const q = document.getElementById('searchInput').value.toLowerCase();
      const st = document.getElementById('statusSelect').value;
      document.querySelectorAll('#caseBody tr').forEach(tr => {{
        const matchQ = !q || tr.innerText.toLowerCase().includes(q);
        const matchS = !st || tr.getAttribute('data-status') === st;
        tr.style.display = (matchQ && matchS) ? '' : 'none';
      }});
    }}
  </script>
</body>
</html>"""

    exec_path = html_dir / "execution-report.html"
    dash_path = html_dir / "dashboard.html"
    trends_path = html_dir / "trends.html"
    exec_path.write_text(html, encoding="utf-8")
    dash_path.write_text(html, encoding="utf-8")
    trends_path.write_text(
        f"<!DOCTYPE html><html><head><meta charset='utf-8'><title>Trends - {escape(meta.suite_name)}</title></head>"
        f"<body style='font-family:sans-serif;padding:24px;'><h1>{escape(meta.suite_name)} Historical Snapshot</h1>"
        f"<p>Build #{escape(meta.build_number)} ({escape(meta.commit_sha)}) — Pass Rate: <strong>{metrics['pass_rate']}%</strong> "
        f"({metrics['passed']}/{metrics['total']}) at {escape(meta.timestamp)}</p></body></html>",
        encoding="utf-8",
    )
    return {"execution": exec_path, "dashboard": dash_path, "trends": trends_path}


def write_json_and_summary(
    results: List[TestCaseResult],
    meta: SuiteMetadata,
    json_dir: Path,
    summary_dir: Path,
    extra_markdown: str = "",
) -> Dict[str, Any]:
    json_dir.mkdir(parents=True, exist_ok=True)
    summary_dir.mkdir(parents=True, exist_ok=True)
    metrics = compute_metrics(results)
    payload = {
        "metadata": asdict(meta),
        "metrics": metrics,
        "results": [asdict(r) for r in results],
    }
    json_path = json_dir / "execution-results.json"
    json_path.write_text(json.dumps(payload, indent=2), encoding="utf-8")

    passed_sample = [r for r in results if r.status == "PASS"][:15]
    failed_list = [r for r in results if r.status == "FAIL"]
    skipped_list = [r for r in results if r.status in ("SKIPPED", "BLOCKED")][:15]
    readiness = "PASS" if metrics["failed"] == 0 and metrics["pass_rate"] >= 95.0 else "FAIL"

    lines = [
        f"# {meta.suite_name} Execution Summary",
        "",
        f"- **Build Number**: {meta.build_number}",
        f"- **Execution Date**: {meta.timestamp}",
        f"- **Git Commit**: `{meta.commit_sha}` | **Branch**: `{meta.branch}`",
        f"- **Platform**: {meta.platform} | **Target**: `{meta.base_url or meta.device_name or 'CI Runner'}`",
        f"- **Deployment Readiness**: **{readiness}**",
        "",
        "## Execution Metrics",
        "",
        "| Metric | Value |",
        "|---|---|",
        f"| Total Test Cases | {metrics['total']} |",
        f"| Executed | {metrics['executed']} |",
        f"| Passed | {metrics['passed']} |",
        f"| Failed | {metrics['failed']} |",
        f"| Skipped | {metrics['skipped']} |",
        f"| Blocked | {metrics['blocked']} |",
        f"| Pass Percentage | {metrics['pass_rate']}% |",
        f"| Fail Percentage | {metrics['fail_rate']}% |",
        f"| Execution Duration | {round(meta.total_duration_sec, 2)}s |",
    ]
    for k, v in meta.extra_metrics.items():
        lines.append(f"| {k} | {v} |")

    lines.extend(["", "## Module Breakdown", "", "| Module | Total | Passed | Failed | Skipped | Pass % |", "|---|---|---|---|---|---|"])
    for mod, m in sorted(metrics["by_module"].items()):
        pr = round((m["passed"] / m["total"]) * 100.0, 2) if m["total"] else 0.0
        lines.append(f"| {mod} | {m['total']} | {m['passed']} | {m['failed']} | {m['skipped']} | {pr}% |")

    if extra_markdown:
        lines.extend(["", extra_markdown])

    lines.extend(["", "## Sample Passed Tests", ""])
    for r in passed_sample:
        lines.append(f"- ✓ `{r.test_id}` - {r.test_name}")

    lines.extend(["", "## Failed Tests", ""])
    if failed_list:
        for r in failed_list[:50]:
            lines.append(f"- ✗ `{r.test_id}` - {r.test_name} — Reason: {r.error_message or r.actual_result}")
    else:
        lines.append("- None (0 failures)")

    if skipped_list:
        lines.extend(["", "## Skipped / Blocked Tests", ""])
        for r in skipped_list:
            lines.append(f"- - `{r.test_id}` - {r.test_name} — Reason: {r.remarks or r.actual_result}")

    md_text = "\n".join(lines) + "\n"
    summary_path = summary_dir / "summary.md"
    summary_path.write_text(md_text, encoding="utf-8")

    step_summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if step_summary:
        with open(step_summary, "a", encoding="utf-8") as fp:
            fp.write(md_text + "\n")

    return {"json_path": json_path, "summary_path": summary_path, "metrics": metrics}


def write_all_reports(
    results: List[TestCaseResult],
    meta: SuiteMetadata,
    root_dir: Path,
    extra_sheets: Optional[Dict[str, List[List[Any]]]] = None,
    extra_html_section: str = "",
    extra_markdown: str = "",
) -> Dict[str, Any]:
    excel_files = generate_excel_reports(results, meta, root_dir / "Excel", extra_sheets=extra_sheets)
    html_files = generate_html_reports(results, meta, root_dir / "HTML", extra_html_section=extra_html_section)
    meta_out = write_json_and_summary(results, meta, root_dir / "JSON", root_dir / "Summary", extra_markdown=extra_markdown)
    (root_dir / "Screenshots").mkdir(parents=True, exist_ok=True)
    (root_dir / "Logs").mkdir(parents=True, exist_ok=True)
    return {"excel": excel_files, "html": html_files, **meta_out}
