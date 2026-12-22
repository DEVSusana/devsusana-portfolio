package com.devsusana.portfolio.pages.posts.es

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/es/autonomous-agentic-loop-android-gradle")
@Composable
fun AutonomousAgenticLoopAndroidGradlePageEs() {
    ArticleScaffold(
        title = "De Chatbots a Agentes Autónomos: Construyendo un Bucle ReAct con Auto-Sanación de Gradle para Android",
        date = "2026-11-06",
        readingTime = "10 min de lectura",
        tags = listOf("Android", "Agentic Coding", "Python", "Gradle", "Kotlin", "ReAct"),
        isSpanish = true
    ) {
        ArticleSectionHeader("1. El Problema de los Chatbots Tradicionales en Ingeniería Android Real")

        ArticleParagraph(
            "Cualquier profesional del desarrollo ha probado asistentes de chat genéricos (ChatGPT en web, Copilot básico, Gemini web). Para scripts aislados o funciones matemáticas sueltas resultan llamativos. Sin embargo, en el instante en que intentas apoyarte en un chatbot convencional sobre un proyecto Android en producción con Clean Architecture, Hilt, Room y Jetpack Compose, el flujo de trabajo se desmorona en pura fricción:"
        )

        BulletItem("El Peaje del Copiar y Pegar Manual:", "El bot genera código en la ventana del navegador. Tú lo copias a Android Studio, pulsas compilar, salta un error del compilador, copias el traceback de Gradle, lo pegas de vuelta en el prompt y repites el ciclo diez veces consecutivas.")
        BulletItem("Anotaciones Alucinadas y Ruptura de Capas:", "Los modelos probabilísticos inventan con frecuencia anotaciones sintéticas de Compose, filtran clases del SDK de Android en la capa pura de dominio en Kotlin o sugieren APIs obsoletas.")
        BulletItem("El Antipatrón de la Tierra Quemada:", "Cuando le pides a un LLM genérico que corrija un fallo de una sola línea, tiende a reescribir la clase entera de 400 líneas, borrando KDocs existentes, imports específicos, formateo y sutiles lógicas defensivas.")

        ArticleParagraph(
            "Para erradicar este problema en HomeTutorPro diseñamos un motor de desarrollo autónomo propio en Python: agents_dev/. En lugar de una ventana de chat pasiva, se trata de un agente autónomo que opera directamente en el workspace bajo el patrón ReAct (Reasoning + Acting), dotado de herramientas de sistema físicas para leer, parchear, compilar y auto-corregirse."
        )

        ComparisonTable(
            headers = listOf("Dimensión", "Asistente de Chat Convencional", "Agente Autónomo ReAct (agents_dev/)"),
            rows = listOf(
                listOf(
                    "Modelo de Ejecución",
                    "Generador de texto pasivo. Cero acceso físico a disco o herramientas.",
                    "Bucle ReAct autónomo. Lee archivos, aplica parches quirúrgicos y ejecuta comandos Gradle."
                ),
                listOf(
                    "Corrección de Errores",
                    "Ida y vuelta manual del desarrollador copiando errores del terminal.",
                    "Bucle cerrado de auto-sanación: lee la salida de ./gradlew y corrige fallos de tipos o sintaxis por sí mismo."
                ),
                listOf(
                    "Radio de Impacto en Código",
                    "Reescribe clases completas, eliminando comentarios y contexto.",
                    "Radio de Impacto Mínimo con patch_file: búsqueda y reemplazo quirúrgico que modifica solo las líneas afectadas."
                ),
                listOf(
                    "Impacto en la App",
                    "Suele requerir plugins del IDE o dependencias experimentales en el build.",
                    "Cero sobrecarga en el APK: herramientas en Python completamente desacopladas del árbol de Gradle."
                )
            )
        )

        ArticleSectionHeader("2. Desacoplamiento Físico: Por Qué agents_dev/ Vive en Python Fuera de Android")

        ArticleParagraph(
            "Nuestra aplicación Android (app/) está escrita exclusivamente en Kotlin, Jetpack Compose y Gradle. Muchos desarrolladores cometen el error de integrar librerías de agentes o scripts de IA directamente en buildSrc o en las dependencias de Gradle. Eso engorda el APK final, introduce conflictos de versiones y complica los pipelines de CI."
        )

        ArticleParagraph(
            "En HomeTutorPro, agents_dev/ se ejecuta en su propio entorno virtual aislado de Python (.venv_agente/). Opera como un mecánico de taller externo: puede inspeccionar árboles de sintaxis abstracta (AST) de Kotlin, ejecutar comandos de terminal y verificar inyecciones de Hilt sin añadir ni un solo byte al binario final de Android."
        )

        CodeSnippet(
            code = """agents_dev/
├── cli.py                      # Parser de argumentos CLI (--provider, --model, --spec)
├── __main__.py                 # Punto de entrada: python -m agents_dev [plan|run]
├── core/
│   ├── engine.py               # Orquestador del bucle ReAct y límites de iteración
│   ├── system_tools.py         # Manos y Ojos: read_file, patch_file, run_command
│   └── interactive.py          # Voz y Control: ask_human y aprobación de git diff coloreado
├── planner/
│   └── spec_interviewer.py     # Entrevistador interactivo y generador de especificaciones
├── skills/
│   ├── PROJECT_STANDARDS.md    # Constitución técnica (Clean Arch, OWASP Mobile)
│   ├── context_engine.py       # Clasificador de capas (DAO vs Caso de Uso vs ViewModel)
│   ├── unified_reviewer.py     # Auditor unificado en 1 sola llamada (Arquitectura + Seguridad + KDoc)
│   └── hilt_checker.py         # Validación estática de contratos Hilt (@Binds / @Provides)
└── tests/                      # Suite de tests del motor (15 tests unitarios, 100% deterministas)""",
            language = "Estructura de Directorios"
        )

        ArticleSectionHeader("3. Dentro del Motor ReAct: Razonamiento, Acción y Observación")

        ArticleParagraph(
            "El núcleo del bucle autónomo es AgenticEngine en core/engine.py. Conecta modelos LLM modernos con soporte de llamadas a funciones (Google Gemini 3.1 Flash-Lite, Gemini 2.5 Pro o Anthropic Claude 3.7 Sonnet) directamente con nuestro entorno de trabajo:"
        )

        CodeSnippet(
            code = """class AgenticEngine:
    def __init__(self, provider: BaseLLMProvider, max_iterations: int = 30):
        self.provider = provider
        self.max_iterations = max_iterations
        self.tools = SYSTEM_TOOLS + SKILL_TOOLS + INTERACTIVE_TOOLS

    def run(self, task_description: str, spec_content: Optional[str] = None) -> bool:
        system_prompt = self._build_system_prompt(spec_content)
        messages = [{"role": "user", "content": task_description}]
        iteration = 0
        current_limit = self.max_iterations

        while iteration < current_limit:
            # 1. PENSAMIENTO: El LLM analiza el historial y decide qué herramienta invocar
            response = self.provider.chat(messages, tools=self.tools, system_prompt=system_prompt)

            # Si el modelo no solicita más herramientas, ha terminado la tarea
            if not response.has_tool_calls:
                return show_diff_and_confirm()

            # 2. ACCIÓN: Ejecuta la herramienta física (leer, parchear, compilar)
            tool_responses = []
            for tool_call in response.tool_calls:
                tool_output = self._dispatch_tool(tool_call.name, tool_call.args)
                tool_responses.append({
                    "tool_call_id": tool_call.id,
                    "tool_name": tool_call.name,
                    "content": tool_output
                })

            # 3. OBSERVACIÓN: Devuelve los resultados de ejecución (o errores de Gradle) al LLM
            messages.append({"role": "tool_results", "tools": tool_responses})
            iteration += 1

        return show_diff_and_confirm()""",
            language = "Python (core/engine.py)"
        )

        ArticleSectionHeader("4. Las 3 Garantías Innegociables: Determinismo Frente a la Alucinación")

        ArticleSubHeader("Garantía 1: Radio de Impacto Mínimo con patch_file Quirúrgico")
        ArticleParagraph(
            "Para evitar que el agente borre código funcional, el system prompt y system_tools.py prohíben taxativamente reescribir archivos enteros durante una refactorización. En su lugar, el agente está obligado a invocar patch_file, que opera mediante bloques exactos de búsqueda y reemplazo:"
        )

        CodeSnippet(
            code = """def patch_file(path: str, search: str, replace: str) -> str:
    \"\"\"Aplica búsqueda y reemplazo quirúrgico. Garantiza que 'search' aparece exactamente 1 vez.\"\"\"
    full_path = _resolve_path(path)
    with open(full_path, "r", encoding="utf-8") as f:
        content = f.read()

    count = content.count(search)
    if count == 0:
        return f"ERROR: Bloque destino no encontrado en '{path}'. Lee el archivo de nuevo para verificar espacios exactos."
    if count > 1:
        return f"ERROR: Coincidencia ambigua: '{search}' aparece {count} veces. Incluye más contexto circundante."

    new_content = content.replace(search, replace, 1)
    with open(full_path, "w", encoding="utf-8") as f:
        f.write(new_content)
    return f"SUCCESS: Archivo '{path}' parcheado con éxito." """,
            language = "Python (core/system_tools.py)"
        )

        ArticleSubHeader("Garantía 2: Auto-Sanación en Bucle Cerrado con Gradle")
        ArticleParagraph(
            "Tras aplicar cualquier cambio en código Kotlin, el agente ejecuta de inmediato run_command(\"./gradlew compileDebugKotlin\"). Si ha cometido un error tipográfico, ha olvidado un import o ha quebrantado un contrato de interfaz, el compilador de Kotlin devuelve la línea exacta y el motivo del fallo."
        )
        ArticleParagraph(
            "El agente recibe esa respuesta técnica en su turno de observación, analiza la causa raíz y aplica un nuevo parche correctivo con patch_file. Este ciclo se repite de forma autónoma hasta que Gradle devuelve BUILD SUCCESSFUL."
        )

        ArticleSubHeader("Garantía 3: El Botón Rojo Humano (y/n)")
        ArticleParagraph(
            "Por muy convincente que sea la respuesta de un modelo de lenguaje, en ingeniería de software la responsabilidad final es humana. Cuando el agente finaliza todas sus iteraciones y Gradle compila en verde, el sistema no hace commit automático. En su lugar, interactive.py proyecta en la terminal el git diff coloreado completo y pregunta:"
        )
        ArticleParagraph(
            "👉 ¿Apruebas estos cambios? (y/n) [y]:"
        )
        ArticleParagraph(
            "Si el desarrollador pulsa 'y', los cambios quedan guardados en local. Si pulsa 'n', se ejecuta git checkout ., devolviendo el árbol de trabajo a su estado inicial de forma impecable y sin dejar basura."
        )

        ArticleSectionHeader("5. El Flujo en Dos Fases: plan frente a run")

        ArticleParagraph(
            "Las funcionalidades de verdad no deben programarse a partir de prompts vagos de una línea. Nuestro CLI impone una disciplina profesional en dos etapas:"
        )

        BulletItem("Fase 1: Entrevista Técnica Previa (plan):", "Al ejecutar python -m agents_dev plan \"Añadir filtro por curso escolar\", spec_interviewer.py inicia una entrevista interactiva en la terminal, preguntando por contratos de repositorio, campos nulos y casos límite. No se cierra hasta que el desarrollador escribe expresamente OK o APROBADO, guardando la especificación formal en specs/<nombre_feature>.md.")
        BulletItem("Fase 2: Construcción Autónoma (run):", "Al ejecutar python -m agents_dev run --spec specs/<nombre_feature>.md, el bucle ReAct toma la especificación validada y la ejecuta hasta pasar compilación y tests.")
        BulletItem("Prórroga Interactiva de Turnos (+10 Pasos):", "Si una tarea compleja alcanza el límite configurado (25 iteraciones por defecto), el agente no se detiene abruptamente ni descarta el trabajo. Pregunta en la terminal: '¿Deseas concederle 10 pasos adicionales? (y/n) [y]'. Al pulsar Enter, el agente prosigue sin perder contexto acumulado.")

        CalloutBox {
            ArticleParagraph(
                "💡 Filosofía de Ingeniería: «Los agentes proponen, los compiladores y tests disponen, los humanos aprueban». La programación agéntica no consiste en sustituir el criterio del desarrollador, sino en automatizar la carga cognitiva de verificaciones repetitivas, sintaxis y ciclos de error de compilación, manteniendo al ingeniero firmemente al mando de la arquitectura y el propósito."
            )
        }
    }
}
