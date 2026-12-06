# SPEC: [Título corto de la funcionalidad]

- **Estado:** DRAFT | APPROVED
- **Rama / Worktree:** `feat/<slug>`

## 1. Objetivo
Descripción clara en 2-3 líneas del problema que resuelve y del comportamiento esperado en el portfolio/blog.

## 2. Alcance (Scope) — Archivos permitidos
- **Modificar:**
  - `site/src/jsMain/kotlin/com/devsusana/portfolio/...`
- **Crear:**
  - `site/src/jsMain/kotlin/com/devsusana/portfolio/...`
  - `site/src/jsMain/resources/markdown/posts/...`
- **PROHIBIDO modificar:**
  - `gradle/*`, `AGENTS.md`, `firebase.json`
  - Ficheros fuera de la lista anterior sin aprobación previa.

## 3. Reglas de arquitectura y diseño aplicables
- Cumplir `AGENTS.md` (Clean Web Architecture, Silk `ColorMode`, `Breakpoint`, HTML semántico, sin `Box` como CSS Grid).
- [Regla específica 1]

## 4. Fuera de alcance (Out of Scope)
- [Lo que NO se debe implementar en esta tarea]

## 5. Criterios de aceptación (Verificables)
- [ ] **AC1:** Dado [contexto], cuando [acción], entonces [resultado observable].
- [ ] **AC2:** Dado [caso límite, ej. móvil 360px o Dark Mode], cuando [acción], entonces [resultado observable].
- [ ] **AC3:** Build estático (`./gradlew kobwebExport`) y auditorías locales (`web_agent_orchestrator.py`) pasan sin errores.

## 6. Comandos de verificación obligatorios
```bash
./gradlew :site:compileKotlinJs
./gradlew kobwebExport
python3 agents_web/skills/web_agent_orchestrator.py
```
