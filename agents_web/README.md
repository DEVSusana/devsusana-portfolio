# Universal Agentic Loop & Spec-Driven Development Engine (`agents_web`)

Autonomous, model-agnostic agentic engine adapted from `HomeTutorPro/agents_dev` for **`devsusana-portfolio`** (Kotlin/JS + Kobweb + Silk UI + Markdown Blog + Firebase Hosting).

## 1. Architecture: Two Clear Phases

1. **Phase 1 — `plan` (Think & Agree):**
   `SpecInterviewer` launches a read-only explorer subagent over `site/src/jsMain/`, interviews you in the terminal, and saves an approved contract in `specs/<slug>.md` only when you type `OK` or `APPROVED`.
2. **Phase 2 — `run` (Build, Verify & Blind Review):**
   `AgenticEngine` runs a surgical ReAct loop (`patch_file`, `write_new_file`, `audit_seo`, `audit_responsive`, `./gradlew :site:compileKotlinJs`, `./gradlew kobwebExport`, `check_firebase_deploy`), hands off to an independent read-only `BlindReviewer`, and asks for final human confirmation via `git diff`.

## 2. Setup

```bash
pip install -r agents_web/requirements.txt
export GEMINI_API_KEY="your-gemini-api-key"
# Optional: export ANTHROPIC_API_KEY="your-anthropic-api-key"
```

## 3. Commands

```bash
# Phase 1: Spec interview
python3 -m agents_web plan "Add reading time badge to BlogPostCard"

# Phase 2: Autonomous loop from an approved spec
python3 -m agents_web run --spec specs/reading_time_badge.md

# Local deterministic web audits (SEO, Responsive, Firebase)
python3 -m agents_web review

# End-to-end worktree orchestration
python3 -m agents_web orchestrate --spec specs/reading_time_badge.md

# Parallel swarm for disjoint specs
python3 -m agents_web swarm --specs specs/spec_a.md specs/spec_b.md

# Deterministic eval harness & unit tests
python3 agents_web/evals/eval_harness.py
python3 -m unittest discover -s agents_web/tests
```
