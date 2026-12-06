import contextlib
import io
import os
import sys
from typing import Dict, Any, Callable, List

# Ensure agents_web/skills is in sys.path to import existing skill modules
SKILLS_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), "../skills"))
if SKILLS_DIR not in sys.path:
    sys.path.insert(0, SKILLS_DIR)

from core.system_tools import PROJECT_ROOT


def _capture_stdout(fn: Callable, *args, **kwargs) -> str:
    """Captures stdout from existing CLI-oriented skill functions."""
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        fn(*args, **kwargs)
    return buf.getvalue().strip()


def audit_seo() -> str:
    """Runs SEO & Metadata audit across Markdown blog posts and Kobweb Kotlin pages."""
    try:
        import web_seo_auditor
        out = _capture_stdout(web_seo_auditor.run_seo_audit, PROJECT_ROOT)
        return out or "SEO Audit completed with no output."
    except Exception as e:
        return f"ERROR: Failed running SEO audit: {str(e)}"


def audit_responsive() -> str:
    """Runs Responsive Layout audit across Kobweb Kotlin UI files."""
    try:
        import responsive_layout_checker
        out = _capture_stdout(responsive_layout_checker.run_responsive_audit, PROJECT_ROOT)
        return out or "Responsive Layout audit completed with no output."
    except Exception as e:
        return f"ERROR: Failed running responsive layout audit: {str(e)}"


def check_firebase_deploy() -> str:
    """Validates Firebase Hosting config and Kobweb static export artifacts."""
    try:
        import firebase_deploy_checker
        out = _capture_stdout(firebase_deploy_checker.run_pre_deploy_check, PROJECT_ROOT)
        return out or "Firebase pre-deploy check completed with no output."
    except Exception as e:
        return f"ERROR: Failed running Firebase pre-deploy check: {str(e)}"


def scaffold_blog_post(title: str, tags: List[str] = None, author: str = "Susana Córdoba") -> str:
    """Generates a structured Markdown blog post template under site/src/jsMain/resources/markdown/posts."""
    try:
        import blog_scaffolder
        posts_dir = os.path.join(PROJECT_ROOT, "site/src/jsMain/resources/markdown/posts")
        filepath = blog_scaffolder.create_blog_post(
            title=title,
            tags=tags or ["Android", "Kotlin"],
            author=author,
            posts_dir=posts_dir,
        )
        rel_path = os.path.relpath(filepath, PROJECT_ROOT)
        return f"SUCCESS: Created blog post template at '{rel_path}'."
    except Exception as e:
        return f"ERROR: Failed scaffolding blog post: {str(e)}"


SKILL_TOOLS = [
    {
        "name": "audit_seo",
        "description": "Audits Markdown blog posts (frontmatter, description, H1) and Kobweb Kotlin pages (H1 hierarchy, Img alt attributes, PageLayout titles).",
        "parameters": {
            "type": "object",
            "properties": {}
        }
    },
    {
        "name": "audit_responsive",
        "description": "Audits Kobweb Kotlin composables for fixed pixel widths, Breakpoint responsiveness, and layout guardrails (e.g. Box vs Div CSS Grid).",
        "parameters": {
            "type": "object",
            "properties": {}
        }
    },
    {
        "name": "check_firebase_deploy",
        "description": "Validates firebase.json, .kobweb/site static export artifacts, and checks for leaked secrets before Firebase Hosting deployment.",
        "parameters": {
            "type": "object",
            "properties": {}
        }
    },
    {
        "name": "scaffold_blog_post",
        "description": "Generates a new Markdown blog post template with YAML frontmatter in site/src/jsMain/resources/markdown/posts/.",
        "parameters": {
            "type": "object",
            "properties": {
                "title": {"type": "string", "description": "Title of the blog article"},
                "tags": {
                    "type": "array",
                    "items": {"type": "string"},
                    "description": "List of tags (e.g. ['Android', 'Kobweb', 'AI'])"
                },
                "author": {"type": "string", "description": "Author name (defaults to 'Susana Córdoba')"}
            },
            "required": ["title"]
        }
    }
]


_SKILL_HANDLERS: Dict[str, Callable[[Dict[str, Any]], str]] = {
    "audit_seo": lambda args: audit_seo(),
    "audit_responsive": lambda args: audit_responsive(),
    "check_firebase_deploy": lambda args: check_firebase_deploy(),
    "scaffold_blog_post": lambda args: scaffold_blog_post(
        args.get("title", ""),
        args.get("tags"),
        args.get("author", "Susana Córdoba"),
    ),
}


def execute_skill_tool(name: str, args: Dict[str, Any]) -> str:
    """Dispatches execution for web skill tools."""
    handler = _SKILL_HANDLERS.get(name)
    if handler is not None:
        return handler(args)
    return f"ERROR: Unknown skill tool '{name}'."
