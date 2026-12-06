# devsusana-portfolio — Project Constitution (`AGENTS.md`)

**Root Package:** `com.devsusana.portfolio`  
**Target:** Kotlin Web (Compose HTML / Silk UI / Kobweb) + Markdown Blog + Firebase Hosting

---

## 1. Mandatory Stack & Global Invariants

* **All Code & Documentation in English:** All Kotlin identifiers, file names, comments, KDocs, and commit messages MUST be in English. (Markdown blog articles may be in Spanish or English as requested).
* **Tech Stack:** Kotlin (Kotlin/JS IR or Wasm), Kobweb + Silk UI (`CssStyle`, `ColorMode`, `Breakpoint`), Kobweb Markdown, Kotlin Coroutines, Firebase Hosting (`public/`).
* **Clean Web Architecture (`site/src/jsMain/kotlin/com/devsusana/portfolio/`):**
  * `components/layouts/`, `components/sections/`, `components/widgets/`
  * `models/`, `data/`, `pages/`, `styles/`
* **Case Conventions & SOLID:** `camelCase` (vars/functions), `PascalCase` (`@Composable`, classes, files), `SCREAMING_SNAKE_CASE` (constants). Keep composables small, single-purpose, and documented with KDoc.

---

## 2. Build & Verification

* Always run `./gradlew kobwebExport` after significant UI or routing changes to verify compilation and static export.
* Never deploy to Firebase Hosting without flattening `site/.kobweb/site/` into `public/` and verifying `public/index.html` exists.

---

## 3. Just-in-Time Rules Index (`.agents/rules/`)

Load ONLY the rule file(s) relevant to the task:

| Scope | Rule File |
| :--- | :--- |
| Profile & HomeTutorPro Showcase Facts | [.agents/rules/profile_context.md](.agents/rules/profile_context.md) |
| Kobweb UI, Semantic HTML & Layout Guardrails | [.agents/rules/ui_kobweb.md](.agents/rules/ui_kobweb.md) |
| Blog & Markdown Posts | [.agents/rules/blog_markdown.md](.agents/rules/blog_markdown.md) |
| Build, Flatten & Firebase Deploy | [.agents/rules/build_deploy.md](.agents/rules/build_deploy.md) |

* **AI Factory Contract:** [.agents/factory.json](.agents/factory.json)
* **Local Web Audit Skills (`agents_web/`):** See [agents_web/README.md](agents_web/README.md).
