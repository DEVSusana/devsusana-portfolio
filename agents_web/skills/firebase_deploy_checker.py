#!/usr/bin/env python3
"""
Firebase Pre-Deploy Checker.
Validates:
1. firebase.json is properly configured for Kobweb static export (.kobweb/site).
2. The static export exists and has index.html.
3. No secret keys or configuration files are exposed in the public directory.
"""

import os
import json
import sys

def check_firebase_config(base_dir: str) -> list[str]:
    issues = []
    firebase_json_path = os.path.join(base_dir, "firebase.json")

    if not os.path.exists(firebase_json_path):
        return [f"❌ firebase.json not found in project root: {firebase_json_path}"]

    try:
        with open(firebase_json_path, "r", encoding="utf-8") as f:
            data = json.load(f)

        hosting = data.get("hosting")
        if not hosting:
            issues.append("❌ Missing 'hosting' section in firebase.json.")
        else:
            public_dir = hosting.get("public")
            if public_dir not in ["public", ".kobweb/site"]:
                issues.append(f"⚠️ 'hosting.public' is set to '{public_dir}'. Expected 'public'.")
    except Exception as e:
        issues.append(f"❌ Failed to parse firebase.json: {e}")

    return issues

def check_export_artifacts(base_dir: str) -> list[str]:
    issues = []
    export_dir = os.path.join(base_dir, "public")

    if not os.path.exists(export_dir):
        issues.append("⚠️ Public export directory (public/) not found. Run './gradlew packageForFirebase' first.")
        return issues

    index_html = os.path.join(export_dir, "index.html")
    if not os.path.exists(index_html):
        issues.append("❌ index.html not found inside public/.")

    # Check for leaked sensitive files
    sensitive_patterns = [".env", "config.py", "credentials", "id_rsa"]
    for root, _, files in os.walk(export_dir):
        for f in files:
            for pat in sensitive_patterns:
                if pat in f:
                    issues.append(f"🚨 CRITICAL: Sensitive file detected in public export: {os.path.join(root, f)}")

    return issues

def run_pre_deploy_check(base_dir: str):
    print("=" * 70)
    print("🔥 FIREBASE PRE-DEPLOY CHECKER")
    print("=" * 70)

    issues = []
    issues.extend(check_firebase_config(base_dir))
    issues.extend(check_export_artifacts(base_dir))

    if not issues:
        print("✅ Ready to deploy! Run: firebase deploy --only hosting")
    else:
        for issue in issues:
            print(issue)

    print("=" * 70)

if __name__ == "__main__":
    base = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
    run_pre_deploy_check(base)
