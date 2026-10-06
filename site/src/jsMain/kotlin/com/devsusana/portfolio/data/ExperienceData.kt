package com.devsusana.portfolio.data

import com.devsusana.portfolio.models.Experience

/**
 * Career timeline and technical expertise data.
 */
object ExperienceData {
    val careerSummary = """
        Senior Android Engineer and Tech Lead with 7+ years of experience building and maintaining
        production mobile systems in demanding environments like banking and high-scale consumer products.
        Specialized in Kotlin, Jetpack Compose, modular architectures, and legacy system recovery.
        Pioneering practical Agentic Programming workflows that integrate AI agents directly into
        daily mobile development to boost code quality, consistency, and automated architectural audits.
    """.trimIndent()

    val skillsList = listOf(
        "Android SDK & Kotlin",
        "Jetpack Compose & Material 3",
        "Clean Architecture & MVVM/MVI",
        "Kotlin Coroutines & Flow",
        "Dependency Injection (Hilt & Koin)",
        "Room Database & Offline-First",
        "Agentic AI Development (Gemini API)",
        "Modularization & Architecture Governance",
        "Legacy Codebase Modernization",
        "Unit & Instrumented Testing (JUnit, MockK, Turbine)",
        "CI/CD with GitHub Actions & Fastlane",
        "Firebase (Auth, Firestore, Cloud Functions, Hosting)"
    )

    val milestones = listOf(
        Experience(
            role = "Senior Android Engineer & Tech Lead",
            company = "Enterprise & Banking Ecosystems",
            period = "2018 - Present (7+ Years)",
            summary = "Leading architectural decisions, legacy migration to modern Kotlin/Compose, and building resilient mobile applications.",
            highlights = listOf(
                "Spearheaded modernization of legacy codebases into modular Clean Architecture with Jetpack Compose.",
                "Designed offline-first local data persistence pipelines ensuring zero data loss in unstable network conditions.",
                "Established automated code quality standards and engineering guidelines across mobile teams.",
                "Mentored mid and junior engineers in asynchronous programming, coroutines, and reactive state management."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Coroutines", "Hilt", "Room", "Clean Arch")
        ),
        Experience(
            role = "Agentic Programming Pioneer",
            company = "HomeTutorPro & Independent Research",
            period = "2024 - Present",
            summary = "Developing custom multi-agent orchestration tools that automate architectural audits, security checks, and test scaffolding.",
            highlights = listOf(
                "Engineered a local 5-agent audit orchestrator powered by Gemini models to validate Android code against strict architectural rules.",
                "Implemented resilient rate-limit handling with exponential backoff and test mocks for free-tier LLM integrations.",
                "Automated repetitive engineering tasks: KDoc autocompletion, Hilt module injection verification, and JUnit test generation."
            ),
            technologies = listOf("Gemini API", "Python", "Multi-Agent Systems", "Prompt Engineering", "CI Automation")
        )
    )
}
