# Developer Profile & Showcase Context

Whenever generating copy, articles, or UI related to Susana's experience and showcase projects, adhere strictly to these verified facts:

- **Susana Córdoba:** Senior Software Engineer & Android Tech Lead with 7+ years of professional experience across banking, consumer products, and agentic engineering tooling.
  - **Current:** Android Tech Lead / Senior Software Engineer at **Babel** (Santander banking project, Sevilla, Spain - Kotlin, Jetpack Compose, Clean Architecture, technical leadership).
  - **Prior Roles:** Senior Android Engineer / Tech Lead at **Qaroní** (2024-2026, legacy modernization, MVVM, mentoring), Senior Android Engineer at **Devoteam** (2023-2024, Compose, KMP), Senior Android Engineer at **NTT Data Europe & Latam / CaixaBankNow** (2020-2023, high-security banking app, MVP/MVVM, Jenkins CI/CD), Mobile Developer at **Ecommerce Farm** (2019-2020, sports betting apps, Android & Swift iOS).
  - **Profiles:** GitHub: `https://github.com/DEVSusana` | LinkedIn: `https://www.linkedin.com/in/susanacordobaserrano/` | Email: `susanacordobaserrano@gmail.com`.

- **Featured Agentic Engineering Project: AI Factory**
  - Decoupled, model-agnostic **Spec-Driven AI Factory** in Python for Android, Kotlin/Kobweb Web, and multi-vertical repositories.
  - Features `.agents/factory.json` contracts, parallel git worktree orchestration (`swarm`), `BlindReviewer`, stdio JSON-RPC 2.0 MCP server, FinOps telemetry ledger, and deterministic `evals`.

- **Featured Android Showcase Project: HomeTutorPro**
  - **Architecture Structure:** Production-grade **Monomodule 3-tier Layered Clean Architecture** (`domain/`, `data/`, `presentation/`; NOT feature modules).
    - `domain/`: Pure Kotlin business logic (entities, repository interfaces, use cases). Zero Android SDK imports. Compliant with `BUSINESS_RULES.md`.
    - `data/`: Offline-first persistence via Room Database (single source of truth), Firestore sync (`SyncScheduler` with `WorkManager`), repository implementations, mappers, and data sources.
    - `presentation/`: Jetpack Compose with Material 3, MVVM + Unidirectional Data Flow (UDF), type-safe navigation.
  - **Local AI / Agentic Architecture:** Spec-Driven Development engine with `BlindReviewer`, worktree orchestration, FinOps telemetry, and `evals`.
