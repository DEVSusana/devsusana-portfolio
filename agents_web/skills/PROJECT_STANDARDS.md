# Project Web Standards — `devsusana-portfolio`

- **Root Package:** `com.devsusana.portfolio`
- **Architecture:** Clean Web Architecture (`pages/`, `components/layouts/`, `components/sections/`, `components/widgets/`, `models/`, `data/`, `styles/`).
- **Language:** All Kotlin code, identifiers, comments, KDocs, and commit messages in English. Blog posts in `site/src/jsMain/resources/markdown/posts/` may be in English or Spanish.
- **UI & Layout Guardrails:**
  - Never use Kobweb `Box` as a CSS Grid container (use `org.jetbrains.compose.web.dom.Div`).
  - Contain horizontal scroll strips (`min-width: 0` on parent, `overflow: hidden` on outer card, `max-width: 100%; min-width: 0` on scrolling `Row`).
  - Support both `ColorMode.LIGHT` and `ColorMode.DARK` via `SitePalette` tokens.
  - Use `Breakpoint` responsive modifiers (`rememberBreakpoint()`, `base`, `md`, etc.).
  - Semantic HTML: exactly one `H1` per page, `Nav`, `Main`, `Section`, `Article`, `Footer`, and `Img` with non-empty `alt`.
- **Verification & Deployment:**
  - Compile JS: `./gradlew :site:compileKotlinJs`
  - Static Export: `./gradlew kobwebExport`
  - Local Audits: `python3 agents_web/skills/web_agent_orchestrator.py`
