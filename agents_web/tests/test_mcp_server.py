import os
import sys
import unittest

AGENTS_WEB_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if AGENTS_WEB_DIR not in sys.path:
    sys.path.insert(0, AGENTS_WEB_DIR)

import mcp_server


class TestMcpServer(unittest.TestCase):
    def test_initialize_and_tools_list(self):
        init_resp = mcp_server.handle_request({"jsonrpc": "2.0", "id": 1, "method": "initialize"})
        self.assertEqual(init_resp["result"]["serverInfo"]["name"], "devsusana-portfolio-agents")

        list_resp = mcp_server.handle_request({"jsonrpc": "2.0", "id": 2, "method": "tools/list"})
        names = {t["name"] for t in list_resp["result"]["tools"]}
        self.assertEqual(names, {"audit_seo", "audit_responsive", "check_firebase_deploy", "list_specs"})

    def test_call_list_specs(self):
        resp = mcp_server.handle_request(
            {"jsonrpc": "2.0", "id": 3, "method": "tools/call", "params": {"name": "list_specs", "arguments": {}}}
        )
        self.assertFalse(resp["result"]["isError"])


if __name__ == "__main__":
    unittest.main()
