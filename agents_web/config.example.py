"""
Configuration for Web Agent Skills in devsusana-portfolio.

SETUP:
1. Copy this file to config.py (if not already present):
      cp config.example.py config.py

2. Export your Gemini API key in your terminal:
      export GEMINI_API_KEY="your-api-key-here"

Never commit config.py with hardcoded keys to the repository.
"""

import os
from google import genai

API_KEY = os.environ.get("GEMINI_API_KEY", "")
MODEL_ID = os.environ.get("GEMINI_MODEL_ID", "gemini-2.0-flash")


def get_client():
    """Create and return a configured Gemini client.

    Raises:
        ValueError: If GEMINI_API_KEY is not set.
    """
    if not API_KEY:
        raise ValueError(
            "GEMINI_API_KEY is not set. "
            "Export it as an environment variable: export GEMINI_API_KEY='your-key'"
        )
    return genai.Client(api_key=API_KEY)
