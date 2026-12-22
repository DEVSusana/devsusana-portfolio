package com.devsusana.portfolio.pages.posts

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/autonomous-agentic-loop-android-gradle")
@Composable
fun AutonomousAgenticLoopAndroidGradlePage() {
    ArticleScaffold(
        title = "From Chatbots to Autonomous Agents: Building a Self-Healing ReAct Loop for Android Development",
        date = "2026-11-06",
        readingTime = "10 min read",
        tags = listOf("Android", "Agentic Coding", "Python", "Gradle", "Kotlin", "ReAct"),
        isSpanish = false
    ) {
        ArticleSectionHeader("1. The Problem with Casual Chatbots in Real-World Android Engineering")

        ArticleParagraph(
            "Every software engineer has tried using generic web chatbots (ChatGPT, Gemini web, basic Copilots) for development. For toy scripts or standalone algorithms, they feel impressive. But the moment you attempt to use a standard chatbot on a production Android codebase with Clean Architecture, Hilt, Room, and Jetpack Compose, the workflow breaks down into friction:"
        )

        BulletItem("The Manual Copy-Paste Tax:", "The bot generates code in a browser window. You copy it into Android Studio, hit compile, encounter a compilation error, copy the Gradle traceback, paste it back into the prompt, and repeat ten times.")
        BulletItem("Hallucinated Annotations & Broken Boundaries:", "Probabilistic models frequently invent synthetic Jetpack Compose annotations, leak Android framework SDK classes into pure Kotlin domain layers, or generate deprecated APIs.")
        BulletItem("The Scorched-Earth Rewrite Anti-Pattern:", "When asked to fix a one-line bug, general-purpose LLMs re-emit the entire 400-line class, wiping out existing KDocs, imports, formatting, and delicate edge-case logic.")

        ArticleParagraph(
            "To solve this in HomeTutorPro, we built a dedicated autonomous developer engine in Python: agents_dev/. Rather than a passive chat interface, it is an active autonomous agent operating directly in the workspace under the ReAct (Reasoning + Acting) pattern, equipped with physical system tools to read, patch, compile, and self-heal."
        )

        ComparisonTable(
            headers = listOf("Dimension", "Standard Chat Assistant", "Autonomous ReAct Agent (agents_dev/)"),
            rows = listOf(
                listOf(
                    "Execution Model",
                    "Passive text generator. Zero physical access to disk or tools.",
                    "Autonomous ReAct loop. Reads files, applies surgical patches, and runs Gradle commands."
                ),
                listOf(
                    "Error Correction",
                    "Manual human round-tripping of terminal error logs.",
                    "Closed self-healing loop: reads ./gradlew output and autonomously patches syntax or type errors."
                ),
                listOf(
                    "Code Blast Radius",
                    "Overwrites entire classes, discarding comments and context.",
                    "Minimal Blast Radius via patch_file: surgical search & replace altering only faulty statements."
                ),
                listOf(
                    "Application Impact",
                    "Often requires IDE plugins or experimental SDK dependencies.",
                    "Zero overhead on Android APK: decoupled Python tooling outside the Gradle build tree."
                )
            )
        )

        ArticleSectionHeader("2. Physical Decoupling: Why agents_dev/ Lives in Python Outside Android")

        ArticleParagraph(
            "Our Android application (app/) is strictly Kotlin, Jetpack Compose, and Gradle. Many developers make the mistake of adding experimental agent libraries or scripting plugins directly into their Gradle buildSrc or app dependencies. That bloats the release APK, introduces dependency hell, and complicates CI builds."
        )

        ArticleParagraph(
            "In HomeTutorPro, agents_dev/ runs in its own isolated Python virtual environment (.venv_agente/). It acts as an external workshop assistant: it can inspect Kotlin Abstract Syntax Trees (AST), execute terminal commands, and verify Hilt dependency injection bindings, without adding a single byte to the final Android binary."
        )

        CodeSnippet(
            code = """agents_dev/
├── cli.py                      # CLI Argument Parser (--provider, --model, --spec)
├── __main__.py                 # Entry point: python -m agents_dev [plan|run]
├── core/
│   ├── engine.py               # ReAct orchestrator loop & iteration guardrails
│   ├── system_tools.py         # Hands & Eyes: read_file, patch_file, run_command
│   └── interactive.py          # Voice & Control: ask_human and colored git diff approval
├── planner/
│   └── spec_interviewer.py     # Interactive requirements interviewer & spec generator
├── skills/
│   ├── PROJECT_STANDARDS.md    # Architecture constitution (Clean Arch, OWASP Mobile)
│   ├── context_engine.py       # Layer classifier (DAO vs UseCase vs ViewModel)
│   ├── unified_reviewer.py     # Single-call Architecture + Security + KDoc auditor
│   └── hilt_checker.py         # Static validation of Hilt @Binds / @Provides contracts
└── tests/                      # Motor test suite (15 unit tests, 100% deterministic)""",
            language = "Directory Structure"
        )

        ArticleSectionHeader("3. Inside the ReAct Engine: Reasoning, Acting & Observing")

        ArticleParagraph(
            "The heart of the autonomous loop is AgenticEngine in core/engine.py. It connects modern function-calling LLMs (Google Gemini 3.1 Flash-Lite, Gemini 2.5 Pro, or Anthropic Claude 3.7 Sonnet) with our project environment:"
        )

        CodeSnippet(
            code = """class AgenticEngine:
    def __init__(self, provider: BaseLLMProvider, max_iterations: int = 30):
        self.provider = provider
        self.max_iterations = max_iterations
        self.tools = SYSTEM_TOOLS + SKILL_TOOLS + INTERACTIVE_TOOLS

    def run(self, task_description: str, spec_content: Optional[str] = None) -> bool:
        system_prompt = self._build_system_prompt(spec_content)
        messages = [{"role": "user", "content": task_description}]
        iteration = 0
        current_limit = self.max_iterations

        while iteration < current_limit:
            # 1. THINK: LLM analyzes conversation history and decides next tool
            response = self.provider.chat(messages, tools=self.tools, system_prompt=system_prompt)

            # If no further tool calls are requested, the task is finished
            if not response.has_tool_calls:
                return show_diff_and_confirm()

            # 2. ACT: Execute requested tool (read, patch, compile)
            tool_responses = []
            for tool_call in response.tool_calls:
                tool_output = self._dispatch_tool(tool_call.name, tool_call.args)
                tool_responses.append({
                    "tool_call_id": tool_call.id,
                    "tool_name": tool_call.name,
                    "content": tool_output
                })

            # 3. OBSERVE: Pass execution results (or compiler errors) back to LLM
            messages.append({"role": "tool_results", "tools": tool_responses})
            iteration += 1

        return show_diff_and_confirm()""",
            language = "Python (core/engine.py)"
        )

        ArticleSectionHeader("4. The 3 Immutable Safeguards: Determinism Over Hallucination")

        ArticleSubHeader("Safeguard 1: Minimal Blast Radius via Surgical patch_file")
        ArticleParagraph(
            "To prevent the agent from destroying working code, the system prompt and system_tools.py strictly prohibit full-file regenerations during refactorings. Instead, the agent must invoke patch_file, which operates via exact search-and-replace blocks:"
        )

        CodeSnippet(
            code = """def patch_file(path: str, search: str, replace: str) -> str:
    \"\"\"Applies surgical search & replace. Ensures 'search' exists exactly once.\"\"\"
    full_path = _resolve_path(path)
    with open(full_path, "r", encoding="utf-8") as f:
        content = f.read()

    count = content.count(search)
    if count == 0:
        return f"ERROR: Target block not found in '{path}'. Read the file again to verify exact whitespace."
    if count > 1:
        return f"ERROR: Ambiguous match: '{search}' found {count} times. Provide more surrounding context."

    new_content = content.replace(search, replace, 1)
    with open(full_path, "w", encoding="utf-8") as f:
        f.write(new_content)
    return f"SUCCESS: Successfully patched '{path}'." """,
            language = "Python (core/system_tools.py)"
        )

        ArticleSubHeader("Safeguard 2: Closed-Loop Self-Healing via Gradle")
        ArticleParagraph(
            "When the agent modifies Kotlin code, it immediately runs run_command(\"./gradlew compileDebugKotlin\"). If a variable was misspelled, an import was omitted, or an override contract was violated, the Kotlin compiler outputs the exact line number and error message."
        )
        ArticleParagraph(
            "The agent reads that compiler feedback in its observation turn, reasons about the root cause, and applies a correcting patch_file. This cycle continues autonomously until Gradle reports BUILD SUCCESSFUL."
        )

        ArticleSubHeader("Safeguard 3: The Human-in-the-Loop Red Button (y/n)")
        ArticleParagraph(
            "No matter how confident an LLM is, software engineering requires human accountability. When the agent completes all iterations and Gradle compiles cleanly, it does not commit code. Instead, interactive.py renders the full, color-coded git diff in the terminal and asks:"
        )
        ArticleParagraph(
            "👉 Do you approve these changes? (y/n) [y]:"
        )
        ArticleParagraph(
            "If the developer types 'y', changes remain staged. If the developer types 'n', git checkout . is immediately executed, restoring the working directory to its pristine prior state with zero residual pollution."
        )

        ArticleSectionHeader("5. The Two-Phase Workflow: plan vs. run")

        ArticleParagraph(
            "Real features shouldn't be coded on vague one-line prompts. Our CLI enforces a two-phase discipline:"
        )

        BulletItem("Phase 1: Requirements Interview (plan):", "Executing python -m agents_dev plan \"Add school year filter\" launches spec_interviewer.py. The agent conducts an interactive interview in the terminal, asking about repository contracts, nullable fields, and edge cases. It will not exit until you explicitly type OK or APROBADO, generating a formal specs/<feature_name>.md.")
        BulletItem("Phase 2: Autonomous Construction (run):", "Executing python -m agents_dev run --spec specs/<feature_name>.md launches the ReAct loop against the verified specification.")
        BulletItem("Interactive Turn Extension (+10 Steps):", "If a complex task reaches the default limit of 25 iterations, the agent does not quit or discard work. It prompts: 'Reached limit of 25 iterations, but agent is still actively working. Grant 10 additional steps? (y/n)'. Pressing Enter grants +10 iterations seamlessly without losing context.")

        CalloutBox {
            ArticleParagraph(
                "💡 Engineering Takeaway: \"Agents propose, compilers & tests dispose, humans approve\". An autonomous development loop isn't about replacing developer judgment—it's about automating the cognitive burden of repetitive verification, syntax lookups, and compiler error cycles while keeping the developer firmly in control of architecture and intent."
            )
        }
    }
}
