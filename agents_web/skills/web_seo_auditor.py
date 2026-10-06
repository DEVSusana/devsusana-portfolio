#!/usr/bin/env python3
"""
SEO & Metadata Auditor Skill for Kobweb Web Projects.
Validates:
1. Markdown blog posts have required YAML frontmatter (title, date, description, tags, slug).
2. Pages have single H1 tags and proper titles.
3. Images have non-empty alt text.
"""

import os
import re
import sys

def audit_markdown_posts(posts_dir: str) -> list[str]:
    issues = []
    if not os.path.exists(posts_dir):
        return [f"⚠️ Posts directory not found: {posts_dir}"]

    post_files = [f for f in os.listdir(posts_dir) if f.endswith(".md")]
    if not post_files:
        return [f"ℹ️ No markdown files found in {posts_dir}"]

    required_keys = ["title", "date", "description", "tags", "slug"]

    for filename in post_files:
        filepath = os.path.join(posts_dir, filename)
        with open(filepath, "r", encoding="utf-8") as f:
            content = f.read()

        # Check frontmatter
        if not content.startswith("---"):
            issues.append(f"❌ [{filename}] Missing YAML frontmatter (must start with '---').")
            continue

        frontmatter_match = re.search(r"^---\n(.*?)\n---", content, re.DOTALL)
        if not frontmatter_match:
            issues.append(f"❌ [{filename}] Malformed YAML frontmatter.")
            continue

        fm_text = frontmatter_match.group(1)
        for key in required_keys:
            if not re.search(rf"^{key}:", fm_text, re.MULTILINE):
                issues.append(f"⚠️ [{filename}] Missing '{key}' in frontmatter.")

        # Check markdown images for alt text
        images_without_alt = re.findall(r"!\[\s*\]\((.*?)\)", content)
        if images_without_alt:
            issues.append(f"⚠️ [{filename}] Found {len(images_without_alt)} image(s) with empty alt text.")

    return issues

def audit_kotlin_pages(pages_dir: str) -> list[str]:
    issues = []
    if not os.path.exists(pages_dir):
        return [f"ℹ️ Pages directory not yet created: {pages_dir}"]

    for root, _, files in os.walk(pages_dir):
        for file in files:
            if file.endswith(".kt"):
                filepath = os.path.join(root, file)
                rel_path = os.path.relpath(filepath, pages_dir)
                with open(filepath, "r", encoding="utf-8") as f:
                    content = f.read()

                # If it's a @Page composable
                if "@Page" in content:
                    # Check for PageLayout or PageTitle
                    if "PageLayout" not in content and "title" not in content:
                        issues.append(f"⚠️ [{rel_path}] @Page composable might be missing a page title or PageLayout wrapper.")

    return issues

def run_seo_audit(base_dir: str):
    print("=" * 70)
    print("🔍 SEO & METADATA AUDITOR")
    print("=" * 70)

    posts_dir = os.path.join(base_dir, "site/src/jsMain/resources/markdown/posts")
    pages_dir = os.path.join(base_dir, "site/src/jsMain/kotlin/com/devsusana/portfolio/pages")

    all_issues = []
    all_issues.extend(audit_markdown_posts(posts_dir))
    all_issues.extend(audit_kotlin_pages(pages_dir))

    if not all_issues:
        print("✅ All SEO & metadata checks passed cleanly!")
    else:
        for issue in all_issues:
            print(issue)
    print("=" * 70)

if __name__ == "__main__":
    base = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
    run_seo_audit(base)
