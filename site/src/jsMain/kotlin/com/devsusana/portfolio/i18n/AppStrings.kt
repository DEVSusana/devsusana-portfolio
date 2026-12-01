package com.devsusana.portfolio.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

data class MilestoneStrings(
    val role: String,
    val company: String,
    val period: String,
    val summary: String,
    val highlights: List<String>,
    val technologies: List<String>
)

data class AgentPipelineStage(
    val name: String,
    val input: String,
    val validates: String,
    val isSecurity: Boolean = false,
    val isVerification: Boolean = false
)

data class BlogPostStrings(
    val title: String,
    val description: String,
    val date: String,
    val readingTime: String,
    val tags: List<String>,
    val slug: String = ""
)

data class AppStrings(
    // Global & Nav
    val navRole: String,
    val navHome: String,
    val navHomeTutorPro: String,
    val navAgentic: String,
    val navExperience: String,
    val navBlog: String,
    val languageToggleLabel: String,
    val languageToggleTooltip: String,

    // Hero Section
    val heroTitle: String,
    val heroTagline: String,
    val heroLocation: String,
    val heroSubtitle: String,
    val heroCtaHomeTutor: String,
    val heroCtaAgentic: String,

    // HomeTutorPro Case Study
    val htpEyebrow: String,
    val htpSubtitle: String,
    val htpDescription: String,
    val htpWhyTitle: String,
    val htpWhyText: String,
    val htpArchitecturePillarsTitle: String,
    val htpArchitectureHighlights: List<String>,
    val htpKeyFeaturesTitle: String,
    val htpKeyFeatures: List<String>,
    val htpScreenshotsTitle: String,
    val htpScreenshots: List<Pair<String, String>>,
    val htpCtaGithub: String,

    // Agentic Pipeline Section
    val agenticEyebrow: String,
    val agenticTitle: String,
    val agenticSubtitle: String,
    val agenticPipelineTitle: String,
    val agenticStages: List<AgentPipelineStage>,
    val agenticSnippetTitle: String,
    val agenticPhilosophyTitle: String,
    val agenticPhilosophyText: String,
    val agenticBlogLink: String,
    val agenticBlogSlug: String,

    // Experience Section
    val expEyebrow: String,
    val expTitle: String,
    val expCapabilitiesTitle: String,
    val expMilestones: List<MilestoneStrings>,

    // Blog Section
    val blogEyebrow: String,
    val blogTitle: String,
    val blogSubtitle: String,
    val blogReadArticle: String,
    val blogPosts: List<BlogPostStrings>,

    // Footer
    val footerCopyright: String
)

