package com.devsusana.portfolio.data

import com.devsusana.portfolio.models.Experience

/**
 * Career timeline and technical expertise data.
 */
object ExperienceData {
    val careerSummary = """
        Senior Software Engineer and Android Tech Lead with 7+ years of experience building,
        modernizing, and scaling production software in banking (Santander, CaixaBankNow) and
        consumer products. Focused on the Kotlin ecosystem (Mobile, KMP, Web), clean architecture,
        legacy recovery, and spec-driven AI engineering workflows.
    """.trimIndent()

    val skillsList = listOf(
        "Kotlin (Android, KMP & Web)",
        "Software & Clean Architecture",
        "Technical Leadership",
        "Jetpack Compose & Material 3",
        "Legacy System Modernization",
        "Python & MCP Servers",
        "Agentic AI Workflows & Evals",
        "Kotlin/JS & Kobweb Web",
        "Room DB & Offline-First",
        "Unit & Instrumented Testing",
        "CI/CD (Jenkins, GitHub Actions)",
        "iOS (Swift)",
        "Firebase (Auth, Firestore, Hosting)"
    )

    val milestones = listOf(
        Experience(
            role = "Android Tech Lead | Senior Software Engineer",
            company = "Babel (Santander · Sevilla, España)",
            period = "2026 - Present",
            summary = "Android Tech Lead on a large-scale banking project for Santander, driving technical direction, architecture quality, and delivery reliability.",
            highlights = listOf(
                "Lead technical and architectural decisions for Android applications built with Kotlin, Jetpack Compose, and Clean Architecture.",
                "Define engineering standards, guide code reviews, and mentor developers to maintain high code quality and long-term maintainability.",
                "Collaborate closely with product, backend, QA, and design teams to align technical solutions with business goals and optimize app performance.",
                "Promote automated testing, CI/CD best practices, and modern engineering workflows in a high-demand banking environment."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "Tech Leadership", "Banking Apps", "CI/CD")
        ),
        Experience(
            role = "Senior Android Engineer / Tech Lead",
            company = "Qaroní (Jerez de la Frontera, España)",
            period = "2024 - 2026",
            summary = "Technical leadership in complex Android applications, architectural decision-making, and legacy modernization.",
            highlights = listOf(
                "Technical leadership in complex Android applications and architectural decision-making.",
                "Recovery and stabilization of legacy projects through progressive refactoring and structural improvements.",
                "Implementation of Clean Architecture, MVVM, and state management in production systems.",
                "Mentoring junior and mid-level developers, improving code quality and review practices.",
                "Development of new features using Kotlin and Jetpack Compose in live products."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "MVVM", "Legacy Recovery", "Mentoring")
        ),
        Experience(
            role = "Senior Android Engineer",
            company = "Devoteam (Jerez de la Frontera, España)",
            period = "2023 - 2024",
            summary = "Native Android and Kotlin Multiplatform development across client and strategic product initiatives.",
            highlights = listOf(
                "Native Android development using Kotlin and Java across product and client projects.",
                "Implementation of Jetpack Compose and Kotlin Multiplatform in production apps.",
                "Application of Clean Architecture and modern reactive patterns in complex codebases.",
                "Work in agile, cross-functional teams delivering real-world mobile products."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "KMP", "Clean Architecture", "Java")
        ),
        Experience(
            role = "Senior Android Engineer",
            company = "NTT Data Europe & Latam (CaixaBankNow)",
            period = "2020 - 2023",
            summary = "Development and maintenance of large-scale banking mobile application (CaixaBankNow).",
            highlights = listOf(
                "Development and maintenance of large-scale banking mobile application (CaixaBankNow).",
                "Implementation of MVP, MVVM, and Clean Architecture in complex legacy systems.",
                "Integration with CI/CD pipelines using Jenkins, GitHub, and AppCenter.",
                "Technical mentoring of junior developers and stabilization of critical banking flows."
            ),
            technologies = listOf("Kotlin", "Java", "Banking Apps", "Clean Architecture", "CI/CD", "Jenkins")
        ),
        Experience(
            role = "Mobile Developer (Android / iOS)",
            company = "Ecommerce Farm (Jerez de la Frontera, España)",
            period = "2019 - 2020",
            summary = "Development and maintenance of real-time sports betting applications for Android and iOS.",
            highlights = listOf(
                "Development and maintenance of a sports betting application for Android and iOS.",
                "Android stack: MVVM, Retrofit, Firebase, RxJava, real-time features.",
                "iOS development using Swift with MVC/MVVM patterns."
            ),
            technologies = listOf("Kotlin", "Swift", "Android", "iOS", "Firebase", "RxJava")
        ),
        Experience(
            role = "Agentic Programming Pioneer & Creator",
            company = "HomeTutorPro & Independent Research",
            period = "2024 - Present",
            summary = "Designing autonomous AI audit suites, local Gemini orchestrators, and on-device Edge AI workflows.",
            highlights = listOf(
                "Engineered a local 5-agent audit orchestrator powered by Gemini models to validate Android code against strict architectural rules.",
                "Implemented resilient rate-limit handling with exponential backoff and test mocks for free-tier LLM integrations.",
                "Automated repetitive engineering tasks: KDoc autocompletion, Hilt module injection verification, and JUnit test generation."
            ),
            technologies = listOf("Gemini API", "Python", "Multi-Agent Systems", "Prompt Engineering", "CI Automation")
        )
    )
}
