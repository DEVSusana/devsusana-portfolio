import os
import sys
import tempfile
import unittest

AGENTS_WEB_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if AGENTS_WEB_DIR not in sys.path:
    sys.path.insert(0, AGENTS_WEB_DIR)

from core.swarm import SwarmOrchestrator


class TestSwarmOrchestrator(unittest.TestCase):
    def test_detect_scope_overlaps(self):
        with tempfile.TemporaryDirectory() as tmpdir:
            s1 = os.path.join(tmpdir, "spec_a.md")
            s2 = os.path.join(tmpdir, "spec_b.md")
            with open(s1, "w", encoding="utf-8") as f:
                f.write("## 2. Alcance (Scope)\n- **Modificar:**\n  - `site/src/jsMain/kotlin/com/devsusana/portfolio/pages/`\n")
            with open(s2, "w", encoding="utf-8") as f:
                f.write("## 2. Alcance (Scope)\n- **Modificar:**\n  - `site/src/jsMain/kotlin/com/devsusana/portfolio/pages/Index.kt`\n")

            swarm = SwarmOrchestrator()
            overlaps = swarm.detect_scope_overlaps([s1, s2])
            self.assertEqual(len(overlaps), 1)


if __name__ == "__main__":
    unittest.main()
