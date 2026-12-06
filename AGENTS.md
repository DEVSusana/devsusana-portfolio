# Comprehensive Kobweb & Web Development Guide (AGENTS.md)

**Project:** `devsusana-portfolio`  
**Root Package:** `com.devsusana.portfolio`  
**Target:** Kotlin Web (Compose HTML / Silk UI / Kobweb) + Markdown Blog + Firebase Hosting  

---

## 0. CRITICAL POLICIES & CONSTRAINTS (MANDATORY)

* **All Code & Documentation Language:** All code, function names, variable names, file names, KDocs, comments, commit messages, and documentation **must be in English**. (Blog article content written in Markdown may be in Spanish or English as requested by the user).
* **Package Identity:** Use `com.devsusana.portfolio` for all Kotlin classes and composables.

---

## 0.1. DEVELOPER PROFILE & SHOWCASE CONTEXT (HomeTutorPro)

Whenever answering questions, generating articles, or writing code related to Susana's experience and showcase projects, adhere strictly to the following verified facts:

* **Susana Córdoba:** Senior Android Engineer & Tech Lead with 7+ years of professional experience across mobile ecosystems.
  * **Current:** Software Engineer Mobile II at **Babel** (Sevilla, Spain - Kotlin, Jetpack Compose, Clean Architecture).
  * **Prior Roles:** Senior Android Engineer / Tech Lead at **Qaroní** (2024-2026, legacy modernization, MVVM, mentoring), Senior Android Engineer at **Devoteam** (2023-2024, Compose, KMP), Senior Android Engineer at **NTT Data Europe & Latam / CaixaBankNow** (2020-2023, high-security banking app, MVP/MVVM, Jenkins CI/CD), Mobile Developer at **Ecommerce Farm** (2019-2020, sports betting apps, Android & Swift iOS).
  * **Profiles:** GitHub: `https://github.com/DEVSusana` | LinkedIn: `https://www.linkedin.com/in/susanacordobaserrano/` | Email: `susanacordobaserrano@gmail.com`.

* **Featured Android Showcase Project: HomeTutorPro**
  * **Local Workspace Path:** `/Users/susanacordobaserrano/AndroidStudioProjects/HomeTutorPro`
  * **Architecture Structure:** Production-grade **Monomodule 3-tier Layered Clean Architecture** (strict layered structure: Domain, Data, Presentation; NOT feature modules).
    * `domain/`: Pure Kotlin business logic (entities, repository interfaces, use cases). Zero Android SDK imports. Compliant with `BUSINESS_RULES.md`.
    * `data/`: Offline-first persistence via Room Database (single source of truth), Firestore sync (`SyncScheduler` with `WorkManager`), repository implementations, mappers, and data sources.
    * `presentation/`: Jetpack Compose with Material 3, MVVM + Unidirectional Data Flow (UDF), type-safe navigation.
  * **Local AI / Agentic Architecture:** 5-agent local audit suite (Architecture, Security, Testing, KDocs, Refactor) powered by Gemini API, featuring exponential backoff with jitter and mock fallbacks for free-tier rate limits.

---

## 1. Mandatory Technological Foundations

