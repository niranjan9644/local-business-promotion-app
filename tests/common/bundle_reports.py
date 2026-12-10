# tests/common/bundle_reports.py
"""
Combines Selenium, Appium, Load Testing, and DAST Security reports
into one unified `reports/` portal with:
  - reports/FINAL_TEST_SUMMARY.xlsx
  - reports/FINAL_TEST_SUMMARY.html
  - reports/selenium/, appium/, load-testing/, dast-security/
  - reports/latest/ & reports/history/build-<N>/
  - Appends combined Quality Gate summary to $GITHUB_STEP_SUMMARY
"""
from __future__ import annotations

import json
import os
import shutil
from datetime import datetime, timezone
from html import escape
from pathlib import Path
from typing import Any, Dict, List

import openpyxl
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter

HEADER_FILL = PatternFill("solid", fgColor="12122B")
HEADER_FONT = Font(color="FFFFFF", bold=True, size=11)
PASS_FILL = PatternFill("solid", fgColor="DCFCE7")
PASS_FONT = Font(color="166534", bold=True)
FAIL_FILL = PatternFill("solid", fgColor="FEE2E2")
FAIL_FONT = Font(color="991B1B", bold=True)
THIN_BORDER = Border(
    left=Side(style="thin", color="E5E7EB"),
    right=Side(style="thin", color="E5E7EB"),
    top=Side(style="thin", color="E5E7EB"),
    bottom=Side(style="thin", color="E5E7EB"),
)

PILLARS = [
    ("selenium", "Selenium Web E2E", "selenium-report"),
    ("appium", "Appium Android E2E", "appium-report"),
    ("load-testing", "Load & Performance", "load-report"),
    ("dast-security", "DAST & SAST Security", "dast-report"),
]


def load_json_result(pillar_dir: Path) -> Dict[str, Any]:
    candidates = [
        pillar_dir / "JSON" / "execution-results.json",
        pillar_dir / "execution-results.json",
    ]
    for path in candidates:
        if path.exists():
            return json.loads(path.read_text(encoding="utf-8"))
    # Fallback recursive search inside downloaded artifact folder
    for path in pillar_dir.rglob("execution-results.json"):
        return json.loads(path.read_text(encoding="utf-8"))
    return {}


