import os
from typing import List, Dict, Any, Optional

from providers.base import BaseLLMProvider
from core.system_tools import SYSTEM_TOOLS, execute_system_tool, PROJECT_ROOT
from core.skill_tools import SKILL_TOOLS, execute_skill_tool
from core.interactive import INTERACTIVE_TOOLS, execute_interactive_tool, show_diff_and_confirm
from core.blind_reviewer import BlindReviewer
from core.subagent import SubagentRunner

DELEGATE_SUBAGENT_TOOL = {
    "name": "delegate_subagent",
    "description": (
        "Launch an isolated read-only subagent to explore Kobweb pages, components, styles, or blog posts "
        "during task analysis without cluttering the main context window."
    ),
    "parameters": {
        "type": "object",
        "properties": {
            "role": {
                "type": "string",
                "description": "Short role title, e.g. 'Kobweb Explorer' or 'Blog Post Inspector'.",
            },
            "task": {
                "type": "string",
                "description": "Specific read-only research task and what file paths/facts to return.",
            },
        },
        "required": ["role", "task"],
    },
}


class AgenticEngine:
    """
    Universal Autonomous Agentic Engine based on the ReAct (Reason + Act) loop.
    Governs autonomous execution, read-only subagent delegation, Kobweb/Gradle self-healing,
    independent Blind Reviewer verification, and final human confirmation.
    """

    def __init__(
        self,
        provider: BaseLLMProvider,
        max_iterations: int = 30,
        enable_blind_review: bool = True,
        review_provider: Optional[BaseLLMProvider] = None,
        max_review_rounds: int = 1,
        max_subagents: int = 3,
    ):
        self.provider = provider
        self.max_iterations = max_iterations
        self.enable_blind_review = enable_blind_review
        self.review_provider = review_provider or provider
        self.max_review_rounds = max_review_rounds
        self.max_subagents = max(0, max_subagents)
        self._subagents_used = 0
        self.tools = SYSTEM_TOOLS + SKILL_TOOLS + INTERACTIVE_TOOLS
        if self.max_subagents > 0:
            self.tools = self.tools + [DELEGATE_SUBAGENT_TOOL]

    def _load_project_guidelines(self) -> str:
        """Loads project architecture and web guidelines from AGENTS.md."""
        agents_md = os.path.join(PROJECT_ROOT, "AGENTS.md")
        if os.path.exists(agents_md):
            try:
                with open(agents_md, "r", encoding="utf-8") as f:
                    return f"### MANDATORY CODING & WEB ARCHITECTURE GUIDELINES (AGENTS.md):\n{f.read()}"
            except Exception:
                pass
        return ""

    def _build_system_prompt(self, spec_content: Optional[str] = None) -> str:
        """Constructs the agent's behavior and system directives."""
        base_prompt = f"""You are Antigravity Core, a Senior Kotlin Web & Kobweb Staff Engineer operating as an autonomous development agent.
You are running directly inside the `devsusana-portfolio` workspace.

{self._load_project_guidelines()}

### STRICT AGENTIC OPERATING PROTOCOL:
1. **Spec-Driven & ReAct Execution:**
   - Review the user's goal or specification thoroughly before taking any action.
   - Plan your steps, inspect files using `read_file` or `list_files`, apply changes, and verify.

2. **SURGICAL PRECISION & MINIMAL BLAST RADIUS (CRITICAL):**
   - NEVER regenerate or overwrite an entire file when refactoring or fixing errors.
   - Use `patch_file` to modify ONLY the exact faulty statement, composable, or section and its directly affected references.
   - Leave all other working code, imports, comments, and structure 100% untouched.
   - Only use `write_new_file` when creating an entirely brand new file or blog post.

3. **HONESTY & NO GUESSWORK:**
   - If a design, copywriting, or architectural decision is ambiguous, immediately call `ask_human` to consult the developer. Never guess or invent unverified profile facts.

4. **MANDATORY VERIFICATION & QUALITY GATES:**
   - **SEO & ACCESSIBILITY AUDIT:** Run `audit_seo` after modifying or adding pages, images, or Markdown blog posts.
   - **RESPONSIVE & KOBWEB GUARDRAILS:** Run `audit_responsive` after modifying UI composables. Ensure `ColorMode` support, `Breakpoint` responsiveness, semantic HTML, and never use `Box` as a CSS Grid container.
   - **COMPILATION & SELF-HEALING:** Run `./gradlew :site:compileKotlinJs` or `./gradlew kobwebExport` using `run_command`. If it fails, locate the compiler error and patch it surgically.
   - **FIREBASE PRE-DEPLOY CHECK:** Run `check_firebase_deploy` after `./gradlew kobwebExport` when validating deployment readiness.

5. **TERMINATION CRITERIA (CRITICAL):**
   - When you have inspected the code, verified SEO, responsiveness, and Kobweb compilation/export, and applied any needed fixes:
   - STOP calling tools immediately.
   - Do NOT repeatedly call audit tools if you already obtained their output.
   - Output your comprehensive final evaluation report in plain text explaining what was audited, the findings, and the verified status.
"""
        if spec_content:
            base_prompt += f"\n\n### ACTIVE FEATURE SPECIFICATION:\n{spec_content}"

        return base_prompt

    def _dispatch_tool(self, name: str, args: Dict[str, Any]) -> str:
        """Dispatches tool execution to the appropriate layer."""
        if name == "delegate_subagent":
            if self._subagents_used >= self.max_subagents:
                return (
                    f"Subagent limit reached ({self._subagents_used}/{self.max_subagents}). "
                    "Proceed directly with your own tools."
                )
            self._subagents_used += 1
            role = args.get("role", "Kobweb Explorer")
            task = args.get("task", "")
            print(f"    🛰️ Launching subagent [{self._subagents_used}/{self.max_subagents}] ({role})...")
            return SubagentRunner(provider=self.provider, allow_audit_skills=True).run(role=role, task=task)
        if any(t["name"] == name for t in SYSTEM_TOOLS):
            return execute_system_tool(name, args)
        elif any(t["name"] == name for t in SKILL_TOOLS):
            return execute_skill_tool(name, args)
        elif any(t["name"] == name for t in INTERACTIVE_TOOLS):
            return execute_interactive_tool(name, args)
        else:
            return f"ERROR: Tool '{name}' is not registered."

    def run(self, goal: str, spec_file: Optional[str] = None) -> bool:
        """
        Executes the autonomous agentic loop until the goal is achieved.
        """
        self._subagents_used = 0
        spec_content = None
        if spec_file:
            full_spec_path = os.path.join(PROJECT_ROOT, spec_file) if not os.path.isabs(spec_file) else spec_file
            if os.path.exists(full_spec_path):
                with open(full_spec_path, "r", encoding="utf-8") as f:
                    spec_content = f.read()
                print(f"📄 Spec loaded: {os.path.basename(full_spec_path)}")
            else:
                print(f"⚠️ Spec file '{spec_file}' not found. Proceeding with direct goal.")

        system_prompt = self._build_system_prompt(spec_content)
        messages: List[Dict[str, Any]] = [
            {"role": "user", "content": goal}
        ]

        print("\n" + "🚀" + "═" * 70)
        print("🤖 [STARTING AUTONOMOUS AGENTIC LOOP]")
        print(f"🎯 Goal: {goal}")
        print("═" * 72)

        iteration = 0
        review_round = 0
        current_limit = self.max_iterations

        while iteration < current_limit:
            print(f"\n🧠 [Iteration {iteration + 1}/{current_limit}] Thinking...")
            try:
                response = self.provider.chat(
                    messages=messages,
                    tools=self.tools,
                    system_prompt=system_prompt
                )
            except Exception as e:
                print(f"❌ Error in LLM call: {e}")
                return False

            if not response.has_tool_calls:
                print("\n" + "🎯" + "═" * 70)
                print("✅ [BUILDER FINISHED IMPLEMENTATION]")
                print("═" * 72)
                print(f"\n{response.content}\n")

                if self.enable_blind_review:
                    print("\n" + "🔍" + "═" * 70)
                    print("🕵️ [PHASE 2B: INDEPENDENT BLIND REVIEWER]")
                    print("═" * 72)
                    reviewer = BlindReviewer(provider=self.review_provider)
                    review_result = reviewer.review(goal=goal, spec_content=spec_content)
                    print(f"\n{review_result.report}\n")

                    if not review_result.passed and review_round < self.max_review_rounds:
                        review_round += 1
                        print(f"🔁 Blind Reviewer rejected changes (round {review_round}/{self.max_review_rounds}). Returning findings to Builder...")
                        messages.append({"role": "assistant", "content": response.content or ""})
                        messages.append({
                            "role": "user",
                            "content": (
                                "An independent Blind Reviewer inspected your git diff against the spec and REJECTED it.\n"
                                "Fix ONLY the issues listed below, re-run verification, and stop when resolved:\n\n"
                                f"{review_result.report}"
                            ),
                        })
                        iteration += 1
                        continue

                return show_diff_and_confirm()

            messages.append({
                "role": "assistant",
                "content": response.content,
                "tool_calls": [
                    {"id": tc.id, "name": tc.name, "args": tc.args} for tc in response.tool_calls
                ],
                "raw": response.raw
            })

            if response.content:
                print(f"💬 {response.content}")

            tool_responses = []
            for tool_call in response.tool_calls:
                print(f"🛠️  Executing: {tool_call.name}({tool_call.args})")
                tool_output = self._dispatch_tool(tool_call.name, tool_call.args)

                first_line = tool_output.strip().split("\n")[0] if tool_output else "Empty output"
                print(f"    ↳ Result: {first_line[:90]}")

                tool_responses.append({
                    "tool_call_id": tool_call.id,
                    "tool_name": tool_call.name,
                    "content": tool_output
                })

            messages.append({
                "role": "tool_results",
                "tools": tool_responses
            })

            iteration += 1

            if iteration >= current_limit:
                print("\n" + "⚠️" + "═" * 70)
                print(f"⚠️ Reached limit of {current_limit} iterations, but the agent is still actively working.")
                print("═" * 72)
                try:
                    user_input = input("👉 Do you want to grant 10 additional steps to complete the task? (y/n) [y]: ").strip().lower()
                except (EOFError, KeyboardInterrupt):
                    user_input = "n"

                if user_input in ("", "y", "yes", "s", "si", "sí"):
                    current_limit += 10
                    print(f"⏩ Extension granted (+10 steps). New limit: {current_limit} iterations.")
                else:
                    break

        print(f"\n⚠️ Agentic loop finished after {iteration} iterations.")
        return show_diff_and_confirm()
