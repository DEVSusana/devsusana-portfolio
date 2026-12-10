#!/usr/bin/env python3
"""Deterministic post-export verification for devsusana-portfolio (Kobweb static site)."""

import re
import sys
from pathlib import Path

ATTR_RE = re.compile(r'(?:href|src)="(/[^"#?]*)"')


def verify_export(root: Path) -> int:
    kobweb_site = root / "site" / ".kobweb" / "site"
    target_dir = kobweb_site if (kobweb_site / "index.html").is_file() else (root / "public")
    if not target_dir.is_dir():
        print(f"ERROR: Neither {kobweb_site} nor {root / 'public'} exists.")
        return 1

    index_html = target_dir / "index.html"
    if not index_html.is_file() or index_html.stat().st_size == 0:
        print(f"ERROR: Missing or empty {index_html}")
        return 1

    html_files = list(target_dir.rglob("*.html"))
    errors = []
    for html in html_files:
        text = html.read_text(encoding="utf-8", errors="ignore")
        if "<title" not in text.lower():
            errors.append(f"{html.relative_to(root)}: missing <title>")
        for ref in ATTR_RE.findall(text):
            if ref == "/favicon.ico":
                continue
            rel_ref = ref.lstrip("/")
            if not rel_ref:
                continue
            candidate = target_dir / rel_ref
            if not (candidate.exists() or (target_dir / rel_ref / "index.html").exists() or (target_dir / f"{rel_ref}.html").exists()):
                errors.append(f"{html.relative_to(root)}: broken internal link '{ref}'")

    if errors:
        for err in errors[:20]:
            print(f"❌ {err}")
        return 1

    print(f"✅ Verified {len(html_files)} exported HTML file(s) in {target_dir.relative_to(root)}")
    return 0


if __name__ == "__main__":
    sys.exit(verify_export(Path(__file__).resolve().parent.parent))
