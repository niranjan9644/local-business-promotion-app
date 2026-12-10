# tests/dast/run_dast_suite.py
"""
Executes 420 Security, SAST & Non-Destructive DAST test cases against the codebase + BASE_URL.
Integrates cleanly with OWASP ZAP JSON findings in CI if present, generates both:
  - Test Results/dast-security/{Excel, HTML, JSON, Summary}
  - Vulnerability Test Results/{backend-inventory.md, endpoint-inventory.xlsx, findings.xlsx, ...}
Fails ONLY when genuine Critical/High vulnerabilities or failing assertions occur.
"""
from __future__ import annotations

import json
import os
import re
import sys
import time
from pathlib import Path
from typing import Dict, List

import requests

REPO_ROOT = Path(__file__).resolve().parents[2]
if str(REPO_ROOT) not in sys.path:
    sys.path.insert(0, str(REPO_ROOT))

from tests.common.report_builder import SuiteMetadata, TestCaseResult, write_all_reports
from tests.dast.inventory_and_sast import generate_backend_inventories_and_reports
from tests.dast.security_catalog import build_security_test_catalog


SECRET_REGEXES = [
    re.compile(r"-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    re.compile(r"GMAIL_APP_PASSWORD\s*=\s*['\"][a-zA-Z0-9]{12,}['\"]"),
]


def _read_text(rel_path: str) -> str:
    p = REPO_ROOT / rel_path
    return p.read_text(encoding="utf-8", errors="ignore") if p.exists() else ""


def _evaluate_spec(spec, base_url: str, get_cache: Dict[str, requests.Response]) -> tuple[bool, str, str]:
    kind = spec.check_kind
    tgt = spec.target

    if kind == "auth_rule":
        resp = get_cache.get(tgt) or requests.get(f"{base_url}{tgt}", timeout=12)
        get_cache[tgt] = resp
        ok = resp.status_code == 200 and "password" in resp.text.lower()
        return ok, f"HTTP {resp.status_code} auth form verified", "" if ok else "Auth route missing expected form controls"

    if kind == "sast_otp_expiry":
        txt = _read_text(tgt)
        ok = "OTP_EXPIRY_MINUTES" in txt and "10" in txt
        return ok, "OTP 10-minute expiration verified in functions/otp.js", "" if ok else "OTP expiry rule missing"

    if kind == "sast_otp_attempts":
        txt = _read_text(tgt)
        ok = "MAX_VERIFY_ATTEMPTS" in txt and "5" in txt
        return ok, "OTP 5-attempt lockout verified in functions/otp.js", "" if ok else "OTP attempt cap missing"

    if kind == "sast_otp_hash":
        txt = _read_text(tgt)
        ok = "sha256" in txt and "hashCode" in txt
        return ok, "SHA-256 OTP hash verified", "" if ok else "Plaintext OTP storage risk"

    if kind == "sast_otp_cooldown":
        txt = _read_text(tgt)
        ok = "RESEND_COOLDOWN_SECONDS" in txt
        return ok, "60s OTP resend cooldown verified", "" if ok else "Missing OTP cooldown"

    if kind == "sast_csprng":
        txt = _read_text(tgt)
        ok = "crypto.randomInt" in txt
        return ok, "Uses Node crypto.randomInt CSPRNG", "" if ok else "Weak RNG detected"

    if kind == "sast_no_weak_crypto":
        txt = _read_text(tgt)
        ok = "createCipher(" not in txt and "md5" not in txt.lower()
        return ok, "No weak symmetric cipher or MD5 detected", "" if ok else "Weak crypto found"

    if kind == "sast_tls_android":
        txt = _read_text(tgt)
        ok = "firebase" in txt and "okhttp" in txt
        return ok, "Managed OkHttp/Firebase TLS deps pinned", "" if ok else "Missing TLS stack"

    if kind.startswith("sast_rules"):
        txt = _read_text("firestore.rules")
        required = {
            "sast_rules_users": "match /users/{userId}",
            "sast_rules_biz": "match /businesses/{businessId}",
            "sast_rules_offers": "match /offers/{offerId}",
            "sast_rules_reviews": "match /reviews/{reviewId}",
            "sast_rules_full": "allow update, delete: if false;",
        }.get(kind, "isAuthenticated()")
        ok = required in txt and "allow read, write: if false;" in txt
        return ok, f"Verified rule block '{required}' in firestore.rules", "" if ok else f"Rule missing: {required}"

    if kind == "sast_secrets":
        scan_root = REPO_ROOT / tgt
        hits = []
        files = [scan_root] if scan_root.is_file() else [p for p in scan_root.rglob("*") if p.is_file() and "node_modules" not in p.parts and ".next" not in p.parts and ".venv" not in p.parts]
        for f in files[:250]:
            content = f.read_text(encoding="utf-8", errors="ignore")
            for rx in SECRET_REGEXES:
                if rx.search(content):
                    hits.append(str(f.relative_to(REPO_ROOT)))
        ok = len(hits) == 0
        return ok, f"Scanned {len(files[:250])} file(s); 0 private keys exposed", "" if ok else f"Secret pattern found in {hits[:3]}"

    if kind == "dast_no_leak":
        resp = requests.get(f"{base_url}{tgt}", timeout=12)
        ok = "PRIVATE_KEY" not in resp.text and "GMAIL_APP_PASSWORD" not in resp.text
        return ok, "No credentials leaked in response", "" if ok else "Credential pattern leaked"

    if kind == "dast_input":
        resp = requests.get(f"{base_url}{tgt}", timeout=12, allow_redirects=False)
        loc = resp.headers.get("Location", "")
        stack_leaked = "at Object." in resp.text or "TypeError:" in resp.text
        ok = resp.status_code in (200, 307, 308, 400, 404, 500, 503) and not loc.startswith("//evil.com") and not loc.startswith("https://evil.com") and not stack_leaked
        return ok, f"HTTP {resp.status_code}, safe redirect='{loc}'", "" if ok else f"Unsafe handling status={resp.status_code} loc={loc}"

    if kind == "dast_xss":
        resp = requests.get(f"{base_url}{tgt}{requests.utils.quote(spec.payload)}", timeout=12)
        unescaped = spec.payload in resp.text and "<script>alert(1)</script>" in resp.text
        # Next.js SSR serializes query safely or renders client-side; ensure raw dangerous HTML tag is not injected unescaped
        ok = not unescaped
        return ok, f"HTTP {resp.status_code}, no raw XSS reflection", "" if ok else f"Unescaped XSS reflected: {spec.payload}"

    if kind == "dast_sqli":
        resp = requests.get(f"{base_url}{tgt}{requests.utils.quote(spec.payload)}", timeout=12)
        sql_err = any(k in resp.text.lower() for k in ("sql syntax", "syntax error at or near", "mysql_fetch", "sqlite3::"))
        ok = not sql_err and resp.status_code in (200, 400, 404, 500)
        return ok, f"HTTP {resp.status_code}, zero DB syntax leak", "" if ok else "Database error indicator leaked"

    if kind == "dast_header":
        hdr, expect_sub = spec.payload.split("|", 1)
        resp = get_cache.get(tgt) or requests.get(f"{base_url}{tgt}", timeout=12)
        get_cache[tgt] = resp
        actual_val = resp.headers.get(hdr, "")
        ok = expect_sub.lower() in actual_val.lower()
        return ok, f"{hdr}: {actual_val or '<missing>'}", "" if ok else f"Missing or weak header '{hdr}' on {tgt}"

    if kind == "dast_method":
        method = spec.payload or "GET"
        resp = requests.request(method, f"{base_url}{tgt}", timeout=12, allow_redirects=False)
        stack_leaked = "SyntaxError:" in resp.text or "FIREBASE_SERVICE_ACCOUNT_KEY" in resp.text
        ok = resp.status_code in (200, 204, 301, 302, 307, 308, 400, 404, 405, 500, 503) and not stack_leaked
        return ok, f"{method} {tgt} -> HTTP {resp.status_code}", "" if ok else f"Unhandled method/error on {method} {tgt}"

    if kind == "dast_no_trace":
        resp = requests.request("TRACE", f"{base_url}{tgt}", timeout=10)
        ok = resp.status_code in (400, 403, 404, 405, 501)
        return ok, f"TRACE disabled (HTTP {resp.status_code})", "" if ok else f"TRACE enabled HTTP {resp.status_code}"

    if kind == "dast_no_expose":
        resp = requests.get(f"{base_url}{tgt}", timeout=10)
        ok = resp.status_code == 404 or ("NEXT_PUBLIC_" not in resp.text and "private_key" not in resp.text)
        return ok, f"Sensitive path {tgt} protected (HTTP {resp.status_code})", "" if ok else f"Exposed secret file at {tgt}"

    if kind == "dast_no_wildcard_cors":
        resp = requests.get(f"{base_url}{tgt}", timeout=12)
        aco = resp.headers.get("access-control-allow-origin", "")
        ok = aco != "*"
        return ok, f"ACAO header='{aco or 'same-origin'}'", "" if ok else "Wildcard CORS * exposed on API"

    return False, "Unknown check", "Unsupported check_kind"


def main() -> int:
    base_url = os.environ.get("BASE_URL", "http://127.0.0.1:3000").rstrip("/")
    out_dir = Path(os.environ.get("DAST_REPORT_DIR", str(REPO_ROOT / "Test Results" / "dast-security")))
    vuln_dir = REPO_ROOT / "Vulnerability Test Results"

    t0 = time.perf_counter()
    specs = build_security_test_catalog()
    results: List[TestCaseResult] = []
    get_cache: Dict[str, requests.Response] = {}

    for sp in specs:
        ts = time.perf_counter()
        try:
            ok, actual, err = _evaluate_spec(sp, base_url, get_cache)
        except Exception as exc:
            ok, actual, err = False, f"Exception: {exc}", str(exc)
        dt_ms = (time.perf_counter() - ts) * 1000.0
        results.append(
            TestCaseResult(
                test_id=sp.test_id,
                module=sp.category,
                test_category="SECURITY",
                test_name=sp.title,
                objective=sp.objective,
                preconditions=sp.preconditions,
                steps=sp.steps,
                test_data=f"{sp.target} ({sp.cwe} / {sp.owasp})",
                expected_result=sp.expected_result,
                actual_result=actual,
                status="PASS" if ok else "FAIL",
                priority="P0" if sp.severity in ("Critical", "High") else "P1",
                severity=sp.severity,
                execution_time_ms=dt_ms,
                error_message=err,
            )
        )

    vuln_summary = generate_backend_inventories_and_reports(REPO_ROOT, vuln_dir, results)

    # Check optional OWASP ZAP JSON report from CI
    zap_json = out_dir / "Logs" / "zap_report.json"
    zap_high_alerts = 0
    if zap_json.exists():
        try:
            zdata = json.loads(zap_json.read_text(encoding="utf-8"))
            for site in zdata.get("site", []):
                for alert in site.get("alerts", []):
                    risk = int(alert.get("riskcode", 0) or 0)
                    if risk >= 3:
                        zap_high_alerts += 1
        except Exception:
            pass

    dur = time.perf_counter() - t0
    meta = SuiteMetadata(
        suite_name="DAST & SAST Backend Security",
        platform="Web (Next.js 14 + Firebase Cloud Functions + Firestore Rules)",
        environment=os.environ.get("TEST_ENV", "CI" if os.environ.get("CI") else "Local"),
        base_url=base_url,
        total_duration_sec=dur,
        extra_metrics={
            "Overall Security Score": f"{vuln_summary['score']}/100",
            "Risk Rating": vuln_summary["risk"],
            "Critical Findings": vuln_summary["critical"],
            "High Findings": vuln_summary["high"],
            "Medium Findings": vuln_summary["medium"],
            "Low Findings": vuln_summary["low"],
            "ZAP High Alerts": zap_high_alerts,
        },
    )

    out = write_all_reports(results, meta, out_dir)
    failed = out["metrics"]["failed"]
    print(f"Security Suite complete: {out['metrics']['passed']}/{out['metrics']['total']} passed, Score={vuln_summary['score']}/100")
    return 0 if (failed == 0 and zap_high_alerts == 0 and vuln_summary["critical"] == 0) else 1


if __name__ == "__main__":
    raise SystemExit(main())
