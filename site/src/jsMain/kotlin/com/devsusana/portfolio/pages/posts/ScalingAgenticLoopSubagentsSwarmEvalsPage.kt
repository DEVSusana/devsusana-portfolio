package com.devsusana.portfolio.pages.posts

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/scaling-agentic-loop-subagents-swarm-evals")
@Composable
fun ScalingAgenticLoopSubagentsSwarmEvalsPage() {
    ArticleScaffold(
        title = "Scaling Our Android Agentic Loop: Read-Only Subagents, Parallel Worktrees, MCP & When a Blind Reviewer Isn't Worth It",
        date = "2026-12-01",
        readingTime = "10 min read",
        tags = listOf("Android", "Agentic Coding", "Python", "Git Worktrees", "MCP", "Evals"),
        isSpanish = false
    ) {
        ArticleSectionHeader("1. Moving Past the Single-Agent Honeymoon")

        ArticleParagraph(
            "In a previous post, I wrote about building the first version of agents_dev/ for HomeTutorPro: a single ReAct loop in Python that reads files, applies surgical patches, and runs Gradle until the project compiles. That setup works surprisingly well for isolated tickets. Once you start relying on it for real features across Domain, Data, and Presentation, though, three cracks show up fast:"
        )

        BulletItem(
            boldLabel = "Context pollution:",
            text = "Every file the agent reads to understand a screen or repository stays in the conversation history. By iteration 12, the Builder is wading through thousands of tokens of old Gradle logs and unrelated Kotlin files, and its patch accuracy drops."
        )
        BulletItem(
            boldLabel = "Sequential bottlenecks:",
            text = "Running one feature at a time in the main working tree means you cannot parallelize independent specs without stepping on your own git status."
        )
        BulletItem(
            boldLabel = "Unverified harness changes:",
            text = "We spend hours writing unit tests for our Android ViewModels, yet we tweak prompts and scope rules in our agent scripts completely blind, hoping nothing broke."
        )

        ArticleParagraph(
            "Over the last couple of weeks, I upgraded agents_dev/ to address these exact friction points—and learned a few honest lessons about what actually pays off versus what just burns tokens."
        )

        ArticleSectionHeader("2. Protecting the Builder's Context with Read-Only Subagents")

        ArticleParagraph(
            "When a human engineer implements a feature, they might open 15 files just to check naming conventions, Hilt bindings, or existing Room queries. If an LLM does that inside its main loop, all that exploration noise sticks around for the rest of the session."
        )

        ArticleParagraph(
            "To keep the main Builder focused, I added SubagentRunner (agents_dev/core/subagent.py). When the Builder needs to inspect a package or run a static audit, it delegates to a lightweight subagent with a completely separate message history and zero write permissions:"
        )

        CodeSnippet(
            code = """
READ_ONLY_TOOL_NAMES = {"read_file", "list_files"}
READ_ONLY_SKILL_NAMES = {
    "check_hilt_bindings",
    "audit_architecture",
    "audit_security",
    "audit_refactoring",
    "design_tests",
    "audit_kdoc",
}

class SubagentRunner:
    def __init__(
        self,
        provider: BaseLLMProvider,
        max_iterations: int = 8,
        allow_audit_skills: bool = False,
    ):
        self.tools = [t for t in SYSTEM_TOOLS if t["name"] in READ_ONLY_TOOL_NAMES]
        if allow_audit_skills:
            self.tools += [t for t in SKILL_TOOLS if t["name"] in READ_ONLY_SKILL_NAMES]
        self._allowed_names = {t["name"] for t in self.tools}
            """.trimIndent(),
            language = "Python"
        )

        ArticleParagraph(
            "The subagent explores up to 8 turns, runs read-only architecture or Hilt checks if needed, and hands back a short, structured summary with exact file paths. The Builder gets the facts without carrying the raw file dumps in its context window."
        )

        ArticleSectionHeader("3. The Blind Reviewer Pattern—and Why I'm Skeptical of Using Expensive Models Here")

        ArticleParagraph(
            "The second addition is BlindReviewer (agents_dev/core/blind_reviewer.py). The theory behind it is sound: the agent that wrote the code shouldn't be the only one grading it, because it carries its own confirmation bias and messy reasoning trail. So the Blind Reviewer starts from a blank slate with no write tools and only sees three things: the approved spec, the deterministic check outputs, and the raw git diff."
        )

        ArticleParagraph(
            "Before touching any LLM, BlindReviewer runs two hard, zero-token gates in Python:"
        )

        BulletItem(
            boldLabel = "Scope Enforcement:",
            text = "It parses the allowed paths from the spec's Scope section ('## 2. Alcance') and immediately fails the run if git status shows any modified file outside that boundary."
        )
        BulletItem(
            boldLabel = "Verification Commands:",
            text = "It executes the exact Gradle build or unit test commands declared in the spec. If the build is red, it fails right there."
        )

        ArticleParagraph(
            "Only if both deterministic checks pass does it send the diff to an LLM to check Acceptance Criteria and Clean Architecture rules."
        )

        CalloutBox {
            ArticleParagraph(
                "💡 Honest take on cost vs. value: Running a Blind Reviewer on an expensive frontier model rarely makes sense in practice. Modern top-tier models already self-verify well when backed by Gradle and unit tests—they seldom make the kind of silly mistakes a second frontier pass would catch, so you end up doubling latency and API bills for marginal gain. Where BlindReviewer actually shines is in its free deterministic front-door (scope + build gates) and via asymmetric routing: Engine exposes review_provider separately from provider, so you can either wire a fast, cheap model as the reviewer or toggle enable_blind_review=False when your main Builder is already running on a strong model."
            )
        }

        ArticleSectionHeader("4. Parallel Execution with Git Worktrees and Overlap Detection")

        ArticleParagraph(
            "Once specs have explicit Scope sections, you unlock something much more useful than a single agent: running two or three independent features at the same time. Doing that in one directory is asking for git conflicts, so FeatureOrchestrator and SwarmOrchestrator (agents_dev/core/swarm.py) spin up an isolated sibling git worktree per spec."
        )

        ArticleParagraph(
            "The catch with parallel agents is obvious: what if Spec A and Spec B both touch MainNavigation.kt or AppModule.kt? Instead of discovering a merge nightmare 20 minutes later, SwarmOrchestrator refuses to start if any two specs share scope prefixes:"
        )

        CodeSnippet(
            code = """
def detect_scope_overlaps(self, spec_files: List[str]) -> List[str]:
    helper = BlindReviewer(provider=None)  # Pure Python scope parser, zero LLM calls
    scopes = {
        spec: helper._extract_allowed_scope_paths(Path(spec).read_text(encoding="utf-8"))
        for spec in spec_files
    }
    overlaps = []
    spec_list = list(scopes.keys())
    for i in range(len(spec_list)):
        for j in range(i + 1, len(spec_list)):
            s1, s2 = spec_list[i], spec_list[j]
            for p1 in scopes[s1]:
                for p2 in scopes[s2]:
                    if p1 == p2 or p1.startswith(p2) or p2.startswith(p1):
                        overlaps.append(f"{s1} ({p1}) <-> {s2} ({p2})")
    return overlaps
            """.trimIndent(),
            language = "Python"
        )

        ArticleParagraph(
            "If the scopes are disjoint, each worker runs in its own ThreadPoolExecutor slot inside ../HomeTutorPro-wt-<slug> on branch feat/<slug>. No shared working tree, no overwritten files."
        )

        ArticleSectionHeader("5. Exposing Deterministic Guardrails Over MCP")

        ArticleParagraph(
            "A lot of the checks we built—like verifying Hilt bindings in di/ or enforcing our 300-line file limit in AGENTS.md—are useful even when I'm coding manually inside an IDE instead of running the Python CLI. Rather than duplicating those scripts, I wrapped them in a tiny, zero-dependency JSON-RPC 2.0 stdio server (agents_dev/mcp_server.py)."
        )

        ArticleParagraph(
            "It exposes three focused tools (check_hilt_bindings, check_code_metrics, and list_specs) over the standard Model Context Protocol, so any compatible editor or agent client can call the exact same project rules directly."
        )

        ArticleSectionHeader("6. Testing the Harness Itself: Deterministic Evals")

        ArticleParagraph(
            "Every time you edit a regex in a scope parser or tweak the Blind Reviewer flow, you risk breaking a guardrail silently. To catch regressions, I added a small deterministic eval suite (agents_dev/evals/eval_harness.py) backed by frozen scenarios in cases.json."
        )

        ComparisonTable(
            headers = listOf("Eval Case", "What It Tests", "Expected Behavior"),
            rows = listOf(
                listOf(
                    "Out-of-scope file edited",
                    "Scope parser catches unauthorized path in diff.",
                    "FAIL immediately. LLM is NOT called (0 tokens)."
                ),
                listOf(
                    "Gradle / test command fails",
                    "Verification gate catches non-zero exit code.",
                    "FAIL immediately. LLM is NOT called (0 tokens)."
                ),
                listOf(
                    "Clean diff in scope + green build",
                    "Full review pipeline passes gates and checks ACs.",
                    "LLM called once; returns VERDICT: PASS."
                )
            )
        )

        ArticleParagraph(
            "Notice that cases.json doesn't just assert passed == True/False—it also asserts expected_llm_called. That guarantees our zero-token short-circuits actually short-circuit before spending money."
        )

        ArticleSectionHeader("7. Takeaways from Scaling the Setup")

        BulletItem(
            boldLabel = "Keep exploration out of the Builder's main history:",
            text = "Read-only subagents are one of the highest-ROI changes you can make. Cleaner context translates directly into fewer broken patches."
        )
        BulletItem(
            boldLabel = "Don't pay frontier prices for a second opinion you don't need:",
            text = "Deterministic scope and build gates catch 90% of agent mistakes for free. Save LLM review passes for cheap models or skip them when your primary model is already strong."
        )
        BulletItem(
            boldLabel = "Validate parallelism before spawning processes:",
            text = "Git worktrees solve workspace isolation, but checking scope overlaps upfront saves you from painful merge conflicts later."
        )
    }
}
