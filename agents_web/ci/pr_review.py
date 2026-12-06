"""
Universal CI: Web PR Reviewer & Quality Guardrails
Executes the portfolio's local web audit skills (SEO, Responsive Layout, Firebase Pre-Deploy)
over modified Kotlin/Markdown files and reports quality guardrails.
"""
import os
import sys
import subprocess
from typing import List, Optional

SKILLS_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "skills"))
if SKILLS_DIR not in sys.path:
    sys.path.insert(0, SKILLS_DIR)

PROJECT_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))

EXCLUDE_DIRS = [
    "build/",
    ".gradle/",
    ".kobweb/",
    "public/",
    "node_modules/",
]


def get_modified_web_files(explicit_files: Optional[List[str]] = None) -> List[str]:
    """Detects modified .kt and .md files locally via git diff or explicit arguments."""
    if explicit_files:
        return [
            f for f in explicit_files
            if (f.endswith(".kt") or f.endswith(".md"))
            and os.path.exists(os.path.join(PROJECT_ROOT, f) if not os.path.isabs(f) else f)
            and not any(excl in f for excl in EXCLUDE_DIRS)
        ]

    for cmd in [
        ["git", "diff", "--name-only", "origin/main...HEAD"],
        ["git", "diff", "--name-only", "HEAD~1"],
        ["git", "status", "--porcelain"],
    ]:
        try:
            out = subprocess.check_output(cmd, cwd=PROJECT_ROOT, stderr=subprocess.DEVNULL, text=True)
            files = []
            for line in out.splitlines():
                candidate = line[3:].strip().strip('"') if cmd[1] == "status" else line.strip()
                if (candidate.endswith(".kt") or candidate.endswith(".md")) and not any(excl in candidate for excl in EXCLUDE_DIRS):
                    files.append(candidate)
            if files:
                return list(dict.fromkeys(files))
        except Exception:
            continue
    return []


def run_pr_review_and_guardrails(explicit_files: Optional[List[str]] = None) -> bool:
    """Runs SEO, Responsive Layout, and Firebase Pre-Deploy checks across the portfolio."""
    import web_seo_auditor
    import responsive_layout_checker
    import firebase_deploy_checker

    modified = get_modified_web_files(explicit_files)
    print("\n" + "=" * 70)
    print("🛡️  WEB PR REVIEW & QUALITY GUARDRAILS (devsusana-portfolio)")
    print("=" * 70)
    if modified:
        print(f"Modified Kotlin/Markdown files detected ({len(modified)}):")
        for f in modified:
            print(f"  - {f}")
    else:
        print("No specific modified .kt/.md files detected; running full workspace web audits.")

    web_seo_auditor.run_seo_audit(PROJECT_ROOT)
    responsive_layout_checker.run_responsive_audit(PROJECT_ROOT)
    firebase_deploy_checker.run_pre_deploy_check(PROJECT_ROOT)
    return True
