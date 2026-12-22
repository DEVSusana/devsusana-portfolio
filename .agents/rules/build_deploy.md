# Build & Firebase Hosting Deploy Rules

- **Local Dev Server:** `./gradlew kobwebRun` (hot-reload at `http://localhost:8080`).
- **Static Export Build:** `./gradlew kobwebExport` (always run after significant UI or routing changes).
- **Mandatory Flatten Step Before Deploy:** `kobwebExport` outputs fullstack layout (`site/.kobweb/site/{pages,resources,system}`). Flatten into `public/` so `index.html`, `posts/`, `images/`, `site.js`, and `site.js.map` sit at the root of `public/`:
  ```bash
  rm -rf public/*
  cp -R site/.kobweb/site/pages/* public/
  cp -R site/.kobweb/site/resources/* public/
  cp site/.kobweb/site/system/site.js site/.kobweb/site/system/site.js.map public/
  ```
- Verify `public/index.html` exists before running `firebase deploy --only hosting`.