val EnglishStrings = AppStrings(
    navRole = "Android Engineer & Tech Lead",
    navHome = "Home",
    navHomeTutorPro = "HomeTutorPro",
    navAgentic = "Scripts & CI",
    navExperience = "Experience",
    navBlog = "Blog",
    languageToggleLabel = "ES",
    languageToggleTooltip = "Cambiar a Español",

    heroTitle = "Susana Córdoba",
    heroTagline = "Senior Android Engineer & Tech Lead · Babel",
    heroLocation = "Sevilla / Jerez de la Frontera / Remote · Spain",
    heroSubtitle = "I've spent 7+ years building Android apps (currently at Babel, previously at NTT Data and Qaroní). I work mostly with Kotlin and Jetpack Compose, cleaning up legacy codebases, keeping domain logic away from the Android SDK, and automating repetitive code checks.",
    heroCtaHomeTutor = "See HomeTutorPro",
    heroCtaAgentic = "How I use AI in CI",

    htpEyebrow = "Project · Android",
    htpSubtitle = "Offline-First App for Private Tutors",
    htpDescription = "An Android app written in Kotlin and Jetpack Compose to manage schedules, student rates, and pending payments without needing an internet connection.",
    htpWhyTitle = "Why I built it",
    htpWhyText = "A tutor going from house to house needs to log lessons in basements or rural areas with no signal, handle different hourly rates per student, and see who still owes money. I wanted an app that actually works offline first, with the whole domain layer written in pure Kotlin.",
    htpArchitecturePillarsTitle = "How it's structured",
    htpArchitectureHighlights = listOf(
        "Three layers: pure Kotlin domain/ (no Android imports), data/ with Room and WorkManager, and presentation/ in Compose + MVVM.",
        "Room is the Single Source of Truth; Firestore syncs in the background when there is connectivity.",
        "Type-safe navigation in Compose using sealed routes instead of raw string concatenation.",
        "A set of 5 Python scripts using Gemini that check every diff against AGENTS.md before pushing."
    ),
    htpKeyFeaturesTitle = "What it does",
    htpKeyFeatures = listOf(
        "Student profiles with subjects, hourly rates, and lesson notes.",
        "Recurring schedules calculated in memory with delta exceptions so SQLite stays small.",
        "Direct Google Maps shortcuts to open the student's address.",
        "Attendance tracking, payment history, and unpaid balance totals.",
        "Quick WhatsApp and email actions per student.",
        "Shared PDFs and study files organized by student."
    ),
    htpScreenshotsTitle = "App screenshots",
    htpScreenshots = listOf(
        "/images/hometutor/play_store/01_dashboard.jpg" to "Dashboard",
        "/images/hometutor/play_store/03_sue_ia.jpg" to "Sue IA Assistant",
        "/images/hometutor/play_store/04_widget.jpg" to "Glance Widget",
        "/images/hometutor/play_store/05_alumnos.jpg" to "Student List",
        "/images/hometutor/play_store/06_perfil_gps.jpg" to "Profile & GPS",
        "/images/hometutor/play_store/08_finanzas_cobros.jpg" to "Billing & Balances",
        "/images/hometutor/play_store/07_horario_vertical.jpg" to "Daily Schedule",
        "/images/hometutor/play_store/landscape_01_horario_panoramico.jpg" to "Weekly Schedule (Landscape)"
    ),
    htpCtaGithub = "Source on GitHub ->",

    agenticEyebrow = "Automation · agents_dev/",
    agenticTitle = "5 review scripts I run before pushing",
    agenticSubtitle = "Instead of catching the same architectural slips in PRs, I wrote 5 small Python scripts that inspect each Git diff against AGENTS.md. Gradle and JUnit still have the final say.",
    agenticPipelineTitle = "git diff -> AGENTS.md -> Gradle & JUnit",
    agenticStages = listOf(
        AgentPipelineStage(
            name = "Architecture Auditor",
            input = "git diff + AGENTS.md",
            validates = "Flags Android SDK imports leaking into domain/, mutable state exposed from ViewModels, or raw string navigation routes."
        ),
        AgentPipelineStage(
            name = "Security Scanner",
            input = "git diff + OWASP checks",
            validates = "Looks for hardcoded keys, unvalidated intents, missing permission checks, or unsafe Room/Firestore queries.",
            isSecurity = true
        ),
        AgentPipelineStage(
            name = "Test Scaffolder",
            input = "domain/ & viewmodels/ diff",
            validates = "Drafts JUnit 5 + MockK test skeletons whenever a new use case or ViewModel is added.",
            isVerification = true
        ),
        AgentPipelineStage(
            name = "KDoc Specialist",
            input = "public APIs & composables",
            validates = "Lists public classes, use cases, or Screen/Content composables missing KDoc comments."
        ),
        AgentPipelineStage(
            name = "Refactor Assistant",
            input = "line counts + AST",
            validates = "Warns when a file grows past 300 lines, a function past 60, or a when-block gets too big to read."
        )
    ),
    agenticSnippetTitle = "agents_dev/orchestrator.py",
    agenticPhilosophyTitle = "The compiler and tests always win",
    agenticPhilosophyText = "The rules live in AGENTS.md right next to the code. If the Gemini free tier returns HTTP 429, the script backs off with jitter or falls back locally so I'm never blocked waiting on an API.",
    agenticBlogLink = "Read my notes on how this works ->",
    agenticBlogSlug = "building-home-tutor-pro",

    expEyebrow = "Work history",
    expTitle = "Experience",
    expCapabilitiesTitle = "Tools I use daily",
    expMilestones = listOf(
        MilestoneStrings(
            role = "Software Engineer Mobile II",
            company = "Babel (Sevilla, Spain)",
            period = "2026 - Present",
            summary = "",
            highlights = listOf(
                "Building native Android features in Kotlin and Jetpack Compose.",
                "Working with product and QA on app performance and release stability.",
                "Writing unit tests and reviewing PRs with the team."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "Testing", "Coroutines")
        ),
        MilestoneStrings(
            role = "Senior Android Engineer / Tech Lead",
            company = "Qaroní (Jerez de la Frontera, Spain)",
            period = "2024 - 2026",
            summary = "Led Android architecture decisions and stabilized older projects.",
            highlights = listOf(
                "Refactored legacy Android apps step by step without halting feature delivery.",
                "Moved XML screens to Jetpack Compose with MVVM and unidirectional state.",
                "Mentored junior and mid-level developers through code reviews."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "MVVM", "Legacy Recovery", "Mentoring")
        ),
        MilestoneStrings(
            role = "Senior Android Engineer",
            company = "Devoteam (Jerez de la Frontera, Spain)",
            period = "2023 - 2024",
            summary = "Native Android and Kotlin Multiplatform projects.",
            highlights = listOf(
                "Shipped production features in Kotlin, Java, Jetpack Compose, and KMP.",
                "Worked with Coroutines and Flow in multi-module codebases."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "KMP", "Clean Architecture", "Java")
        ),
        MilestoneStrings(
            role = "Senior Android Engineer",
            company = "NTT Data Europe & Latam (CaixaBankNow)",
            period = "2020 - 2023",
            summary = "Worked on the CaixaBankNow mobile banking app.",
            highlights = listOf(
                "Maintained and updated critical banking flows across MVP, MVVM, and Clean Architecture.",
                "Managed CI/CD builds with Jenkins, GitHub, and AppCenter.",
                "Helped onboard and mentor junior Android developers."
            ),
            technologies = listOf("Kotlin", "Java", "Banking Apps", "Clean Architecture", "CI/CD", "Jenkins")
        ),
        MilestoneStrings(
            role = "Mobile Developer (Android / iOS)",
            company = "Ecommerce Farm (Jerez de la Frontera, Spain)",
            period = "2019 - 2020",
            summary = "Real-time sports betting apps for Android and iOS.",
            highlights = listOf(
                "Built Android features using MVVM, Retrofit, Firebase, and RxJava.",
                "Worked on iOS modules in Swift (MVC/MVVM)."
            ),
            technologies = listOf("Kotlin", "Swift", "Android", "iOS", "Firebase", "RxJava")
        )
    ),

    blogEyebrow = "Writing",
    blogTitle = "Technical Notes",
    blogSubtitle = "Articles I've written about on-device LLMs, SQLite scheduling tricks, Android RAM limits, and automating code reviews.",
    blogReadArticle = "Read ->",
    blogPosts = listOf(
        BlogPostStrings(
            title = "Scaling Our Android Agentic Loop: Read-Only Subagents, Parallel Worktrees, MCP & When a Blind Reviewer Isn't Worth It",
            description = "How agents_dev/ evolved beyond a single ReAct loop: read-only subagents to keep context clean, parallel git worktrees with scope overlap checks, a local MCP server, deterministic evals, and why running Blind Reviewers on expensive models rarely pays off.",
            date = "2026-12-01",
            readingTime = "10 min read",
            tags = listOf("Android", "Agentic Coding", "Python", "Git Worktrees", "MCP", "Evals"),
            slug = "scaling-agentic-loop-subagents-swarm-evals"
        ),
        BlogPostStrings(
            title = "Infinite Recurring Schedules Without Database Bloat: The Delta-Exception Pattern in Android SQLite & Clean Architecture",
            description = "Why pre-generating calendar rows slows down SQLite, and how calculating recurrences in memory with delta exceptions keeps the database tiny.",
            date = "2026-11-18",
            readingTime = "10 min read",
            tags = listOf("Android", "Clean Architecture", "Room", "SQLite", "Algorithms", "Kotlin"),
            slug = "recurring-schedules-delta-exception-sqlite"
        ),
        BlogPostStrings(
            title = "Shift-Left Agentic Quality: CI Guardrails, Smart Token Optimization & Pre-Push Git Hooks",
            description = "How I cut prompt tokens by 85% and hooked local AI review scripts into pre-push Git hooks without hitting API rate limits.",
            date = "2026-11-09",
            readingTime = "9 min read",
            tags = listOf("CI/CD", "Shift-Left", "Git Hooks", "OWASP Mobile", "Clean Architecture"),
            slug = "shift-left-agentic-quality-ci-git-hooks"
        ),
        BlogPostStrings(
            title = "From Chatbots to Autonomous Agents: Building a Self-Healing ReAct Loop for Android Development",
            description = "Writing a small Python ReAct loop that patches files and re-runs Gradle until the build passes.",
            date = "2026-11-06",
            readingTime = "10 min read",
            tags = listOf("Android", "Agentic Coding", "Python", "Gradle", "Kotlin", "ReAct"),
            slug = "autonomous-agentic-loop-android-gradle"
        ),
        BlogPostStrings(
            title = "Operational Kill-Switches in Android: Firebase Remote Config with Clean Architecture, Glance Widgets & Edge AI",
            description = "Using Firebase Remote Config as an emergency off-switch for heavy features, Glance widgets, and local LLMs.",
            date = "2026-11-02",
            readingTime = "9 min read",
            tags = listOf("Android", "Firebase", "Clean Architecture", "Edge AI", "Glance Widget", "Kotlin"),
            slug = "operational-killswitches-remote-config-android"
        ),
        BlogPostStrings(
            title = "Building HomeTutorPro: Designing a 5-Agent Audit Suite for Android",
            description = "How I set up 5 review scripts for HomeTutorPro, handled HTTP 429 rate limits, and kept rules in AGENTS.md.",
            date = "2026-10-02",
            readingTime = "8 min read",
            tags = listOf("Android", "Agentic Coding", "Kotlin", "Gemini"),
            slug = "building-home-tutor-pro"
        ),
        BlogPostStrings(
            title = "On-Device AI & Local RAG in Android: Running Gemma with MediaPipe",
            description = "Running Gemma offline on Android with MediaPipe, INT4 quantization, and local RAG over Room.",
            date = "2026-09-28",
            readingTime = "10 min read",
            tags = listOf("Android", "On-Device AI", "Gemma", "MediaPipe", "Local RAG"),
            slug = "on-device-ai-local-rag-android"
        ),
        BlogPostStrings(
            title = "The Hybrid Pattern in Mobile AI: Deterministic Fast-Path (<5ms) vs LLM",
            description = "Why sending every user action to an LLM is slow on mobile, and how a deterministic fast-path solves simple intents in under 5ms.",
            date = "2026-09-15",
            readingTime = "7 min read",
            tags = listOf("Clean Architecture", "Kotlin", "Performance", "Edge AI"),
            slug = "hybrid-pattern-mobile-ai"
        ),
        BlogPostStrings(
            title = "RAM Engineering for Android 15-17: Running LLMs Without OOM Crashes",
            description = "Dealing with tight per-app RAM limits on Android 15–17, 16 KB page alignment, and unloading models when idle.",
            date = "2026-08-20",
            readingTime = "9 min read",
            tags = listOf("Android 15-17", "Memory Management", "NDK", "MediaPipe"),
            slug = "android-memory-engineering-llm"
        )
    ),

    footerCopyright = "© 2026 Susana Córdoba Serrano · Kotlin + Kobweb"
)

