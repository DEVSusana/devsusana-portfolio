# 🗺️ Roadmap y Backlog Editorial del Blog Técnico

**Autora:** Susana Córdoba Serrano  
**Proyecto Web:** `devsusana-portfolio`  
**Caso de Estudio Central:** HomeTutorPro (`/Users/susanacordobaserrano/AndroidStudioProjects/HomeTutorPro`)  
**Fecha de Creación:** 18 de Noviembre de 2026  

---

## 🎯 Criterio Editorial y Filosofía Técnica

Este backlog clasifica los temas potenciales según su **impacto técnico real, profundidad arquitectónica y diferenciación profesional**. 

* **Regla de oro:** Cero "artículos de relleno" o tutoriales básicos que simplemente reproduzcan la documentación oficial de Google (ej. configuración básica de Play Billing o Firebase Auth).
* **Foco:** Problemas reales de producción en Android Enterprise, Clean Architecture, concurrencia, gestión de estado, algoritmos locales y Edge AI donde la literatura técnica existente es escasa o superficial.

---

## 💎 Tier S: Joyas de Arquitectura y Algoritmia (Impacto Máximo)

| # | Título del Artículo | Componentes / Archivos Clave | Estado |
|---|---------------------|------------------------------|--------|
| **1** | **El Motor de Agenda y Recurrencia: Cómo Modelar Calendarios Infinitos sin Saturar SQLite (Patrón Delta-Exception)** | `Schedule.kt`, `ScheduleException.kt`, `GenerateCalendarOccurrencesUseCase.kt`, `CheckScheduleConflictUseCase.kt` | ✅ **Publicado (2026-11-18)** |
| **2** | **"Composite ViewModels": El Patrón Delegation para Erradicar el "God ViewModel" en Jetpack Compose** | `presentation/student_detail/delegates/` (`IStudentFinanceDelegate`, `StudentScheduleDelegate`, `StudentResourceDelegate`) | ✅ **Publicado (2026-12-15)** |
| **3** | **Diseño de un Motor de Sincronización Offline-First (Room + Firestore) y por qué Pausarlo por Costes** | `data/sync/` (`DataSynchronizer.kt`, `ConflictResolver.kt`, `SyncScheduler.kt`, `Collator`) | ⏳ Pendiente |
| **4** | **Migraciones de Room a Prueba de Bombas: Reconstrucción Transaccional de Tablas SQLite sin Pérdida de Datos** | `data/local/migrations/DatabaseMigrations.kt` (`PRAGMA table_info`, `ALTER TABLE RENAME`, reconstrucción tipada) | ⏳ Pendiente |

### Detalle de los Temas Tier S

#### 1. Calendarios Recurrentes Infinitos: El Patrón Delta-Exception (Puntuación: 10/10)
* **El Problema:** La tentación ingenua en apps de reservas/agenda es crear una fila por cada ocurrencia en el calendario, disparando la base de datos a decenas de miles de filas con consultas pesadas.
* **La Solución en HomeTutorPro:** Plantilla base inmutable (`Schedule`) proyectada en memoria $O(1)$ sobre un rango temporal `[startDate, endDate]`, combinada con un modelo delta de excepciones (`ScheduleException`: `CANCELLED`, `RESCHEDULED`, `EXTRA`).
* **Valor Clave:** Algoritmo en `Dispatchers.Default`, liberación de huecos (`isFreeSlot = true`) para asignación temporal sin tocar semanas futuras, y detección de colisiones horarias en memoria.

#### 2. Composite ViewModels con Delegation en Compose (Puntuación: 10/10)
* **El Problema:** Pantallas complejas con finanzas, horarios, excepciones y notas terminan en ViewModels gigantes de 1.500+ líneas y 25 casos de uso inyectados.
* **La Solución en HomeTutorPro:** Descomposición por delegados especializados (`StudentFinanceDelegate`, `StudentScheduleDelegate`, `StudentResourceDelegate`) inyectados en el ViewModel orquestador, manteniendo un único `StateFlow<UiState>` y el flujo unidireccional (UDF) intacto.
* **Valor Clave:** Tests unitarios aislados por dominio y archivos < 300 líneas de código limpio.

