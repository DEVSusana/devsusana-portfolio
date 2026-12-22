package com.devsusana.portfolio.data

import com.devsusana.portfolio.models.Project

/**
 * Local catalog of showcased projects.
 */
object LocalProjectsData {
    val homeTutorPro = Project(
        id = "hometutorpro",
        title = "HomeTutorPro",
        subtitle = "Offline-First Android App for Private In-Home Tutors",
        description = "Android application built with Kotlin, Jetpack Compose, and 3-tier Clean Architecture to handle scheduling, billing, and student tracking without network dependency.",
        longDescription = """
            HomeTutorPro solves daily operational friction for tutors traveling between student homes:
            multi-tier hourly rates, offline attendance logging in low-connectivity areas, and route access.
            Structured with strict layer isolation (pure Kotlin domain, Room offline-first data, Compose UDF presentation)
            and verified by a 5-agent local audit pipeline.
        """.trimIndent(),
        iconPath = "/images/hometutor/ic_app_icon.png",
        bannerPath = "/images/hometutor/feature_graphic.png",
        screenshots = listOf(
            "/images/hometutor/play_store/01_dashboard.jpg",
            "/images/hometutor/play_store/03_sue_ia.jpg",
            "/images/hometutor/play_store/04_widget.jpg",
            "/images/hometutor/play_store/05_alumnos.jpg",
            "/images/hometutor/play_store/06_perfil_gps.jpg",
            "/images/hometutor/play_store/08_finanzas_cobros.jpg",
            "/images/hometutor/play_store/07_horario_vertical.jpg",
            "/images/hometutor/play_store/landscape_01_horario_panoramico.jpg"
        ),
        tags = listOf(
            "Kotlin",
            "Jetpack Compose",
            "Clean Architecture",
            "Coroutines & Flow",
            "Hilt",
            "Room DB",
            "Offline-First",
            "Agentic AI Audit"
        ),
        githubUrl = "https://github.com/DEVSusana/HomeTutorPro",
        playStoreUrl = null,
        isFeatured = true,
        architectureHighlights = listOf(
            "Layered Clean Architecture: Strict separation of concerns across Domain (pure Kotlin), Data, and Presentation with MVVM and UDF.",
            "Offline-First Design: Room database as the single source of truth with background synchronization.",
            "Type-Safe Navigation: Sealed hierarchy for type-safe route destinations across Compose screens.",
            "Agentic AI Verification: Local Gemini-powered audit orchestrator checking architecture rules, KDocs, security, and test skeletons."
        ),
        keyFeatures = listOf(
            "Student Profiles: Complete records with contact info, subjects, hourly rates, and notes.",
            "Dynamic Schedule: Daily and weekly agenda optimized for traveling tutors.",
            "Integrated Maps: Direct navigation to student addresses via Google Maps intents.",
            "Finance & Attendance: Lesson tracking, rates, payment status, and pending balances.",
            "Direct Communication: One-tap shortcuts for WhatsApp messaging and email.",
            "Resource Management: PDF and document organization organized per student."
        )
    )

    val aiFactory = Project(
        id = "ai-factory",
        title = "AI Factory",
        subtitle = "Decoupled, Model-Agnostic Spec-Driven AI Engineering Platform",
        description = "Python CLI and MCP server for Spec-Driven Development across Android, Kotlin/Kobweb Web, and multi-vertical repositories with parallel git worktrees, blind PR reviews, deterministic evals, and FinOps cost tracking.",
        longDescription = """
            AI Factory decouples agentic engineering workflows from any single IDE or LLM provider.
            Each repository defines a lightweight .agents/factory.json contract with build/test commands
            and Just-in-Time rules, enabling isolated worktree execution, automated GitHub PR reviews,
            deterministic BlindReviewer evals, and strict FinOps budget caps.
        """.trimIndent(),
        iconPath = "",
        bannerPath = "",
        screenshots = emptyList(),
        tags = listOf(
            "Python",
            "Spec-Driven Development",
            "MCP (JSON-RPC)",
            "Git Worktrees",
            "Deterministic Evals",
            "FinOps Telemetry",
            "GitHub Actions"
        ),
        githubUrl = "https://github.com/DEVSusana",
        playStoreUrl = null,
        isFeatured = true,
        architectureHighlights = listOf(
            "Repository Contract (.agents/factory.json): Decouples stack rules, personas, and deterministic build/test gates from the orchestrator.",
            "Parallel Swarm Orchestration: Executes disjoint specs concurrently in isolated git worktrees with file-scope overlap protection.",
            "Stdio JSON-RPC 2.0 MCP Server: Exposes repository rules, preflight dry-runs, and audit tools directly to IDE agents.",
            "FinOps & Deterministic Evals: Tracks per-run token cost in a JSONL ledger and validates reviewer accuracy before spending on LLM calls."
        ),
        keyFeatures = listOf(
            "Zero-cost dry-run preflight inspecting JIT rules, scope, and token budgets.",
            "Automated CI Pull Request reviews via GitHub Actions.",
            "Interactive spec interview and blueprint decomposition into disjoint specs.",
            "Environment doctor and automated cleanup for orphaned git worktrees."
        )
    )

    val allProjects: List<Project> = listOf(homeTutorPro, aiFactory)
}