val SpanishStrings = AppStrings(
    navRole = "Android Engineer & Tech Lead",
    navHome = "Inicio",
    navHomeTutorPro = "HomeTutorPro",
    navAgentic = "Scripts y CI",
    navExperience = "Experiencia",
    navBlog = "Blog",
    languageToggleLabel = "EN",
    languageToggleTooltip = "Switch to English",

    heroTitle = "Susana Córdoba",
    heroTagline = "Senior Android Engineer & Tech Lead · Babel",
    heroLocation = "Sevilla / Jerez de la Frontera / Remoto · España",
    heroSubtitle = "Llevo más de 7 años haciendo aplicaciones Android (ahora en Babel, antes en NTT Data y Qaroní). Trabajo sobre todo con Kotlin y Jetpack Compose, limpiando proyectos legacy, manteniendo el dominio separado del SDK de Android y automatizando revisiones de código.",
    heroCtaHomeTutor = "Ver HomeTutorPro",
    heroCtaAgentic = "Cómo uso IA en CI",

    htpEyebrow = "Proyecto · Android",
    htpSubtitle = "App Offline-First para Profesores Particulares",
    htpDescription = "Una app Android en Kotlin y Jetpack Compose para llevar horarios, tarifas por alumno y cobros pendientes sin depender de tener conexión.",
    htpWhyTitle = "Por qué la hice",
    htpWhyText = "Un profesor que va de casa en casa necesita apuntar clases en sitios sin cobertura, manejar tarifas distintas según el alumno y saber qué tiene pendiente de cobro. Quería una app que funcionara de verdad sin internet, con toda la lógica de negocio en Kotlin puro sin tocar el SDK de Android.",
    htpArchitecturePillarsTitle = "Cómo está montada",
    htpArchitectureHighlights = listOf(
        "Tres capas separadas: domain/ en Kotlin puro (sin imports de Android), data/ con Room y WorkManager, y presentation/ en Compose + MVVM.",
        "Room manda siempre como fuente única de datos; Firestore sincroniza en segundo plano cuando vuelve la red.",
        "Navegación tipada en Compose con rutas selladas para no ir concatenando strings.",
        "5 scripts en Python con Gemini que revisan cada diff frente a AGENTS.md antes de hacer push."
    ),
    htpKeyFeaturesTitle = "Qué hace la app",
    htpKeyFeatures = listOf(
        "Fichas de alumnos con asignaturas, precio por hora y notas de clase.",
        "Horarios recurrentes calculados en memoria con excepciones para no llenar SQLite de filas.",
        "Acceso directo a Google Maps con la dirección de cada alumno.",
        "Control de asistencia, pagos realizados y saldo pendiente.",
        "Botones rápidos para escribir por WhatsApp o correo al alumno.",
        "Carpetas de PDFs y apuntes organizados por estudiante."
    ),
    htpScreenshotsTitle = "Capturas de la app",
    htpScreenshots = listOf(
        "/images/hometutor/play_store/01_dashboard.jpg" to "Panel principal",
        "/images/hometutor/play_store/03_sue_ia.jpg" to "Asistente Sue IA",
        "/images/hometutor/play_store/04_widget.jpg" to "Glance Widget",
        "/images/hometutor/play_store/05_alumnos.jpg" to "Lista de alumnos",
        "/images/hometutor/play_store/06_perfil_gps.jpg" to "Perfil y GPS",
        "/images/hometutor/play_store/08_finanzas_cobros.jpg" to "Cobros y saldos",
        "/images/hometutor/play_store/07_horario_vertical.jpg" to "Horario diario",
        "/images/hometutor/play_store/landscape_01_horario_panoramico.jpg" to "Horario semanal (Horizontal)"
    ),
    htpCtaGithub = "Código en GitHub ->",

    agenticEyebrow = "Automatización · agents_dev/",
    agenticTitle = "5 scripts de revisión antes de hacer push",
    agenticSubtitle = "Para no revisar siempre los mismos despistes a mano en las PRs, monté 5 scripts en Python que leen el diff de Git y lo comparan con AGENTS.md. Al final siempre mandan Gradle y los tests.",
    agenticPipelineTitle = "git diff -> AGENTS.md -> Gradle y JUnit",
    agenticStages = listOf(
        AgentPipelineStage(
            name = "Architecture Auditor",
            input = "git diff + AGENTS.md",
            validates = "Avisa si se cuela algún import de Android en domain/, si un ViewModel expone estado mutable o si hay rutas escritas a mano."
        ),
        AgentPipelineStage(
            name = "Security Scanner",
            input = "git diff + reglas OWASP",
            validates = "Busca claves hardcodeadas, intents sin validar, permisos sin comprobar o consultas inseguras en Room/Firestore.",
            isSecurity = true
        ),
        AgentPipelineStage(
            name = "Test Scaffolder",
            input = "diff de domain/ y viewmodels/",
            validates = "Prepara esqueletos de tests en JUnit 5 y MockK cada vez que añado un caso de uso o un ViewModel nuevo.",
            isVerification = true
        ),
        AgentPipelineStage(
            name = "KDoc Specialist",
            input = "APIs públicas y composables",
            validates = "Señala clases públicas, casos de uso o pantallas Screen/Content a las que les falte KDoc."
        ),
        AgentPipelineStage(
            name = "Refactor Assistant",
            input = "líneas por fichero + AST",
            validates = "Marca ficheros que pasan de 300 líneas, funciones de más de 60 o bloques when que conviene partir."
        )
    ),
    agenticSnippetTitle = "agents_dev/orchestrator.py",
    agenticPhilosophyTitle = "Al final mandan el compilador y los tests",
    agenticPhilosophyText = "Las reglas están en AGENTS.md junto al código. Si la API gratuita de Gemini devuelve HTTP 429, el script espera con backoff exponencial o tira de fallback local para no dejarme bloqueada.",
    agenticBlogLink = "Leer mis notas sobre cómo funciona ->",
    agenticBlogSlug = "es/building-home-tutor-pro",

    expEyebrow = "Trayectoria",
    expTitle = "Experiencia",
    expCapabilitiesTitle = "Con lo que trabajo a diario",
    expMilestones = listOf(
        MilestoneStrings(
            role = "Software Engineer Mobile II",
            company = "Babel (Sevilla, España)",
            period = "2026 - Actualidad",
            summary = "",
            highlights = listOf(
                "Desarrollo de funcionalidades nativas en Android con Kotlin y Jetpack Compose.",
                "Trabajo codo con codo con producto y QA para cuidar rendimiento y estabilidad.",
                "Tests unitarios, code reviews y control de calidad con el equipo."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "Testing", "Coroutines")
        ),
        MilestoneStrings(
            role = "Senior Android Engineer / Tech Lead",
            company = "Qaroní (Jerez de la Frontera, España)",
            period = "2024 - 2026",
            summary = "Liderazgo técnico en apps Android y rescate de proyectos heredados.",
            highlights = listOf(
                "Refactorización progresiva de proyectos legacy sin frenar nuevas entregas.",
                "Paso de pantallas XML a Jetpack Compose con MVVM y estado unidireccional.",
                "Mentoría a compañeros junior y mid en revisiones de código."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "MVVM", "Legacy Recovery", "Mentoring")
        ),
        MilestoneStrings(
            role = "Senior Android Engineer",
            company = "Devoteam (Jerez de la Frontera, España)",
            period = "2023 - 2024",
            summary = "Proyectos en Android nativo y Kotlin Multiplatform.",
            highlights = listOf(
                "Desarrollo de apps en producción con Kotlin, Java, Jetpack Compose y KMP.",
                "Trabajo con Coroutines y Flow en proyectos multimódulo."
            ),
            technologies = listOf("Kotlin", "Jetpack Compose", "KMP", "Clean Architecture", "Java")
        ),
        MilestoneStrings(
            role = "Senior Android Engineer",
            company = "NTT Data Europe & Latam (CaixaBankNow)",
            period = "2020 - 2023",
            summary = "Desarrollo y mantenimiento de la app de banca CaixaBankNow.",
            highlights = listOf(
                "Mantenimiento de flujos críticos de banca entre MVP, MVVM y Clean Architecture.",
                "Integración continua con Jenkins, GitHub y AppCenter.",
                "Apoyo y mentoría a perfiles junior que entraban al proyecto."
            ),
            technologies = listOf("Kotlin", "Java", "Banking Apps", "Clean Architecture", "CI/CD", "Jenkins")
        ),
        MilestoneStrings(
            role = "Mobile Developer (Android / iOS)",
            company = "Ecommerce Farm (Jerez de la Frontera, España)",
            period = "2019 - 2020",
            summary = "Apps de apuestas deportivas en tiempo real para Android e iOS.",
            highlights = listOf(
                "Desarrollo Android con MVVM, Retrofit, Firebase y RxJava.",
                "Módulos iOS en Swift con MVC y MVVM."
            ),
            technologies = listOf("Kotlin", "Swift", "Android", "iOS", "Firebase", "RxJava")
        )
    ),

    blogEyebrow = "Artículos",
    blogTitle = "Notas Técnicas",
    blogSubtitle = "Cosas que he ido documentando sobre LLMs en local en Android, trucos de SQLite, límites de RAM y scripts de revisión.",
    blogReadArticle = "Leer ->",
    blogPosts = listOf(
        BlogPostStrings(
            title = "Escalando Nuestro Bucle Agéntico en Android: Subagentes Read-Only, Worktrees en Paralelo, MCP y Cuándo NO Compensa un Blind Reviewer",
            description = "Cómo evolucionó agents_dev/ más allá de un único bucle ReAct: subagentes read-only para no ensuciar el contexto, git worktrees en paralelo sin solapamientos, servidor MCP local, evals deterministas y por qué un Blind Reviewer con modelos caros no compensa.",
            date = "2026-12-01",
            readingTime = "10 min de lectura",
            tags = listOf("Android", "Agentic Coding", "Python", "Git Worktrees", "MCP", "Evals"),
            slug = "es/scaling-agentic-loop-subagents-swarm-evals"
        ),
        BlogPostStrings(
            title = "Calendarios Recurrentes Infinitos sin Saturar SQLite: El Patrón Delta-Exception en Android y Clean Architecture",
            description = "Por qué pregenerar filas frena SQLite y cómo calcular recurrencias en memoria con excepciones mantiene la base de datos ligera.",
            date = "2026-11-18",
            readingTime = "10 min de lectura",
            tags = listOf("Android", "Clean Architecture", "Room", "SQLite", "Algoritmos", "Kotlin"),
            slug = "es/recurring-schedules-delta-exception-sqlite"
        ),
        BlogPostStrings(
            title = "Calidad Agéntica Shift-Left: Guardrails en CI, Optimización de Tokens y Git Hooks Pre-Push",
            description = "Cómo recorté un 85% los tokens de revisión y metí los scripts de chequeo en git hooks pre-push sin quemar cuotas.",
            date = "2026-11-09",
            readingTime = "9 min de lectura",
            tags = listOf("CI/CD", "Shift-Left", "Git Hooks", "OWASP Mobile", "Clean Architecture"),
            slug = "es/shift-left-agentic-quality-ci-git-hooks"
        ),
        BlogPostStrings(
            title = "De Chatbots a Agentes Autónomos: Construyendo un Bucle ReAct con Auto-Sanación de Gradle para Android",
            description = "Un script ReAct en Python que aplica parches pequeños y vuelve a lanzar Gradle hasta que el proyecto compila.",
            date = "2026-11-06",
            readingTime = "10 min de lectura",
            tags = listOf("Android", "Agentic Coding", "Python", "Gradle", "Kotlin", "ReAct"),
            slug = "es/autonomous-agentic-loop-android-gradle"
        ),
        BlogPostStrings(
            title = "Kill-Switches Operativos en Android: Firebase Remote Config con Clean Architecture, Glance Widgets y Edge AI",
            description = "Cómo usar Firebase Remote Config como interruptor de emergencia para apagar funciones pesadas, widgets Glance o modelos locales.",
            date = "2026-11-02",
            readingTime = "9 min de lectura",
            tags = listOf("Android", "Firebase", "Clean Architecture", "Edge AI", "Glance Widget", "Kotlin"),
            slug = "es/operational-killswitches-remote-config-android"
        ),
        BlogPostStrings(
            title = "Construyendo HomeTutorPro: Diseño de una Suite de 5 Agentes de Auditoría para Android",
            description = "Cómo monté 5 scripts de revisión para HomeTutorPro, cómo gestiono los HTTP 429 y por qué las reglas están en AGENTS.md.",
            date = "2026-10-02",
            readingTime = "8 min de lectura",
            tags = listOf("Android", "Agentic Coding", "Kotlin", "Gemini"),
            slug = "es/building-home-tutor-pro"
        ),
        BlogPostStrings(
            title = "IA On-Device y RAG Local en Android: Ejecutando Gemma con MediaPipe",
            description = "Ejecutar Gemma sin internet en Android con MediaPipe, cuantización INT4 y RAG local sobre Room.",
            date = "2026-09-28",
            readingTime = "10 min de lectura",
            tags = listOf("Android", "On-Device AI", "Gemma", "MediaPipe", "Local RAG"),
            slug = "es/on-device-ai-local-rag-android"
        ),
        BlogPostStrings(
            title = "El Patrón Híbrido en IA Móvil: Fast-Path Determinista (<5ms) vs LLM",
            description = "Por qué pasar todo por un LLM en móvil es lento, y cómo resolver acciones simples en menos de 5ms sin usar el modelo.",
            date = "2026-09-15",
            readingTime = "7 min de lectura",
            tags = listOf("Clean Architecture", "Kotlin", "Performance", "Edge AI"),
            slug = "es/hybrid-pattern-mobile-ai"
        ),
        BlogPostStrings(
            title = "Ingeniería de Memoria RAM en Android 15-17: Ejecutando LLMs sin OOM Crashes",
            description = "Lidiar con los límites de RAM por app en Android 15–17, alineación de páginas de 16 KB y descarga en reposo.",
            date = "2026-08-20",
            readingTime = "9 min de lectura",
            tags = listOf("Android 15-17", "Memory Management", "NDK", "MediaPipe"),
            slug = "es/android-memory-engineering-llm"
        )
    ),

    footerCopyright = "© 2026 Susana Córdoba Serrano · Kotlin + Kobweb"
)

val LocalStrings = compositionLocalOf { EnglishStrings }

@Composable
fun rememberStrings(): AppStrings {
    val lang = LanguageState.currentLanguage
    return remember(lang) {
        when (lang) {
            AppLanguage.EN -> EnglishStrings
            AppLanguage.ES -> SpanishStrings
        }
    }
}
