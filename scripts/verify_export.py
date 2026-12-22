#!/usr/bin/env python3
"""Deterministic post-export & DevSecOps verification for devsusana-portfolio."""

import json
import re
import sys
from pathlib import Path

ATTR_RE = re.compile(r'(?:href|src)="(/[^"#?]*)"')
INLINE_SCRIPT_RE = re.compile(r"<script(?![^>]*\bsrc=)[^>]*>(.*?)</script>", re.I | re.S)
TARGET_BLANK_RE = re.compile(r'<a\b[^>]*target="_blank"[^>]*>', re.I)
HTTP_URL_RE = re.compile(r'(?:src|href)="(http://[^"]+)"', re.I)

REQUIRED_SECURITY_HEADERS = {
    "Strict-Transport-Security",
    "X-Content-Type-Options",
    "X-Frame-Options",
    "Referrer-Policy",
    "Cross-Origin-Opener-Policy",
    "Permissions-Policy",
    "Content-Security-Policy",
}


def verify_firebase_security_headers(root: Path) -> list[str]:
    """Policy-as-code check ensuring firebase.json keeps required HTTP security headers."""
    errors: list[str] = []
    fb_path = root / "firebase.json"
    if not fb_path.is_file():
        return ["Missing firebase.json"]

    try:
        config = json.loads(fb_path.read_text(encoding="utf-8"))
    except json.JSONDecodeError as exc:
        return [f"Invalid JSON in firebase.json: {exc}"]

    hosting = config.get("hosting", {})
    global_headers: dict[str, str] = {}
    for rule in hosting.get("headers", []):
        if rule.get("source") == "**":
            for h in rule.get("headers", []):
                global_headers[h.get("key", "")] = h.get("value", "")

    missing = sorted(REQUIRED_SECURITY_HEADERS - set(global_headers.keys()))
    if missing:
        errors.append(f"firebase.json missing global security headers: {', '.join(missing)}")

    csp = global_headers.get("Content-Security-Policy", "")
    if csp:
        if "'unsafe-eval'" in csp:
            errors.append("firebase.json CSP must not allow 'unsafe-eval'")
        script_src_match = re.search(r"script-src\s+([^;]+)", csp)
        if script_src_match and "'unsafe-inline'" in script_src_match.group(1):
            errors.append("firebase.json CSP script-src must not allow 'unsafe-inline'")

    return errors


def verify_export(root: Path) -> int:
    errors: list[str] = []
    errors.extend(verify_firebase_security_headers(root))

    kobweb_site = root / "site" / ".kobweb" / "site"
    target_dir = kobweb_site if (kobweb_site / "index.html").is_file() else (root / "public")
    if not target_dir.is_dir():
        print(f"ERROR: Neither {kobweb_site} nor {root / 'public'} exists.")
        return 1

    index_html = target_dir / "index.html"
    if not index_html.is_file() or index_html.stat().st_size == 0:
        print(f"ERROR: Missing or empty {index_html}")
        return 1

    # Ensure source maps are not shipped in public/
    if target_dir == root / "public":
        for map_file in target_dir.rglob("*.map"):
            errors.append(f"{map_file.relative_to(root)}: source map should not be deployed to public/")

    html_files = list(target_dir.rglob("*.html"))
    for html in html_files:
        rel_html = html.relative_to(root)
        text = html.read_text(encoding="utf-8", errors="ignore")

        if "<title" not in text.lower():
            errors.append(f"{rel_html}: missing <title>")

        # 1. Broken internal links
        for ref in ATTR_RE.findall(text):
            if ref == "/favicon.ico":
                continue
            rel_ref = ref.lstrip("/")
            if not rel_ref:
                continue
            candidate = target_dir / rel_ref
            if not (
                candidate.exists()
                or (target_dir / rel_ref / "index.html").exists()
                or (target_dir / f"{rel_ref}.html").exists()
            ):
                errors.append(f"{rel_html}: broken internal link '{ref}'")

        # 2. Inline <script> tags violate strict CSP script-src
        for m in INLINE_SCRIPT_RE.finditer(text):
            if m.group(1).strip():
                errors.append(f"{rel_html}: inline <script> detected (violates strict CSP)")

        # 3. target="_blank" must include rel="noopener"
        for m in TARGET_BLANK_RE.finditer(text):
            if "noopener" not in m.group(0).lower():
                errors.append(f"{rel_html}: target=\"_blank\" link missing rel=\"noopener\"")

        # 4. No insecure http:// mixed content
        for url in HTTP_URL_RE.findall(text):
            if url.startswith(("http://localhost", "http://127.0.0.1", "http://www.w3.org")):
                continue
            errors.append(f"{rel_html}: insecure http:// link '{url}'")

    if errors:
        for err in errors[:30]:
            print(f"❌ {err}")
        return 1

    print(
        f"✅ Verified {len(html_files)} HTML file(s) and DevSecOps security gates in {target_dir.relative_to(root)}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(verify_export(Path(__file__).resolve().parent.parent))
