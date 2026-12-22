---
name: discovery
description: Conducts structured product and technical discovery before writing a spec or code, producing a closed contract based on specs/_TEMPLATE.md.
---

# Discovery Skill

Use this skill before writing any implementation code for a new feature, page, component, or blog series refactor.

## Protocol
1. **Inspect existing context first:** Check `AGENTS.md`, `site/src/jsMain/kotlin/com/devsusana/portfolio/`, `site/src/jsMain/resources/markdown/posts/`, and `ROADMAP_BLOG_ARTICLES.md` so you do not ask obvious questions already answered by the codebase.
2. **Ask 3–5 focused questions per turn** covering:
   - Exact user problem and expected behavior (visual, SEO, routing, or content).
   - Explicit **Out of Scope** boundaries.
   - Kobweb / UI / Content rules & edge cases (Light/Dark `ColorMode`, mobile/desktop `Breakpoint`, empty/missing metadata, English code vs ES/EN Markdown).
   - Exact files/layers in **Scope** (`pages/`, `components/`, `models/`, `data/`, `styles/`, `resources/`).
   - Verifiable Acceptance Criteria (`Given / When / Then`) and Kobweb/audit verification commands.
3. **Draft cleanly:** Keep questions outside `<!-- SPEC_START -->` ... `<!-- SPEC_END -->` and maintain the contract inside following `specs/_TEMPLATE.md`.
4. **Approval gate:** Never mark `Estado: APPROVED` or start coding until the developer explicitly confirms.
