package com.devsusana.portfolio.pages.posts

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/shift-left-agentic-quality-ci-git-hooks")
@Composable
fun ShiftLeftAgenticQualityCiGitHooksPage() {
    ArticleScaffold(
        title = "Shift-Left Agentic Quality: CI Guardrails, Smart Token Optimization & Pre-Push Git Hooks",
        date = "2026-11-09",
        readingTime = "9 min read",
        tags = listOf("CI/CD", "Shift-Left", "Git Hooks", "OWASP Mobile", "Clean Architecture", "AI Guardrails"),
        isSpanish = false
    ) {
        ArticleSectionHeader("1. The Scaling Bottleneck of AI Code Reviews in CI")

        ArticleParagraph(
            "Integrating AI auditors into Continuous Integration (CI/CD) pipelines is rapidly becoming an industry priority. However, naive implementations that invoke LLMs across every commit in a Pull Request immediately encounter two major roadblocks:"
        )

        BulletItem("Quota Depletion & HTTP 429 Rate Limits:", "Dispatching separate prompts for Architecture, Security, Documentation, and Style across 10 modified files requires 40+ LLM requests per push. On typical developer or free tiers, this exhausts token buckets instantly, causing CI jobs to fail randomly.")
        BulletItem("Hallucinated Review Noise:", "When an LLM reviews an isolated file without architectural context, it hallucinates false violations. For instance, it might chastise a Room DAO for not performing data encryption (which belongs to Room/Keystore infrastructure) or flag a ViewModel for not implementing database transactions.")

        ArticleParagraph(
            "To solve this in HomeTutorPro, we engineered an intelligent Shift-Left audit pipeline powered by a Context Engine, a single-call Unified Reviewer (cutting API requests by 85%), and local pre-push Git hooks."
        )

        ComparisonTable(
            headers = listOf("Dimension", "Naive CI LLM Review", "Shift-Left Unified Pipeline (HomeTutorPro)"),
            rows = listOf(
                listOf(
                    "API Calls Per File",
                    "4 to 5 separate prompts (Architecture, Security, KDoc, Refactor). High 429 rate limit risk.",
                    "Exactly 1 consolidated call via unified_reviewer.py. 85% token reduction."
                ),
                listOf(
                    "False Positive Rate",
                    "High (flags Room DAOs for lack of encryption or Use Cases for missing UI state).",
                    "Near zero: Context Engine injects strict in-scope and out-of-scope boundaries per layer."
                ),
                listOf(
                    "PR Comment Noise",
                    "Floods PR with dozens of informational comments, drowning actual bugs.",
                    "Informational items (🟢) are filtered out; only critical blockers (🔴) and warnings (🟡) surface."
                ),
                listOf(
                    "Feedback Timing",
                    "Tardy feedback: runs in GitHub Actions 10–15 minutes after git push.",
                    "Shift-Left: runs locally via .git/hooks/pre-push before code ever leaves the developer's laptop."
                )
            )
        )

        ArticleSectionHeader("2. Grounding the LLM: The Context Engine (context_engine.py)")

        ArticleParagraph(
            "Language models cannot audit Clean Architecture if they don't know which layer a file belongs to. In agents_dev/skills/context_engine.py, we built an AST and path classifier that categorizes files into architectural archetypes (DAO, Entity, UseCase, Repository, ViewModel, Composable) and pairs them with explicit anti-hallucination boundaries:"
        )

        CodeSnippet(
            code = """# Extract from context_engine.py: Defining in-scope and out-of-scope rules
ARCHETYPE_BOUNDARIES = {
    "ROOM_DAO": {
        "title": "Room Data Access Object (Data Layer)",
        "in_scope": [
            "Verify @Query statements use parameterized bindings (:param) to prevent SQL injection.",
            "Ensure reactive methods return Flow<T> or suspend functions for coroutine safety.",
            "Verify @Insert, @Update, and @Delete methods have explicit OnConflictStrategy."
        ],
        "out_of_scope": [
            "DO NOT report missing database-level encryption (SQLCipher) or KeyStore management.",
            "DO NOT flag DAOs for handling sensitive student entities; DAOs are low-level persistence.",
            "DO NOT suggest business validation rules; validation belongs strictly in Domain Use Cases."
        ]
    },
    "DOMAIN_USE_CASE": {
        "title": "Domain Use Case (Domain Layer)",
        "in_scope": [
            "Strictly enforce pure Kotlin: ZERO imports of android.* or external UI frameworks.",
            "Verify adherence to single-responsibility (operator fun invoke()).",
            "Ensure business rules comply with BUSINESS_RULES.md specifications."
        ],
        "out_of_scope": [
            "DO NOT suggest Android Context, SharedPreferences, or Room annotations."
        ]
    }
}""",
            language = "Python (context_engine.py)"
        )

        ArticleSectionHeader("3. The Unified Reviewer: 85% API Call & Cost Reduction")

        ArticleParagraph(
            "Rather than running 5 separate specialist scripts sequentially, unified_reviewer.py consolidates Architecture, OWASP Mobile Security, and KDoc compliance into a single structured prompt per modified file. It enforces strict JSON outputs containing only actionable defects:"
        )

        CodeSnippet(
            code = """def run_unified_review(file_path: str) -> dict:
    comp_type = classify_component(file_path, code)
    boundaries = get_component_boundaries(comp_type)
    sibling_context = get_related_project_context(file_path)

    prompt = f\"\"\"
Act as a Principal Android Software Engineer & Security Auditor.
Perform a surgical code review on this Kotlin file.

TARGET COMPONENT: {boundaries['title']} ({comp_type})
FILE: {file_path}

VERIFICATION CHECKLIST (IN-SCOPE):
{\"\n\".join(f"- {item}" for item in boundaries['in_scope'])}

STRICT ANTI-HALLUCINATION BOUNDARIES:
{\"\n\".join(f"- {item}" for item in boundaries['out_of_scope'])}
- Do NOT generate informational test cases or stylistic nitpicks. Report ONLY actionable defects.

OUTPUT FORMAT: Return strictly valid JSON:
{{
  \"critical_count\": int,
  \"warning_count\": int,
  \"findings\": [
    {{\"severity\": \"CRITICAL|WARNING\", \"category\": \"ARCHITECTURE|SECURITY|KDOC\", \"line\": int, \"message\": str}}
  ]
}}
\"\"\"
    # Single LLM call with structured output
    return client.models.generate_content(...)""",
            language = "Python (unified_reviewer.py)"
        )

        ArticleSectionHeader("4. GitHub PR Guardrails: Signal Over Noise (pr_review.py)")

        ArticleParagraph(
            "In CI workflows (GitHub Actions), pr_review.py detects changed Kotlin files via git diff origin/develop...HEAD. To keep code reviews actionable and avoid alert fatigue:"
        )

        BulletItem("Purging Previous Bot Comments:", "Before posting, the script finds and deletes its own outdated comments on the PR, keeping the pull request discussion clean.")
        BulletItem("Zero-Noise Filtering:", "If all checks pass, it simply reports 'All in Order ✅'. If findings exist, it filters out all informational green rows (🟢 info) and renders an uncluttered markdown table containing only critical (🔴) and warning (🟡) entries.")
        BulletItem("The Dual-Gate Strategy (Advisory in CI):", "In GitHub Actions, the reviewer operates in an advisory role (sys.exit(0)), surfacing critical observations with high visibility for human peer-reviewers without blocking the merge pipeline. This deliberate design ensures that third-party LLM rate-limit spikes or network hiccups never paralyze urgent releases or hold team velocity hostage.")

        ArticleSectionHeader("5. Shift-Left Local Enforcement: Why pre-push Beats pre-commit")

        ArticleParagraph(
            "Waiting 15 minutes for GitHub Actions to report an architectural violation breaks developer flow. The Shift-Left principle dictates catching issues on the developer's laptop before the code ever leaves the machine."
        )

        ArticleParagraph(
            "Many projects attempt this with Git pre-commit hooks. However, pre-commit is an anti-pattern for AI audits: it triggers on every micro-commit ('WIP', 'Fix typo'), slowing down the developer and burning API quotas. Instead, we implement a Dual-Gate Architecture: while CI remains advisory, the local pre-push hook acts as the strict Hard Gate (exit 1), executing exclusively when the engineer decides to share work with the remote repository:"
        )

        ComparisonTable(
            headers = listOf("Gate Layer", "Location & Trigger", "Enforcement Policy", "Tech Lead Rationale"),
            rows = listOf(
                listOf(
                    "Gate 1: Hard Gate",
                    "Local Workstation (.git/hooks/pre-push on git push)",
                    "STRICT BLOCKER (exit 1 on critical findings)",
                    "Immediate feedback where the engineer has full context and terminal tools (python -m agents_dev run) to auto-patch before sharing."
                ),
                listOf(
                    "Gate 2: Advisory Gate",
                    "GitHub Actions CI (pr_review.py on Pull Request)",
                    "ADVISORY & VISIBLE (sys.exit(0) with markdown table)",
                    "Empowers human peer reviewers without risking false-positive build freezes or third-party API outage bottlenecks."
                )
            )
        )

        CodeSnippet(
            code = """#!/bin/bash
# .git/hooks/pre-push: Shift-Left Agentic Guardrail
echo "🔍 Running pre-push Agentic Quality Audit..."

# Activate agent environment
source agents_dev/.venv_agente/bin/activate

# Execute unified reviewer against files changed in this branch
python3 agents_dev/ci/pr_review.py --local-pre-push

if [ ${'$'}? -ne 0 ]; then
    echo "❌ PUSH REJECTED: Critical architectural or security violations detected."
    echo "👉 Fix the issues listed above or run 'python -m agents_dev run' to auto-patch."
    exit 1
fi

echo "✅ All Agentic Quality checks passed. Pushing to remote..."
exit 0""",
            language = "Bash (.git/hooks/pre-push)"
        )

        ArticleParagraph(
            "This strategy is especially powerful in enterprise environments where developers do not have administrative permissions to modify repository CI/CD settings. The pre-push hook acts as a local personal gatekeeper, ensuring your code is always pristine."
        )

        ArticleSectionHeader("6. Key Architecture Lessons")

        BulletItem("Grounding Precedes Reasoning:", "An LLM without a Context Engine will hallucinate cross-layer violations. Always feed explicit in-scope and out-of-scope boundaries.")
        BulletItem("Consolidate Prompts Aggressively:", "Multiplying agent prompts multiplies API latency and cost. 1 unified prompt per file delivers higher coherence and 85% fewer HTTP round trips.")
        BulletItem("Silence Informational Noise:", "If an alert isn't actionable, don't show it. Developers ignore review tools that cry wolf.")
        BulletItem("Push Shift-Left to the Edge:", "Moving automated verification from cloud CI down to local pre-push hooks saves developer time, reduces cloud CI runner minutes, and prevents broken code from ever reaching the team.")

        CalloutBox {
            ArticleParagraph(
                "💡 Shift-Left Philosophy: \"The cheapest bug to fix is the one that never leaves your local git tree\". By combining local pre-push hooks with a context-grounded unified reviewer, we turn AI from a noisy novelty into an invisible, deterministic guardian of production architecture."
            )
        }
    }
}