* **Primary Language:** Kotlin (targeting Kotlin/JS with IR compiler or Kotlin/Wasm).
* **Web UI Framework:** [Kobweb](https://kobweb.varabyte.com/) (built on Jetpack Compose for Web / Compose HTML).
* **Component & Design System:** Silk UI (Kobweb's design system supporting Color Modes and responsive Breakpoints).
* **Content Engine:** Kobweb Markdown integration (`.md` files processed into static web pages and blog articles).
* **Styling & Theming:** Silk `CssStyle`, `ColorMode` (`LIGHT` / `DARK`), and responsive modifiers (`Breakpoint`).
* **Hosting & Delivery:** Firebase Hosting (Spark Free Tier) via Static Site Generation (`kobweb export`).
* **Concurrency:** Kotlin Coroutines (`kotlinx.coroutines`) for async client-side operations.

---

## 2. Software Architecture: Clean Web Architecture

For a portfolio, showcase, and blog web application, we implement **Clean Web Architecture** separating concerns between routing, layout, sections, widgets, domain models, and content sources:

```text
devsusana-portfolio/
├── AGENTS.md
├── firebase.json                          # Firebase Hosting configuration
├── site/
│   ├── build.gradle.kts                   # Kobweb & Kotlin/JS dependencies
│   └── src/jsMain/
│       ├── kotlin/com/devsusana/portfolio/
│       │   ├── components/                # Presentation: Reusable Composables
│       │   │   ├── layouts/               # High-level layouts (Scaffold equivalent)
│       │   │   │   └── PageLayout.kt      # Header + Nav + Content + Footer + ColorMode
│       │   │   ├── sections/              # Major page sections
│       │   │   │   ├── HeroSection.kt     # Profile intro & role
│       │   │   │   ├── ProjectsSection.kt # Android showcase (HomeTutorPro, etc.)
│       │   │   │   ├── ExperienceSection.kt # Career timeline & skills
│       │   │   │   └── BlogSection.kt     # Recent blog posts feed
│       │   │   └── widgets/               # Granular UI atoms & molecules
│       │   │       ├── ProjectCard.kt
│       │   │       ├── BlogPostCard.kt
│       │   │       ├── TechBadge.kt
│       │   │       ├── SocialLinks.kt
│       │   │       └── ThemeToggle.kt
│       │   │
│       │   ├── models/                    # Domain Layer: Data structures
│       │   │   ├── Project.kt             # Project showcase entity
│       │   │   ├── BlogPostMetadata.kt    # Post title, slug, date, tags, readTime
│       │   │   ├── Experience.kt          # Professional background item
│       │   │   └── SkillCategory.kt       # Tech stack tags
│       │   │
│       │   ├── data/                      # Data Layer: Content providers
│       │   │   ├── LocalProjectsData.kt   # App details, screenshots, links
│       │   │   └── ExperienceData.kt      # Career milestones & achievements
│       │   │
│       │   ├── pages/                     # Routing Layer: File-based routes (@Page)
│       │   │   ├── Index.kt               # Route "/" (Home / Portfolio)
│       │   │   ├── projects/
│       │   │   │   └── Index.kt           # Route "/projects" (Detailed showcase)
│       │   │   └── blog/
│       │   │       ├── Index.kt           # Route "/blog" (Blog feed & filter)
│       │   │       └── [slug].kt          # Dynamic or template route for articles
│       │   │
│       │   └── styles/                    # Design System & Theme
│       │       ├── Theme.kt               # Color palette & Silk theme overrides
│       │       └── MarkdownStyles.kt      # Typography for prose & code blocks
│       │
│       └── resources/                     # Public static assets & markdown
│           ├── public/
│           │   ├── images/                # Screenshots, profile photo, logos
│           │   ├── icons/                 # SVG icons
│           │   └── favicon.ico
│           └── markdown/                  # Raw markdown blog articles
│               └── posts/
│                   ├── 2026-10-hometutorpro-architecture.md
│                   └── 2026-10-agentic-coding-journey.md
└── agents_web/                            # Local AI audit agents and developer skills
    ├── config.py                          # Gemini API configuration & retry logic
    └── skills/                            # Productive development tools & checkers
        ├── blog_scaffolder.py             # Generates new blog post templates
        ├── web_seo_auditor.py             # Checks OpenGraph tags, semantic tags, titles
        ├── responsive_layout_checker.py   # Audits Breakpoint & responsive modifier usage
        ├── firebase_deploy_checker.py     # Validates build output before Firebase deploy
        └── web_agent_orchestrator.py      # Runs end-to-end local audits
```

---

## 3. Strict Naming Conventions and Code Style

* **Language:** All Kotlin code, identifiers, comments, and KDocs must be in **English**.
* **Case Conventions:**
  * **`camelCase`:** For variables, functions, and parameters (e.g., `isMenuOpen`, `renderPostCard()`).
  * **`PascalCase`:** For `@Composable` functions, classes, interfaces, objects, and file names (e.g., `ProjectCard`, `BlogPostMetadata`).
  * **`SCREAMING_SNAKE_CASE`:** For top-level constants and color hex values (e.g., `MAX_CONTENT_WIDTH`).
* **SOLID & Clean Code:**
  * Keep Composables small, focused, and single-purpose.
  * Separate business data from UI presentation.
  * Extract repeated UI fragments into reusable widgets.
* **KDoc Documentation:** All public composables, models, and utility functions must have clear KDocs explaining parameters and intent.

---

## 4. UI Components with Jetpack Compose for Web (Kobweb & Silk)

### Semantic HTML over Generic Containers
Unlike mobile Android where everything is a `Box` or `Column`, the web requires **semantic HTML** for SEO, screen readers, and accessibility:
* Use `H1`, `H2`, `H3` for hierarchical headings. Every page MUST have exactly one `H1`.
* Use `P` or `SpanText` for text content.
* Use `A` or `Link` for hyperlinked navigation.
* Use `Nav`, `Main`, `Footer`, `Article`, `Section` semantic wrappers where appropriate.
* Use `Img` with a descriptive, non-empty `alt` attribute at all times.

### Responsive Design with Silk Breakpoints
Websites must adapt smoothly from mobile (360px) to ultra-wide displays (1440px+):
* Kobweb provides breakpoints: `Breakpoint.ZERO`, `Breakpoint.SM`, `Breakpoint.MD`, `Breakpoint.LG`, `Breakpoint.XL`.
* Use `rememberBreakpoint()` to conditionally alter layout structure (e.g., switching a `Row` to a `Column` on mobile screens).
* Use responsive modifiers: `Modifier.fontSize(base = 1.cssRem, md = 1.25.cssRem)`.
* Avoid hardcoding fixed pixel widths (e.g., avoid `width(800.px)`); prefer `maxWidth(800.px).fillMaxWidth()`.

### Page Layout Pattern (`Scaffold` equivalent)
Every page composable (`@Page`) must wrap its content inside the global `PageLayout`:
```kotlin
@Page
@Composable
fun HomePage() {
    PageLayout(title = "Susana Córdoba | Android & Agentic Developer") {
        HeroSection()
        ProjectsSection()
        BlogSection()
    }
}
```

### Color Mode (Dark / Light Theme)
* Support both Dark and Light modes using Kobweb's `ColorMode.current`.
* Define color tokens in `Theme.kt` using `ColorMode.select(...)` so elements adapt seamlessly.

### Card, List & Layout Guardrails (Mandatory)
* **Never use Kobweb `Box` as a CSS Grid container:** Kobweb's `Box` forces its children onto `grid-column: 1; grid-row: 1`, which causes cards to overlap. Use `org.jetbrains.compose.web.dom.Div` for multi-column CSS Grids, and `Column` / `Row` for linear lists.
* **Contain horizontal scroll strips inside Flex cards:** Any `Row` with `flex-wrap: nowrap; overflow-x: auto;` inside a `Column` or card `Box` MUST have `min-width: 0` on the parent `Column`/`Box`, `overflow: hidden` on the outer card `Box`, and `max-width: 100%; min-width: 0` on the scrolling `Row` (otherwise Flexbox `min-width: auto` pushes the card past its right border).
* **Section & Card Structure:**
  * **Home section order (`Index.kt`):** `HeroSection` -> `ProjectsSection` (`01 /`) -> `AgenticJourneySection` (`02 /`) -> `BlogSection` (`03 /`) -> `ExperienceSection` (`04 /`).
  * **`ProjectsSection` (`01 /`):** Keep the banner height capped (`max-height: 240px; object-fit: cover`) and all screenshots in a compact horizontal scroll strip (`flex-wrap: nowrap; overflow-x: auto`) rather than multi-row wrapping.
  * **`AgenticJourneySection` (`02 /`):** Render stages as a clean full-width vertical list with `borderBottom` dividers inside the pipeline container (not boxed grid cards).
  * **`BlogSection` (`03 /`):** Render all articles as full-width horizontal cards in a vertical `Column` so titles, tags, dates, and `Read ->` / `Leer ->` links align consistently; highlight only the latest post with a subtle `borderTop(2.px, LineStyle.Solid, SitePalette.primaryAction(colorMode))` accent.

---

## 5. Blog & Content Strategy (Markdown)

* **Articles Location:** Place blog articles in `src/jsMain/resources/markdown/posts/`.
* **Frontmatter Metadata:** Every article must include YAML frontmatter:
  ```yaml
  ---
  title: "Building HomeTutorPro: How I Learned Agentic Programming"
  date: "2026-10-05"
  author: "Susana Córdoba"
  description: "A deep dive into building an Android app with multi-agent orchestration and Gemini."
  tags: ["Android", "Agentic Coding", "Kotlin", "Gemini"]
  slug: "building-hometutorpro-agentic-programming"
  image: "/images/posts/hometutorpro-cover.png"
  ---
  ```
* **Content Pillars:**
  1. **Android Development & Architecture:** Clean Architecture, Jetpack Compose, MVVM/MVI, testing.
  2. **Agentic Programming & AI:** Lessons learned building multi-agent workflows, prompt design, automated auditing with Gemini.
  3. **Case Study (HomeTutorPro):** Real-world challenges, trade-offs, solutions.

---

## 6. Development & Build Processes

* **Local Development Server:**
  ```bash
  ./gradlew kobwebRun
  ```
  Provides hot-reloading in the browser at `http://localhost:8080`.
* **Static Export Build:**
  ```bash
  ./gradlew kobwebExport
  ```
  Compiles the site and generates static HTML, CSS, and JS into `.kobweb/site`.
* **Build Verification:** Always execute `./gradlew kobwebExport` after significant UI or structure changes to catch compilation or routing errors.

---

## 7. Firebase Hosting Deployment

* **Configuration:** `firebase.json` serves static files from `"public": "public"` (with `cleanUrls: true` and `Cache-Control: no-cache, no-store, must-revalidate`).
* **Mandatory Flatten Step Before Deploy:** `./gradlew kobwebExport` exports in fullstack layout (`site/.kobweb/site/{pages,resources,system}`). Before deploying, flatten the exported files into `public/` so `index.html`, `posts/`, `images/`, `site.js`, and `site.js.map` sit directly at the root of `public/`:
  ```bash
  rm -rf public/*
  cp -R site/.kobweb/site/pages/* public/
  cp -R site/.kobweb/site/resources/* public/
  cp site/.kobweb/site/system/site.js site/.kobweb/site/system/site.js.map public/
  ```
  Always verify `public/index.html` exists before running the deploy command (otherwise Firebase Hosting will serve a 404).
* **Deploy Command:**
  ```bash
  firebase deploy --only hosting
  ```

---

## 8. Local Verification via Web Agents and Skills (`agents_web/`)

Mirroring the local audit pipeline used in `HomeTutorPro`, this project includes diagnostic tools in `agents_web/`:

### Prerequisites
* Python 3.10+
* Export `GEMINI_API_KEY`:
  ```bash
  export GEMINI_API_KEY="your-gemini-api-key"
  ```

### Available Skills
1. **Blog Scaffolder (`agents_web/skills/blog_scaffolder.py`):**
   Generates a new, fully structured Markdown post template with metadata headers and suggested sections.
   ```bash
   python3 agents_web/skills/blog_scaffolder.py --title "My Next Article" --tags "Android,AI"
   ```

2. **SEO & Metadata Auditor (`agents_web/skills/web_seo_auditor.py`):**
   Scans Kotlin pages and Markdown posts to ensure proper `H1` hierarchy, image `alt` tags, page titles, and OpenGraph sharing tags.
   ```bash
   python3 agents_web/skills/web_seo_auditor.py
   ```

3. **Responsive Layout Checker (`agents_web/skills/responsive_layout_checker.py`):**
   Detects fixed pixel widths and missing breakpoint adaptations in Kobweb composables.
   ```bash
   python3 agents_web/skills/responsive_layout_checker.py
   ```

4. **Firebase Pre-Deploy Checker (`agents_web/skills/firebase_deploy_checker.py`):**
   Validates `.kobweb/site` static export existence, checks for broken links, and verifies that no secrets or API keys are bundled.
   ```bash
   python3 agents_web/skills/firebase_deploy_checker.py
   ```

5. **Full Web Orchestrator (`agents_web/skills/web_agent_orchestrator.py`):**
   Runs all checks sequentially with rate-limit pauses (35s) for the free Gemini API tier.
   ```bash
   python3 agents_web/skills/web_agent_orchestrator.py
   ```

---

## 9. Autonomous Spec-Driven Agentic Loop (`agents_web/`, `.agents/`, `specs/`)

Mirroring `HomeTutorPro/agents_dev`, this project includes a model-agnostic Spec-Driven Development engine supporting interactive planning (`plan`), surgical ReAct implementation with Kobweb self-healing and independent `BlindReviewer` verification (`run`), worktree orchestration (`orchestrate`), parallel `swarm`, and an MCP stdio server (`agents_web/mcp_server.py`).

* **Roles & Discovery Skill:** `.agents/roles/builder.md`, `.agents/roles/reviewer.md`, and `.agents/skills/discovery/SKILL.md`.
* **Specs Contract Template:** `specs/_TEMPLATE.md`.
* **Developer Setup & CLI Commands:** See [agents_web/README.md](agents_web/README.md).

```bash
python3 -m agents_web plan "Add reading time badge to BlogPostCard"
python3 -m agents_web run --spec specs/reading_time_badge.md
python3 -m agents_web review
python3 agents_web/evals/eval_harness.py
python3 -m unittest discover -s agents_web/tests
```
