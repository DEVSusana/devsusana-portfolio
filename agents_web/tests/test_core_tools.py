import os
import sys
import tempfile
import unittest

AGENTS_WEB_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if AGENTS_WEB_DIR not in sys.path:
    sys.path.insert(0, AGENTS_WEB_DIR)

from core import skill_tools, system_tools


class TestCoreTools(unittest.TestCase):
    def test_read_patch_and_write_new_file(self):
        with tempfile.TemporaryDirectory() as tmpdir:
            target = os.path.join(tmpdir, "Sample.kt")
            write_res = system_tools.write_new_file(target, "fun greet() = \"hi\"\n")
            self.assertIn("SUCCESS", write_res)

            read_res = system_tools.read_file(target, 1, 1)
            self.assertIn("fun greet()", read_res)

            patch_res = system_tools.patch_file(target, "\"hi\"", "\"hello\"")
            self.assertIn("SUCCESS", patch_res)

            updated = system_tools.read_file(target)
            self.assertIn("\"hello\"", updated)

    def test_unknown_skill_tool_returns_error(self):
        res = skill_tools.execute_skill_tool("non_existent_skill", {})
        self.assertIn("ERROR", res)


if __name__ == "__main__":
    unittest.main()
