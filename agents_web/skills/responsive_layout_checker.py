#!/usr/bin/env python3
"""
Responsive Layout Checker for Kobweb Composables.
Scans Kotlin UI code for hardcoded fixed pixel widths that could break
mobile layouts, and encourages Silk Breakpoint responsive patterns.
"""

import os
import re
import sys

def audit_responsive_design(src_dir: str) -> list[str]:
    issues = []
    if not os.path.exists(src_dir):
        return [f"ℹ️ Source directory not yet created: {src_dir}"]

    # Pattern detecting hardcoded large pixel widths e.g., width(1000.px), width(800.px)
    fixed_width_pattern = re.compile(r'\.width\((\d{3,})\.px\)')

    for root, _, files in os.walk(src_dir):
        for file in files:
            if file.endswith(".kt"):
                filepath = os.path.join(root, file)
                rel_path = os.path.relpath(filepath, src_dir)

                with open(filepath, "r", encoding="utf-8") as f:
                    lines = f.readlines()

                for idx, line in enumerate(lines, start=1):
                    match = fixed_width_pattern.search(line)
                    if match:
                        px_val = int(match.group(1))
                        if px_val >= 400:
                            issues.append(
                                f"⚠️ [{rel_path}:{idx}] Hardcoded fixed width '{px_val}.px' detected. "
                                f"Consider using '.maxWidth({px_val}.px).fillMaxWidth()' or Silk Breakpoints for mobile responsiveness."
                            )

    return issues

def run_responsive_audit(base_dir: str):
    print("=" * 70)
    print("📱 RESPONSIVE LAYOUT CHECKER")
    print("=" * 70)

    src_dir = os.path.join(base_dir, "site/src/jsMain/kotlin/com/devsusana/portfolio/components")
    issues = audit_responsive_design(src_dir)

    if not issues:
        print("✅ No hardcoded desktop-only fixed widths detected!")
    else:
        for issue in issues:
            print(issue)
    print("=" * 70)

if __name__ == "__main__":
    base = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
    run_responsive_audit(base)