def bundle(input_root: Path, output_root: Path) -> int:
    output_root.mkdir(parents=True, exist_ok=True)
    build_num = os.environ.get("GITHUB_RUN_NUMBER", "local-1")
    commit_sha = os.environ.get("GITHUB_SHA", "local-dev")[:8]
    timestamp = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")

    pillar_summaries: List[Dict[str, Any]] = []
    all_passed = True

    for slug, label, artifact_folder in PILLARS:
        src = input_root / slug
        if not src.exists():
            src = input_root / artifact_folder
        dst = output_root / slug
        if dst.exists():
            shutil.rmtree(dst)
        if src.exists():
            shutil.copytree(src, dst)
        else:
            dst.mkdir(parents=True, exist_ok=True)

        payload = load_json_result(dst)
        metrics = payload.get("metrics", {})
        meta = payload.get("metadata", {})
        total = int(metrics.get("total", 0))
        passed = int(metrics.get("passed", 0))
        failed = int(metrics.get("failed", 0))
        skipped = int(metrics.get("skipped", 0))
        blocked = int(metrics.get("blocked", 0))
        pass_rate = float(metrics.get("pass_rate", 0.0))
        duration = float(meta.get("total_duration_sec", 0.0))
        status = "PASS" if total > 0 and failed == 0 and pass_rate >= 95.0 else "FAIL"
        if status != "PASS":
            all_passed = False

        pillar_summaries.append({
            "slug": slug,
            "label": label,
            "total": total,
            "passed": passed,
            "failed": failed,
            "skipped": skipped,
            "blocked": blocked,
            "pass_rate": pass_rate,
            "duration": duration,
            "status": status,
            "extra_metrics": meta.get("extra_metrics", {}),
        })

    # Write combined Excel workbook: reports/FINAL_TEST_SUMMARY.xlsx
    wb = openpyxl.Workbook()
    ws = wb.active
    ws.title = "FINAL_SUMMARY"
    headers = ["Testing System", "Total Cases", "Passed", "Failed", "Skipped", "Blocked", "Pass Rate (%)", "Duration (s)", "Gate Status"]
    ws.append(headers)
    for c in ws[1]:
        c.fill = HEADER_FILL
        c.font = HEADER_FONT
        c.alignment = Alignment(horizontal="center", vertical="center")
        c.border = THIN_BORDER

    grand_total = sum(p["total"] for p in pillar_summaries)
    grand_passed = sum(p["passed"] for p in pillar_summaries)
    grand_failed = sum(p["failed"] for p in pillar_summaries)
    grand_skipped = sum(p["skipped"] for p in pillar_summaries)
    grand_blocked = sum(p["blocked"] for p in pillar_summaries)
    grand_rate = round((grand_passed / grand_total) * 100.0, 2) if grand_total else 0.0
    grand_dur = round(sum(p["duration"] for p in pillar_summaries), 2)
    overall_status = "PASS" if all_passed else "FAIL"

    for p in pillar_summaries:
        ws.append([p["label"], p["total"], p["passed"], p["failed"], p["skipped"], p["blocked"], p["pass_rate"], round(p["duration"], 2), p["status"]])
        row_cells = ws[ws.max_row]
        for cell in row_cells:
            cell.border = THIN_BORDER
        gate = row_cells[-1]
        gate.fill = PASS_FILL if p["status"] == "PASS" else FAIL_FILL
        gate.font = PASS_FONT if p["status"] == "PASS" else FAIL_FONT

    ws.append(["TOTAL ALL PILLARS", grand_total, grand_passed, grand_failed, grand_skipped, grand_blocked, grand_rate, grand_dur, overall_status])
    for c in ws[ws.max_row]:
        c.border = THIN_BORDER
        c.font = Font(bold=True)

    # Sheet 2: API Performance & Extra Metrics
    ws_perf = wb.create_sheet("API_AND_METRICS")
    ws_perf.append(["Pillar", "Metric", "Value"])
    for c in ws_perf[1]:
        c.fill = HEADER_FILL
        c.font = HEADER_FONT
    for p in pillar_summaries:
        for k, v in p["extra_metrics"].items():
            ws_perf.append([p["label"], str(k), str(v)])
            for c in ws_perf[ws_perf.max_row]:
                c.border = THIN_BORDER

    for sheet in (ws, ws_perf):
        for col in sheet.columns:
            letter = get_column_letter(col[0].column)
            w = max((len(str(c.value or "")) for c in col), default=12) + 4
            sheet.column_dimensions[letter].width = min(48, w)

    wb.save(output_root / "FINAL_TEST_SUMMARY.xlsx")

    # Write combined HTML Portal: reports/FINAL_TEST_SUMMARY.html and latest/
    cards_html = "\n".join(
        f"""<div class="card">
  <div class="card-hdr">
    <h3>{escape(p['label'])}</h3>
    <span class="pill {'pass' if p['status']=='PASS' else 'fail'}">{escape(p['status'])}</span>
  </div>
  <div class="stats">
    <div><small>Total</small><strong>{p['total']}</strong></div>
    <div><small>Passed</small><strong class="ok">{p['passed']}</strong></div>
    <div><small>Failed</small><strong class="bad">{p['failed']}</strong></div>
    <div><small>Pass Rate</small><strong>{p['pass_rate']}%</strong></div>
  </div>
  <p class="links"><a href="./{escape(p['slug'])}/HTML/execution-report.html">HTML Report</a> · <a href="./{escape(p['slug'])}/Excel/Automation_Test_Report.xlsx">Excel Report</a> · <a href="./{escape(p['slug'])}/Summary/summary.md">Markdown Summary</a></p>
</div>"""
        for p in pillar_summaries
    )

    api_metrics_rows = "\n".join(
        f"<tr><td>{escape(p['label'])}</td><td>{escape(str(k))}</td><td><strong>{escape(str(v))}</strong></td></tr>"
        for p in pillar_summaries
        for k, v in p["extra_metrics"].items()
    )

    html = f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>LocalBoost — Final CI/CD Quality Summary</title>
  <style>
    body {{ margin:0; font-family: 'Segoe UI', system-ui, sans-serif; background: #FBF7F0; color: #111827; }}
    header {{ background: linear-gradient(135deg, #12122B, #1A1A3D); color: #fff; padding: 30px 32px; border-bottom: 4px solid #F0632E; }}
    main {{ max-width: 1200px; margin: 28px auto; padding: 0 20px 56px; }}
    .grid {{ display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 18px; }}
    .card {{ background: #fff; border: 1px solid #E5E7EB; border-radius: 18px; padding: 20px; box-shadow: 0 2px 10px rgba(0,0,0,0.04); }}
    .card-hdr {{ display:flex; justify-content:space-between; align-items:center; margin-bottom:14px; }}
    .card-hdr h3 {{ margin:0; font-size:17px; }}
    .stats {{ display:grid; grid-template-columns: repeat(4, 1fr); gap:8px; background:#F9FAFB; padding:12px; border-radius:12px; text-align:center; }}
    .stats small {{ display:block; color:#6B7280; font-size:10px; text-transform:uppercase; }}
    .pill {{ padding:4px 12px; border-radius:999px; font-size:12px; font-weight:800; }}
    .pass {{ background:#DCFCE7; color:#166534; }} .fail {{ background:#FEE2E2; color:#991B1B; }}
    .ok {{ color:#166534; }} .bad {{ color:#991B1B; }}
    .links {{ margin:14px 0 0; font-size:13px; }} .links a {{ color:#F0632E; font-weight:700; text-decoration:none; }}
    table {{ width:100%; border-collapse:collapse; margin-top:12px; font-size:13px; }}
    th {{ background:#12122B; color:#fff; text-align:left; padding:10px 12px; }}
    td {{ padding:9px 12px; border-bottom:1px solid #F3F4F6; }}
  </style>
</head>
<body>
  <header>
    <div style="color:#F0632E;font-weight:800;font-size:12px;">⚡ LOCALBOOST CI/CD QUALITY GATE</div>
    <h1 style="margin:6px 0 4px;">Final CI/CD Test & Quality Summary — {overall_status}</h1>
    <p style="margin:0;color:rgba(255,255,255,0.75);font-size:13px;">Build #{escape(build_num)} · Commit {escape(commit_sha)} · {escape(timestamp)} · Grand Total: {grand_passed}/{grand_total} ({grand_rate}%)</p>
  </header>
  <main>
    <div class="grid">{cards_html}</div>
    <div class="card" style="margin-top:24px;">
      <h2 style="margin-top:0;font-size:18px;">API Response Time & System Telemetry</h2>
      <table>
        <thead><tr><th>Suite</th><th>Metric</th><th>Measured Value</th></tr></thead>
        <tbody>{api_metrics_rows or '<tr><td colspan="3">See individual pillar reports above.</td></tr>'}</tbody>
      </table>
      <p class="links"><a href="./FINAL_TEST_SUMMARY.xlsx">Download Combined FINAL_TEST_SUMMARY.xlsx</a></p>
    </div>
  </main>
</body>
</html>"""

    (output_root / "FINAL_TEST_SUMMARY.html").write_text(html, encoding="utf-8")
    (output_root / "index.html").write_text(html, encoding="utf-8")

    # Maintain reports/latest/ and reports/history/build-<N>/
    latest_dir = output_root / "latest"
    latest_dir.mkdir(parents=True, exist_ok=True)
    shutil.copy2(output_root / "FINAL_TEST_SUMMARY.html", latest_dir / "execution-report.html")
    shutil.copy2(output_root / "FINAL_TEST_SUMMARY.html", latest_dir / "dashboard.html")
    shutil.copy2(output_root / "FINAL_TEST_SUMMARY.xlsx", latest_dir / "FINAL_TEST_SUMMARY.xlsx")

    hist_dir = output_root / "history" / f"build-{build_num}"
    hist_dir.mkdir(parents=True, exist_ok=True)
    shutil.copy2(output_root / "FINAL_TEST_SUMMARY.html", hist_dir / "execution-report.html")
    shutil.copy2(output_root / "FINAL_TEST_SUMMARY.xlsx", hist_dir / "FINAL_TEST_SUMMARY.xlsx")

    md_lines = [
        "# Final CI/CD Quality Summary",
        "",
        f"- **Build**: #{build_num} (`{commit_sha}`)",
        f"- **Overall Testing Status**: **{overall_status}** ({grand_passed}/{grand_total} passed — {grand_rate}%)",
        f"- **Deployment Status**: **{'READY' if all_passed else 'BLOCKED'}**",
        "",
        "| Suite | Total | Passed | Failed | Skipped | Pass Rate | Duration | Status |",
        "|---|---|---|---|---|---|---|---|",
    ]
    for p in pillar_summaries:
        md_lines.append(
            f"| {p['label']} | {p['total']} | {p['passed']} | {p['failed']} | {p['skipped']} | {p['pass_rate']}% | {round(p['duration'],2)}s | **{p['status']}** |"
        )

    load_p = next((p for p in pillar_summaries if p["slug"] == "load-testing"), None)
    if load_p and load_p["extra_metrics"]:
        md_lines.extend(["", "## API Response Time Summary (Load Test)", "", "| Metric | Value |", "|---|---|"])
        for k, v in load_p["extra_metrics"].items():
            md_lines.append(f"| {k} | {v} |")

    md_summary = "\n".join(md_lines) + "\n"
    (latest_dir / "summary.md").write_text(md_summary, encoding="utf-8")

    step_summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if step_summary:
        with open(step_summary, "a", encoding="utf-8") as fp:
            fp.write(md_summary + "\n")

    return 0 if all_passed else 1


if __name__ == "__main__":
    import argparse

    parser = argparse.ArgumentParser()
    parser.add_argument("--input", default="reports_in")
    parser.add_argument("--output", default="reports")
    args = parser.parse_args()
    raise SystemExit(bundle(Path(args.input), Path(args.output)))
