#!/usr/bin/env python3
"""
Blog Scaffolder Skill for Kobweb
Generates a new Markdown blog post template with YAML frontmatter
and structured sections for Android & Agentic programming articles.

Usage:
    python3 blog_scaffolder.py --title "How I Built My First AI Agent in Android" --tags "Android,AI,Gemini"
"""

import os
import re
import sys
import argparse
from datetime import datetime

DEFAULT_POSTS_DIR = os.path.abspath(
    os.path.join(os.path.dirname(__file__), "../../site/src/jsMain/resources/markdown/posts")
)

def slugify(text: str) -> str:
    """Converts a title string into a clean URL-friendly slug."""
    text = text.lower()
    text = re.sub(r'[^a-z0-9\s-]', '', text)
    text = re.sub(r'[\s-]+', '-', text).strip('-')
    return text

def to_pascal_case(text: str) -> str:
    cleaned = re.sub(r'[^a-zA-Z0-9\s]', '', text)
    return "".join(word.capitalize() for word in cleaned.split())

def create_blog_post(title: str, tags: list[str], author: str = "Susana Córdoba", posts_dir: str = DEFAULT_POSTS_DIR) -> str:
    os.makedirs(posts_dir, exist_ok=True)
    today = datetime.now().strftime("%Y-%m-%d")
    slug = slugify(title)
    filename = f"{to_pascal_case(title)}.md"
    file_path = os.path.join(posts_dir, filename)

    if os.path.exists(file_path):
        print(f"⚠️ Warning: File already exists at {file_path}")
        return file_path

    tag_list_str = ", ".join([f'"{t.strip()}"' for t in tags if t.strip()])

    content = f"""---
title: "{title}"
date: "{today}"
author: "{author}"
description: "A practical breakdown of {title.lower()} with architecture patterns and lessons learned."
tags: [{tag_list_str}]
slug: "{slug}"
image: "/images/posts/{slug}-cover.png"
---

# {title}

*Published on {today} by {author}*

## Introduction
Briefly introduce the topic and the context. What problem were you solving, or what motivated you to explore this solution?

## The Challenge
Describe the specific technical hurdles you faced:
- Architectural constraints (e.g., Clean Architecture, Jetpack Compose, state management).
- Concurrency or asynchronous challenges (Coroutines, Flow, API rate limits).
- Developer workflow bottlenecks.

## The Agentic Solution
Explain how you used AI agents or automation to tackle this:
- Which agent or workflow did you build?
- How was the prompt or skill designed?
- How did the agent interact with your codebase safely?

```kotlin
// Example Kotlin snippet illustrating the implementation
fun exampleSolution() {{
    println("Clean architecture in action")
}}
```

## Key Learnings & Architecture Impact
What did you learn from this experience?
1. **Separation of Concerns:** Keep your domain logic decoupled from agent tooling.
2. **Deterministic Validation:** Agents propose changes; tests and compilers verify them.
3. **Productivity Multiplier:** Time saved vs. initial setup effort.

## Conclusion & Next Steps
Wrap up with actionable advice for other Android and Kotlin developers starting out with agentic workflows.
"""

    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

    print(f"✅ Blog post created successfully: {file_path}")
    return file_path

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Scaffold a new Kobweb Markdown blog post.")
    parser.add_argument("--title", required=True, help="Title of the blog post")
    parser.add_argument("--tags", default="Android,Agentic Coding,Kotlin", help="Comma-separated tags")
    parser.add_argument("--author", default="Susana Córdoba", help="Author name")
    parser.add_argument("--outdir", default=DEFAULT_POSTS_DIR, help="Destination directory")

    args = parser.parse_args()
    tags = [t.strip() for t in args.tags.split(",") if t.strip()]
    create_blog_post(args.title, tags, args.author, args.outdir)