#### 3. Motor de Sincronización Offline-First de Alto Rendimiento (Puntuación: 9.5/10)
* **El Problema:** Sincronizar bases de datos locales (Room) con la nube (Firestore) suele generar duplicados por mayúsculas/tildes, consultas $N+1$ y condiciones de carrera.
* **La Solución en HomeTutorPro:** 457 líneas de código en `DataSynchronizer.kt`: deduplicación locale-aware con `java.text.Collator` en español, pre-fetching en mapas lookup en memoria para evitar $N+1$, `Mutex` de sincronización y `SyncStatus` atómico.
* **Ángulo Editorial:** Honestidad de Tech Lead al explicar por qué se implementó al 100% y por qué se decidió pausar en producción para priorizar el control estricto de costes de infraestructura cloud.

#### 4. Migraciones de Room Complejas sin Destructive Migration (Puntuación: 9/10)
* **El Problema:** Cambiar tipos de columnas (`TEXT` a `INTEGER` en `dayOfWeek`) o alterar esquemas en producción hace que la mayoría use `fallbackToDestructiveMigration()`, borrando los datos del usuario.
* **La Solución en HomeTutorPro:** Inspección dinámica con `PRAGMA table_info`, clonación y reconstrucción segura de tablas en SQLite dentro de transacciones atómicas.

---

## 🔥 Tier A: Alto Valor Práctico y Soluciones de Producción

| # | Título del Artículo | Componentes / Archivos Clave | Estado |
|---|---------------------|------------------------------|--------|
| **5** | **App Widgets Tradicionales (XML + RemoteViews) en Clean Architecture con Diffing Inmutable** | `ClassTimerWidget.kt`, `WidgetViewBinder.kt`, `WidgetRenderSnapshot.kt`, `DoorCodeExtractor.kt` | ⏳ Pendiente |
| **6** | **Cifrado Local AES-GCM + PBKDF2: Soberanía de Datos en Aplicaciones Offline-First** | `data/security/` (`AndroidCryptographyProvider.kt`, `BackupCryptoHelper.kt`, `Pbkdf2PasswordHasher.kt`) | ⏳ Pendiente |
| **7** | **Fast-Path Determinista en Asistentes Móviles: Menos LLM, Más Rendimiento y Batería** | `presentation/sue/` (`SueOverlay.kt`, `SueSuggestionProvider.kt`, `SueResponseFormatter.kt`) | ⏳ Pendiente |
| **8** | **Tolerancia a Fallos y Anti-Double-Charging: Persistencia de Sesión Activa con EncryptedSharedPreferences** | `presentation/widget/`, `domain/usecases/`, `Dispatchers.IO`, saldo negativo permitido | ⏳ Pendiente |
| **9** | **Circuit Breakers y Rate-Limiting en CI/CD Agéntico con GitHub Actions** | `agents_dev/ci/`, `agents_dev/skills/architecture_auditor.py`, `context_engine.py` | ⏳ Pendiente |

---

## 🚫 Tier B: Descartados / No Prioritarios (Poco Valor Diferencial)

* ❌ **Google Play Billing con Clean Architecture (`BillingManager.kt`):** SDK estándar de Google, sin innovación algorítmica ni de negocio destacable.
* ❌ **Autenticación Básica con Firebase / Email:** Boilerplate genérico.
* ❌ **Layouts básicos con Jetpack Compose / Material 3:** Temática saturada en internet.

---

## 📈 Histórico de Artículos Ya Publicados en la Web

1. `composite-viewmodels-delegation-jetpack-compose`: Composite ViewModels: usar Delegation para no acabar con un God ViewModel en Jetpack Compose (2026-12-15).
2. `scaling-agentic-loop-subagents-swarm-evals`: Escalando el Bucle Agéntico: Subagentes Read-Only, Worktrees en Paralelo, MCP, Evals y Trade-offs del Blind Reviewer (2026-12-01).
2. `recurring-schedules-delta-exception-sqlite`: Calendarios Recurrentes Infinitos sin Saturar SQLite: El Patrón Delta-Exception (2026-11-18).
3. `shift-left-agentic-quality-ci-git-hooks`: Calidad Agéntica Shift-Left en CI y Git Hooks.
2. `autonomous-agentic-loop-android-gradle`: Bucle ReAct con Auto-Sanación de Gradle para Android.
3. `operational-killswitches-remote-config-android`: Kill-Switches Operativos en Android con Firebase Remote Config.
4. `building-home-tutor-pro`: Construyendo HomeTutorPro: Dominando la Programación Agéntica.
5. `on-device-ai-local-rag-android`: IA On-Device y RAG Local en Android con Gemma y MediaPipe.
6. `hybrid-pattern-mobile-ai`: El Patrón Híbrido en IA Móvil: Fast-Path vs LLM.
7. `android-memory-engineering-llm`: Ingeniería de Memoria RAM en Android 15-17 para LLMs.
