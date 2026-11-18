package com.devsusana.portfolio.pages.posts.es

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/es/shift-left-agentic-quality-ci-git-hooks")
@Composable
fun ShiftLeftAgenticQualityCiGitHooksPageEs() {
    ArticleScaffold(
        title = "Calidad Agéntica Shift-Left: Guardrails en CI, Optimización de Tokens y Git Hooks Pre-Push",
        date = "2026-11-09",
        readingTime = "9 min de lectura",
        tags = listOf("CI/CD", "Shift-Left", "Git Hooks", "OWASP Mobile", "Clean Architecture", "AI Guardrails"),
        isSpanish = true
    ) {
        ArticleSectionHeader("1. El Cuello de Botella al Escalar Auditorías de IA en CI")

        ArticleParagraph(
            "Integrar auditores con modelos de lenguaje en pipelines de integración continua (CI/CD) se está convirtiendo en un estándar de la industria. Sin embargo, las implementaciones ingenuas que invocan llamadas a LLMs en cada commit de una Pull Request chocan de inmediato contra dos barreras críticas:"
        )

        BulletItem("Agotamiento de Cuotas y Errores HTTP 429:", "Lanzar prompts independientes para Arquitectura, Seguridad, Documentación y Refactorización sobre 10 archivos modificados supone más de 40 peticiones a la API por push. En planes gratuitos o de nivel estándar para desarrolladores, esto satura las cuotas al instante y hace fallar los jobs de CI de forma impredecible.")
        BulletItem("Ruido y Alucinaciones en la Revisión:", "Cuando un LLM examina un archivo aislado sin contexto arquitectónico, alucina falsas violaciones. Por ejemplo, reprende a un DAO de Room por no incluir cifrado de datos (responsabilidad que pertenece a la infraestructura de base de datos y Android KeyStore) o alerta a un ViewModel por no gestionar transacciones SQL.")

        ArticleParagraph(
            "Para resolver esto en HomeTutorPro diseñamos un flujo de auditoría Shift-Left basado en un Motor de Contexto, un Auditor Unificado en una sola llamada (reduciendo el consumo de peticiones en un 85%) y hooks locales pre-push de Git."
        )

        ComparisonTable(
            headers = listOf("Dimensión", "Revisión Ingenua con IA en CI", "Pipeline Unificado Shift-Left (HomeTutorPro)"),
            rows = listOf(
                listOf(
                    "Llamadas a la API por Archivo",
                    "De 4 a 5 prompts separados (Arquitectura, Seguridad, KDoc, Estilo). Alto riesgo de error 429.",
                    "Exactamente 1 llamada consolidada con unified_reviewer.py. Reducción del 85% de tokens."
                ),
                listOf(
                    "Tasa de Falsos Positivos",
                    "Elevada (alerta a DAOs por no cifrar o a Casos de Uso por no controlar la UI).",
                    "Prácticamente nula: el Motor de Contexto inyecta límites estrictos de alcance por capa."
                ),
                listOf(
                    "Ruido en Comentarios de PR",
                    "Inunda la Pull Request con decenas de avisos informativos que ocultan los errores graves.",
                    "Los avisos informativos (🟢) se silencian; solo se muestran bloqueos críticos (🔴) y advertencias (🟡)."
                ),
                listOf(
                    "Tiempo de Respuesta",
                    "Tardío: se ejecuta en GitHub Actions entre 10 y 15 minutos después del git push.",
                    "Shift-Left local: se ejecuta en la máquina del desarrollador antes de que el código salga de local."
                )
            )
        )

        ArticleSectionHeader("2. Anclando al Modelo: El Motor de Contexto (context_engine.py)")

        ArticleParagraph(
            "Un modelo de lenguaje no puede auditar Clean Architecture si desconoce a qué capa pertenece el archivo inspeccionado. En agents_dev/skills/context_engine.py construimos un clasificador de rutas y AST que cataloga cada archivo en arquetipos arquitectónicos (DAO, Entidad, Caso de Uso, Repositorio, ViewModel, Composable) y le asocia límites explícitos para impedir alucinaciones:"
        )

        CodeSnippet(
            code = """# Extracto de context_engine.py: Definiendo reglas dentro y fuera de alcance
ARCHETYPE_BOUNDARIES = {
    "ROOM_DAO": {
        "title": "Room Data Access Object (Capa de Datos)",
        "in_scope": [
            "Verificar que las sentencias @Query usan parámetros vinculados (:param) para evitar inyección SQL.",
            "Asegurar que los métodos reactivos devuelven Flow<T> o funciones suspend para seguridad en corrutinas.",
            "Comprobar que @Insert, @Update y @Delete definen una OnConflictStrategy explícita."
        ],
        "out_of_scope": [
            "NO reportar falta de cifrado a nivel de base de datos (SQLCipher) o gestión de KeyStore.",
            "NO alertar a los DAOs por manejar entidades de alumnos; los DAOs son persistencia de bajo nivel.",
            "NO sugerir reglas de validación de negocio; la validación pertenece a los Casos de Uso del Dominio."
        ]
    },
    "DOMAIN_USE_CASE": {
        "title": "Caso de Uso del Dominio (Capa de Dominio)",
        "in_scope": [
            "Exigir Kotlin puro de forma estricta: CERO imports de android.* o frameworks de interfaz.",
            "Verificar principio de responsabilidad única (operador fun invoke()).",
            "Asegurar que las reglas de negocio cumplen las directivas de BUSINESS_RULES.md."
        ],
        "out_of_scope": [
            "NO sugerir Android Context, SharedPreferences o anotaciones de Room."
        ]
    }
}""",
            language = "Python (context_engine.py)"
        )

        ArticleSectionHeader("3. El Auditor Unificado: 85% de Ahorro en Llamadas a la API y Costes")

        ArticleParagraph(
            "En lugar de disparar 5 scripts especialistas de forma secuencial, unified_reviewer.py consolida la revisión de Arquitectura, Seguridad OWASP Mobile y KDoc en un único prompt estructurado por archivo modificado, exigiendo una salida JSON limpia con defectos accionables:"
        )

        CodeSnippet(
            code = """def run_unified_review(file_path: str) -> dict:
    comp_type = classify_component(file_path, code)
    boundaries = get_component_boundaries(comp_type)
    sibling_context = get_related_project_context(file_path)

    prompt = f\"\"\"
Actúa como Principal Android Software Engineer & Security Auditor.
Realiza una revisión de código quirúrgica sobre este archivo Kotlin.

COMPONENTE DESTINO: {boundaries['title']} ({comp_type})
ARCHIVO: {file_path}

LISTA DE COMPROBACIONES (DENTRO DE ALCANCE):
{\"\n\".join(f"- {item}" for item in boundaries['in_scope'])}

LÍMITES ESTRICTOS CONTRA ALUCINACIONES (FUERA DE ALCANCE):
{\"\n\".join(f"- {item}" for item in boundaries['out_of_scope'])}
- NO generes casos de prueba informativos ni correcciones de estilo superfluas. Reporta ÚNICAMENTE defectos reales.

FORMATO DE SALIDA: Devuelve exclusivamente JSON válido:
{{
  \"critical_count\": int,
  \"warning_count\": int,
  \"findings\": [
    {{\"severity\": \"CRITICAL|WARNING\", \"category\": \"ARCHITECTURE|SECURITY|KDOC\", \"line\": int, \"message\": str}}
  ]
}}
\"\"\"
    # 1 sola llamada al LLM con formato estructurado
    return client.models.generate_content(...)""",
            language = "Python (unified_reviewer.py)"
        )

        ArticleSectionHeader("4. Guardrails en GitHub PR: Señal frente a Ruido (pr_review.py)")

        ArticleParagraph(
            "En los flujos de GitHub Actions, pr_review.py detecta los archivos Kotlin alterados en la rama mediante git diff origin/develop...HEAD. Para que la revisión aporte valor real y no fatigue al equipo:"
        )

        BulletItem("Limpieza de Comentarios Antiguos del Bot:", "Antes de publicar un informe nuevo, el script busca y elimina sus comentarios previos en la PR, evitando acumular hilos repetidos.")
        BulletItem("Filtrado de Ruido Informativo:", "Si todo está en orden, publica un escueto 'Todo en Orden ✅'. Si hay hallazgos, descarta las filas verdes informativas (🟢 info) y dibuja una tabla clara mostrando solo incidencias críticas (🔴) o advertencias (🟡).")
        BulletItem("Estrategia Dual-Gate (Consultiva en CI):", "En GitHub Actions, el auditor opera en modo consultivo (sys.exit(0)), publicando la tabla de criticidad con alta visibilidad para los compañeros que hacen peer-review sin bloquear el merge. Este diseño deliberado garantiza que una caída temporal de la API externa o un pico de cuotas jamás paralice un despliegue urgente del equipo.")

        ArticleSectionHeader("5. Aplicación Shift-Left en Local: Por Qué pre-push Supera a pre-commit")

        ArticleParagraph(
            "Esperar 15 minutos a que la CI de GitHub notifique un error de arquitectura interrumpe el estado de flujo del desarrollador. El principio Shift-Left busca detectar cualquier fallo en el propio ordenador antes de que el código salga de la máquina."
        )

        ArticleParagraph(
            "Muchos equipos intentan hacer esto con hooks de pre-commit en Git. Sin embargo, pre-commit es un antipatrón para auditorías con IA: se dispara con cada micro-commit ('WIP', 'Fix typo'), ralentizando el trabajo continuo y consumiendo cuotas de API innecesariamente. En su lugar, implementamos una Arquitectura Dual-Gate: mientras la CI remota es consultiva, el hook pre-push local actúa como el Hard Gate bloqueador estricto (exit 1), ejecutándose exclusivamente cuando el ingeniero decide compartir su trabajo con el repositorio remoto:"
        )

        ComparisonTable(
            headers = listOf("Nivel de Barrera", "Ubicación y Disparador", "Política de Bloqueo", "Criterio Tech Lead"),
            rows = listOf(
                listOf(
                    "Barrera 1: Hard Gate",
                    "Puesto Local (.git/hooks/pre-push en git push)",
                    "BLOQUEO ESTRICTO (exit 1 ante hallazgos críticos)",
                    "Feedback instantáneo donde el desarrollador tiene contexto fresco y herramientas en terminal (python -m agents_dev run) para auto-parchear antes de compartir."
                ),
                listOf(
                    "Barrera 2: Advisory Gate",
                    "CI de GitHub Actions (pr_review.py en Pull Request)",
                    "CONSULTIVO Y VISIBLE (sys.exit(0) con tabla markdown)",
                    "Informa a los revisores humanos sin riesgo de congelar despliegues por falsos positivos o caídas de cuotas de proveedores externos de IA."
                )
            )
        )

        CodeSnippet(
            code = """#!/bin/bash
# .git/hooks/pre-push: Barrera de Calidad Shift-Left
echo "🔍 Ejecutando Auditoría Agéntica de Calidad pre-push..."

# Activar entorno virtual del agente
source agents_dev/.venv_agente/bin/activate

# Ejecutar revisor unificado sobre los archivos modificados en la rama
python3 agents_dev/ci/pr_review.py --local-pre-push

if [ ${'$'}? -ne 0 ]; then
    echo "❌ PUSH RECHAZADO: Se detectaron infracciones críticas de arquitectura o seguridad."
    echo "👉 Corrige los puntos listados o ejecuta 'python -m agents_dev run' para auto-reparar."
    exit 1
fi

echo "✅ Todas las comprobaciones agénticas superadas. Enviando al remoto..."
exit 0""",
            language = "Bash (.git/hooks/pre-push)"
        )

        ArticleParagraph(
            "Esta técnica resulta especialmente valiosa en entornos corporativos donde el desarrollador no tiene permisos para editar los flujos YAML de CI/CD del servidor. El hook pre-push actúa como un guardián personal en local, garantizando que el código que envías siempre sea impecable."
        )

        ArticleSectionHeader("6. Principios y Lecciones de Arquitectura")

        BulletItem("El Contexto Precede al Razonamiento:", "Un LLM sin un Motor de Contexto alucinará violaciones entre capas. Aliméntalo siempre con alcances explícitos dentro y fuera de scope.")
        BulletItem("Consolida los Prompts:", "Multiplicar prompts independientes multiplica la latencia y el coste. Un único prompt unificado por archivo genera análisis más coherentes y un 85% menos de llamadas HTTP.")
        BulletItem("Silencia el Ruido Informativo:", "Si un aviso no requiere acción, no lo muestres. Los equipos ignoran las herramientas que alertan por minucias.")
        BulletItem("Lleva el Shift-Left al Extremo:", "Trasladar la verificación desde la nube de CI hasta el hook pre-push local ahorra tiempo, reduce minutos de runners de GitHub Actions y evita que el código defectuoso llegue a tus compañeros.")

        CalloutBox {
            ArticleParagraph(
                "💡 Filosofía Shift-Left: «El error más barato de solucionar es aquel que jamás llega a salir de tu árbol git local». Al combinar hooks pre-push locales con un auditor unificado guiado por contexto, transformamos la IA de una curiosidad ruidosa en un guardián determinista e invisible de la arquitectura en producción."
            )
        }
    }
}
