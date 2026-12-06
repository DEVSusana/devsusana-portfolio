import os
import sys
import unittest

AGENTS_WEB_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if AGENTS_WEB_DIR not in sys.path:
    sys.path.insert(0, AGENTS_WEB_DIR)

from evals.eval_harness import run_eval_suite


class TestEvalHarness(unittest.TestCase):
    def test_eval_suite_all_cases_pass(self):
        scorecard = run_eval_suite()
        self.assertEqual(scorecard["total"], 5)
        self.assertEqual(scorecard["passed"], scorecard["total"], f"Scorecard failures: {scorecard}")


if __name__ == "__main__":
    unittest.main()
