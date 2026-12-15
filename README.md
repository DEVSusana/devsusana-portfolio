<h1 align="center">Susana Córdoba — Portfolio</h1>

<p align="center">
  <strong>Engineering Portfolio &amp; Technical Notes</strong><br>
  Kotlin/JS · Kobweb &amp; Silk UI · Compose HTML · Markdown Blog · Firebase Hosting
</p>

<p align="center">
  <a href="https://devsusana-portfolio.web.app">
    <img src="https://img.shields.io/badge/Live-devsusana--portfolio.web.app-3B82F6?style=for-the-badge&labelColor=0D1117" alt="Live Portfolio">
  </a>
  <img src="https://img.shields.io/badge/Built%20With-Kotlin%2FJS%20(Kobweb)-161B22?style=for-the-badge&logo=kotlin&logoColor=60A5FA" alt="Kotlin/JS Kobweb">
  <img src="https://img.shields.io/badge/Hosting-Firebase-161B22?style=for-the-badge&logo=firebase&logoColor=60A5FA" alt="Firebase Hosting">
</p>

---

### Overview

Personal engineering portfolio and technical blog built end-to-end in **Kotlin/JS** with **Kobweb** and **Silk UI**, deployed as a static site on **Firebase Hosting**.

It showcases production case studies (including [HomeTutorPro](https://github.com/DEVSusana/HomeTutorPro) and [AI Factory](https://github.com/DEVSusana/ai-factory)), career highlights across large-scale banking and consumer platforms, and technical articles on software architecture, CI/harness engineering, and AI workflows.

---

### Key Features

- **100% Kotlin Web Stack:** Declarative UI written with Compose HTML, Silk `CssStyle`, `ColorMode`, and responsive `Breakpoint` layouts.
- **Case Studies & Experience:** Dedicated project showcases and structured career timeline.
- **Technical Blog:** Markdown-powered engineering articles integrated into the Kobweb site pipeline.
- **Internationalization (i18n):** Multi-language support structured cleanly in Kotlin.
- **Static Export & Fast Delivery:** Exported via `kobwebExport` and served globally through Firebase Hosting.

---

### Project Structure

```text
devsusana-portfolio
├── site/src/jsMain/
│   ├── kotlin/com/devsusana/portfolio/
│   │   ├── components/   # Layouts, page sections, reusable widgets, blog UI
│   │   ├── data/         # Portfolio content, projects, and experience models
│   │   ├── i18n/         # Localization strings and language helpers
│   │   ├── models/       # Domain data classes
│   │   ├── pages/        # Index, projects, blog, and article routes
│   │   └── styles/       # Silk CssStyle definitions and theme tokens
│   └── resources/        # Static assets and Markdown blog posts
└── public/               # Flattened static output deployed to Firebase Hosting
```

---

### Local Development & Deployment

```bash
# Run local dev server with hot-reload (http://localhost:8080)
./gradlew kobwebRun

# Build static export
./gradlew kobwebExport

# Flatten export output into public/ for Firebase Hosting
rm -rf public/*
cp -R site/.kobweb/site/pages/* public/
cp -R site/.kobweb/site/resources/* public/
cp site/.kobweb/site/system/site.js site/.kobweb/site/system/site.js.map public/

# Deploy to Firebase Hosting
firebase deploy --only hosting
```

---

### Tech Stack

`Kotlin/JS` · `Kobweb` · `Silk UI` · `Compose HTML` · `Kobweb Markdown` · `Kotlin Coroutines` · `Gradle` · `Firebase Hosting`

---

<p align="center">
  <sub>Kotlin beyond mobile — clean web architecture built and shipped with the same engineering discipline.</sub>
</p>
