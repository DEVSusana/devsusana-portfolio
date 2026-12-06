import os
import sys
import unittest
from types import SimpleNamespace
from unittest.mock import MagicMock

AGENTS_WEB_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if AGENTS_WEB_DIR not in sys.path:
    sys.path.insert(0, AGENTS_WEB_DIR)

from core.subagent import SubagentRunner
from providers.base import ToolCall


class TestSubagentRunner(unittest.TestCase):
    def test_subagent_blocks_write_tools(self):
        provider = MagicMock()
        provider.chat.side_effect = [
            SimpleNamespace(
                has_tool_calls=True,
                content="",
                tool_calls=[ToolCall(id="1", name="patch_file", args={"path": "AGENTS.md"})],
                raw=None,
            ),
            SimpleNamespace(has_tool_calls=False, content="Done.", tool_calls=[], raw=None),
        ]
        runner = SubagentRunner(provider=provider, max_iterations=3)
        out = runner.run(role="Explorer", task="Inspect AGENTS.md")
        self.assertEqual(out, "Done.")
        second_call_messages = provider.chat.call_args_list[1].kwargs["messages"]
        tool_result = second_call_messages[-1]["tools"][0]["content"]
        self.assertIn("read-only", tool_result)


if __name__ == "__main__":
    unittest.main()
