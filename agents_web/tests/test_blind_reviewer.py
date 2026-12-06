import os
import sys
import unittest
from types import SimpleNamespace
from unittest.mock import MagicMock, patch

AGENTS_WEB_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if AGENTS_WEB_DIR not in sys.path:
    sys.path.insert(0, AGENTS_WEB_DIR)

from core.blind_reviewer import BlindReviewer


class TestBlindReviewer(unittest.TestCase):
    def test_scope_extraction_ignores_prohibited(self):
        spec = (
            "## 2. Alcance (Scope) — Archivos permitidos\n"
            "- **Modificar:**\n"
            "  - `site/src/jsMain/kotlin/com/devsusana/portfolio/pages/Index.kt`\n"
            "- **PROHIBIDO modificar:**\n"
            "  - `AGENTS.md`\n"
        )
        reviewer = BlindReviewer(provider=MagicMock())
        allowed = reviewer._extract_allowed_scope_paths(spec)
        self.assertEqual(allowed, ["site/src/jsMain/kotlin/com/devsusana/portfolio/pages/Index.kt"])

    def test_scope_violation_blocks_without_calling_llm(self):
        provider = MagicMock()
        reviewer = BlindReviewer(provider=provider)
        spec = (
            "## 2. Alcance (Scope)\n"
            "- **Modificar:**\n"
            "  - `site/src/jsMain/kotlin/com/devsusana/portfolio/pages/Index.kt`\n"
        )
        res = reviewer.review(
            goal="Update hero",
            spec_content=spec,
            git_diff="diff --git a/AGENTS.md b/AGENTS.md",
            changed_files=["AGENTS.md"],
        )
        self.assertFalse(res.passed)
        self.assertFalse(provider.chat.called)

    def test_valid_review_passes(self):
        provider = MagicMock()
        provider.chat.return_value = SimpleNamespace(content="VERDICT: PASS\n- **Changed Files Check:** OK")
        reviewer = BlindReviewer(provider=provider)
        with patch("core.blind_reviewer.subprocess.run") as mock_run:
            mock_run.return_value = SimpleNamespace(returncode=0, stdout="OK", stderr="")
            res = reviewer.review(
                goal="Update hero",
                spec_content="## 6. Comandos de verificación obligatorios\n```bash\n./gradlew :site:compileKotlinJs\n```",
                git_diff="+val x = 1",
                changed_files=["site/src/jsMain/kotlin/com/devsusana/portfolio/pages/Index.kt"],
            )
        self.assertTrue(res.passed)
        self.assertTrue(provider.chat.called)


if __name__ == "__main__":
    unittest.main()
