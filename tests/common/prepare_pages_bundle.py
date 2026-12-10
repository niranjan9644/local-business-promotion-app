# tests/common/prepare_pages_bundle.py
"""
Prepares a static-exportable GitHub Pages bundle in a temporary staging directory
WITHOUT modifying the in-repo `localboost-next` application or deploying the Android APK.
"""
from __future__ import annotations

import os
import re
import shutil
import subprocess
import sys
from pathlib import Path


DYNAMIC_ROUTES_WITH_PARAMS = {
    "business/[businessId]/page.tsx": 'export function generateStaticParams() { return [{ businessId: "sample" }]; }\n',
    "deals/[offerId]/page.tsx": 'export function generateStaticParams() { return [{ offerId: "sample" }]; }\n',
    "category/[slug]/page.tsx": (
        'export function generateStaticParams() { return ["all","food","cafe","shops","health","services"].map(slug => ({ slug })); }\n'
    ),
    "directions/[businessId]/page.tsx": 'export function generateStaticParams() { return [{ businessId: "sample" }]; }\n',
    "reviews/write/[businessId]/page.tsx": 'export function generateStaticParams() { return [{ businessId: "sample" }]; }\n',
}


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    src_web = repo_root / "localboost-next"
    reports_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else repo_root / "reports"
    stage_dir = Path(os.environ.get("RUNNER_TEMP", str(repo_root / ".pages_tmp"))) / "localboost-pages"
    base_path = os.environ.get("PAGES_BASE_PATH", "")

    if stage_dir.exists():
        shutil.rmtree(stage_dir)
    stage_dir.mkdir(parents=True, exist_ok=True)

    # Copy web app excluding heavy/build folders
    shutil.copytree(
        src_web,
        stage_dir,
        ignore=shutil.ignore_patterns(".next", "out", "node_modules", "*.tsbuildinfo"),
        dirs_exist_ok=True,
    )
    # Symlink node_modules for fast CI build if already installed (junction fallback on Windows)
    src_nm = src_web / "node_modules"
    dst_nm = stage_dir / "node_modules"
    if src_nm.exists() and not dst_nm.exists():
        try:
            os.symlink(src_nm, dst_nm, target_is_directory=True)
        except OSError:
            try:
                if os.name == "nt":
                    subprocess.run(["cmd", "/c", "mklink", "/J", str(dst_nm), str(src_nm)], check=True)
                else:
                    shutil.copytree(src_nm, dst_nm, symlinks=True)
            except Exception:
                shutil.copytree(src_nm, dst_nm, symlinks=True)

    # Remove server-only API routes in the static export staging copy (GitHub Pages has no Node runtime)
    api_dir = stage_dir / "src" / "app" / "api"
    if api_dir.exists():
        shutil.rmtree(api_dir)

    # Ensure dynamic App Router pages satisfy `output: 'export'` cleanly without errors
    for rel, fn_code in DYNAMIC_ROUTES_WITH_PARAMS.items():
        target = stage_dir / "src" / "app" / rel
        if not target.exists():
            continue
        content = target.read_text(encoding="utf-8")
        if "generateStaticParams" not in content:
            is_client = bool(
                re.match(r"^(?:\s*//[^\n]*\n|\s*/\*[\s\S]*?\*/|\s)*['\"]use client['\"]", content)
            )
            if is_client:
                client_file = target.parent / "ClientPage.tsx"
                client_file.write_text(content, encoding="utf-8")
                target.write_text(
                    f"import React from 'react';\nimport ClientPage from './ClientPage';\n{fn_code}"
                    "export default function ExportWrapper() { return <ClientPage />; }\n",
                    encoding="utf-8",
                )
            else:
                target.write_text(content + "\n" + fn_code, encoding="utf-8")

    next_cfg = stage_dir / "next.config.mjs"
    next_cfg.write_text(
        f"""/** @type {{import('next').NextConfig}} */
const nextConfig = {{
  output: 'export',
  basePath: '{base_path}',
  assetPrefix: '{base_path}',
  images: {{ unoptimized: true }},
  webpack: (config) => {{
    config.resolve.fallback = {{ fs: false, net: false, tls: false }};
    return config;
  }},
}};
export default nextConfig;
""",
        encoding="utf-8",
    )

    subprocess.run(["npm", "run", "build"], cwd=stage_dir, check=True, shell=(os.name == "nt"))

    out_dir = stage_dir / "out"
    (out_dir / ".nojekyll").write_text("", encoding="utf-8")
    if reports_dir.exists():
        target_reports = out_dir / "reports"
        if target_reports.exists():
            shutil.rmtree(target_reports)
        shutil.copytree(reports_dir, target_reports)

    deploy_out = repo_root / "_site"
    if deploy_out.exists():
        shutil.rmtree(deploy_out)
    shutil.copytree(out_dir, deploy_out)
    print(f"Prepared static GitHub Pages bundle at {deploy_out}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
