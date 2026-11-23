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
import random
import time

try:
    from google import genai
except ImportError:
    genai = None

API_KEY = os.environ.get("GEMINI_API_KEY", "")
MODEL_ID = os.environ.get("GEMINI_MODEL", os.environ.get("GEMINI_MODEL_ID", "gemini-2.5-flash"))


def get_client():
    """Create and return a configured Gemini client (v1beta).

    Raises:
        ValueError: If GEMINI_API_KEY is not set.
    """
    if not genai:
        raise ImportError(
            "The 'google-genai' package is not installed. "
            "Install it via: pip install google-genai"
        )
    if not API_KEY:
        raise ValueError(
            "GEMINI_API_KEY is not set. "
            "Export it as an environment variable: export GEMINI_API_KEY='your-key'"
        )
    return genai.Client(api_key=API_KEY, http_options={"api_version": "v1beta"})


class MockResponse:
    def __init__(self, text):
        self.text = text


def generate_content_with_retry(client, contents, config_args=None, max_retries=2, initial_delay=8):
    """Generates content using Gemini with exponential backoff, jitter, and JSON-mode fallback."""
    delay = initial_delay
    for attempt in range(max_retries + 1):
        try:
            if config_args:
                return client.models.generate_content(
                    model=MODEL_ID,
                    contents=contents,
                    config=config_args
                )
            return client.models.generate_content(
                model=MODEL_ID,
                contents=contents
            )
        except Exception as e:
            err_str = str(e)
            if "JSON mode is not enabled" in err_str and config_args is not None:
                try:
                    return client.models.generate_content(
                        model=MODEL_ID,
                        contents=contents
                    )
                except Exception as inner_e:
                    err_str = str(inner_e)

            is_transient = any(
                code in err_str
                for code in ("429", "RESOURCE_EXHAUSTED", "503", "UNAVAILABLE", "500", "INTERNAL", "high traffic")
            )
            if is_transient:
                if attempt < max_retries:
                    jitter = random.uniform(1.0, 3.0)
                    retry_base = 5.0 if ("503" in err_str or "UNAVAILABLE" in err_str or "high traffic" in err_str) else delay
                    sleep_time = retry_base + jitter
                    print(
                        f"\nTransient API Error ({err_str[:60]}...). "
                        f"Retrying in {sleep_time:.1f}s (Attempt {attempt + 1}/{max_retries})..."
                    )
                    time.sleep(sleep_time)
                    delay *= 2
                    continue
                print("\nQuota exhausted for the free API tier.")
            raise e
