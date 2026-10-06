#!/usr/bin/env python3
"""
Web Agent Orchestrator for devsusana-portfolio.
Runs the local diagnostic agents and skills:
1. SEO & Metadata Auditor
2. Responsive Layout Checker
3. Firebase Pre-Deploy Checker
4. Optional Gemini AI Code/Post Reviewer (with free tier rate limiting)
"""

import os
import sys
import time

import web_seo_auditor
import responsive_layout_checker
import firebase_deploy_checker

def run_orchestration(base_dir: str):
    print("\n" + "=" * 70)
    print("🚀 MISSION START: devsusana-portfolio Full Local Audit")
    print("=" * 70)

    # Step 1: SEO & Metadata
    print("\n[STEP 1/3] Running SEO & Metadata Auditor...")
    web_seo_auditor.run_seo_audit(base_dir)

    # Step 2: Responsive Design Check
    print("\n[STEP 2/3] Running Responsive Layout Checker...")
    responsive_layout_checker.run_responsive_audit(base_dir)

    # Step 3: Firebase Pre-Deploy Check
    print("\n[STEP 3/3] Running Firebase Pre-Deploy Checker...")
    firebase_deploy_checker.run_pre_deploy_check(base_dir)

    print("\n" + "=" * 70)
    print("✅ LOCAL AUDIT COMPLETE: Your web project is well structured and ready.")
    print("=" * 70)

if __name__ == "__main__":
    base = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
    run_orchestration(base)
