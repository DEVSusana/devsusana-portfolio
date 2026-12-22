package com.devsusana.portfolio.pages.posts.es

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/es/scaling-agentic-loop-subagents-swarm-evals")
@Composable
fun ScalingAgenticLoopSubagentsSwarmEvalsPageEs() {
    ArticleScaffold(
        title = "Escalando Nuestro Bucle Agéntico en Android: Subagentes Read-Only, Worktrees en Paralelo, MCP y Cuándo NO Compensa un Blind Reviewer",
        date = "2026-12-01",
        readingTime = "10 min de lectura",
        tags = listOf("Android", "Agentic Coding", "Python", "Git Worktrees", "MCP", "Evals"),
        isSpanish = true
    ) {
        ArticleSectionHeader("1. Cuando el Bucle de un Solo Agente se Queda Corto")

        ArticleParagraph(
            "En un artículo anterior conté cómo monté la primera versión de agents_dev/ para HomeTutorPro: un único bucle ReAct en Python capaz de leer archivos, aplicar parches quirúrgicos y lanzar Gradle hasta que el proyecto compila. Para tareas aisladas funciona muy bien. Pero en cuanto lo usas en features reales que cruzan Domain, Data y Presentation, aparecen tres problemas claros:"
        )

        BulletItem(
            boldLabel = "Contaminación de contexto:",
            text = "Cada archivo que el agente lee para entender cómo está montada una pantalla se queda pegado en el historial. En la iteración 12, el Builder arrastra miles de tokens de logs viejos de Gradle y código que ya no necesita, y empieza a fallar en los parches."
        )
        BulletItem(
            boldLabel = "Cuello de botella secuencial:",
            text = "Si trabajas sobre un único directorio, solo puedes ejecutar una tarea cada vez. No hay forma de paralelizar dos specs independientes sin pisarte el git status."
        )
        BulletItem(
            boldLabel = "Cambios a ciegas en el propio harness:",
            text = "Escribimos tests unitarios para los ViewModels de Android, pero tocamos expresiones regulares y reglas de validación en nuestros scripts de agentes sin ningún test que confirme que no hemos roto nada."
        )

        ArticleParagraph(
            "Estas últimas semanas he estado evolucionando agents_dev/ para atacar justo esos tres puntos, y también me he llevado alguna lección práctica sobre qué merece la pena pagar en tokens y qué no."
        )

        ArticleSectionHeader("2. Proteger la Ventana de Contexto con Subagentes Read-Only")

        ArticleParagraph(
            "Cuando un desarrollador prepara una tarea, abre 15 archivos para revisar convenciones, módulos de Hilt o consultas de Room. Si un LLM hace lo mismo dentro de su bucle principal, todo ese ruido se queda ocupando memoria durante el resto de la ejecución."
        )

        ArticleParagraph(
            "Para evitarlo, añadí SubagentRunner (agents_dev/core/subagent.py). Cuando el Builder necesita explorar una capa o pasar una auditoría estática, delega en un subagente ligero con historial propio y cero permisos de escritura:"
        )

        CodeSnippet(
            code = """
READ_ONLY_TOOL_NAMES = {"read_file", "list_files"}
READ_ONLY_SKILL_NAMES = {
    "check_hilt_bindings",
    "audit_architecture",
    "audit_security",
    "audit_refactoring",
    "design_tests",
    "audit_kdoc",
}

class SubagentRunner:
    def __init__(
        self,
        provider: BaseLLMProvider,
        max_iterations: int = 8,
        allow_audit_skills: bool = False,
    ):
        self.tools = [t for t in SYSTEM_TOOLS if t["name"] in READ_ONLY_TOOL_NAMES]
        if allow_audit_skills:
            self.tools += [t for t in SKILL_TOOLS if t["name"] in READ_ONLY_SKILL_NAMES]
        self._allowed_names = {t["name"] for t in self.tools}
            """.trimIndent(),
            language = "Python"
        )

        ArticleParagraph(
            "El subagente investiga en un máximo de 8 turnos, ejecuta comprobaciones de arquitectura o Hilt si hace falta, y devuelve un resumen concreto con las rutas exactas. El Builder recibe la información limpia sin cargar con archivos enteros en su historial."
        )

        ArticleSectionHeader("3. El Patrón Blind Reviewer — y el Matiz de No Pagar Modelos Caros Aquí")

        ArticleParagraph(
            "La segunda pieza es BlindReviewer (agents_dev/core/blind_reviewer.py). La idea sobre el papel es buena: quien escribe el código no debería ser quien lo aprueba, porque arrastra su propio sesgo de confirmación y todo el ruido de los intentos previos. Así que el Blind Reviewer arranca en un contexto limpio, sin herramientas de edición, viendo solo tres cosas: el contrato de la spec, la salida de los checks deterministas y el git diff."
        )

        ArticleParagraph(
            "Antes de llamar a ningún LLM, BlindReviewer pasa dos filtros deterministas en Python a coste cero:"
        )

        BulletItem(
            boldLabel = "Control de alcance (Scope Enforcement):",
            text = "Extrae las rutas permitidas de la sección '## 2. Alcance' de la spec y rechaza el cambio al instante si git status detecta archivos tocados fuera de ese límite."
        )
        BulletItem(
            boldLabel = "Comandos de verificación:",
            text = "Ejecuta los comandos de compilación o tests definidos en la spec. Si Gradle falla, devuelve FAIL sin gastar ni un token."
        )

        ArticleParagraph(
            "Solo si ambos filtros pasan, envía el diff al modelo para revisar criterios de aceptación y reglas de Clean Architecture."
        )

        CalloutBox {
            ArticleParagraph(
                "💡 La realidad sobre costes y modelos: Meter un Blind Reviewer con un modelo caro de última generación no tiene mucho sentido en la práctica. Los modelos potentes actuales ya razonan bien y, respaldados por Gradle y los tests, rara vez cometen errores tontos que vaya a pillar una segunda pasada igual de cara. Al final duplicas latencia y factura para ganar muy poco. Donde sí aporta valor es en sus barreras deterministas gratuitas (scope + compilación) y en el enrutamiento asimétrico: en AgenticEngine separé review_provider de provider para poder usar un modelo rápido y barato como revisor, o directamente desactivar la fase LLM (enable_blind_review=False) cuando el Builder ya corre con un modelo fiable."
            )
        }

        ArticleSectionHeader("4. Paralelismo Real con Git Worktrees y Detección de Solapamientos")

        ArticleParagraph(
            "En cuanto tus specs tienen el alcance bien acotado, puedes dar el salto a lanzar dos o tres tareas en paralelo. Hacerlo sobre la misma carpeta de trabajo es buscarse conflictos en Git, así que FeatureOrchestrator y SwarmOrchestrator (agents_dev/core/swarm.py) crean un git worktree hermano por cada spec."
        )

        ArticleParagraph(
            "El peligro obvio de paralelizar agentes es que dos specs toquen el mismo archivo, como el grafo de navegación o un módulo de Hilt. En vez de descubrir el desastre 20 minutos después al intentar hacer merge, SwarmOrchestrator comprueba los prefijos de alcance antes de arrancar:"
        )

        CodeSnippet(
            code = """
def detect_scope_overlaps(self, spec_files: List[str]) -> List[str]:
    helper = BlindReviewer(provider=None)  # Parser puro en Python, sin llamadas a LLM
    scopes = {
        spec: helper._extract_allowed_scope_paths(Path(spec).read_text(encoding="utf-8"))
        for spec in spec_files
    }
    overlaps = []
    spec_list = list(scopes.keys())
    for i in range(len(spec_list)):
        for j in range(i + 1, len(spec_list)):
            s1, s2 = spec_list[i], spec_list[j]
            for p1 in scopes[s1]:
                for p2 in scopes[s2]:
                    if p1 == p2 or p1.startswith(p2) or p2.startswith(p1):
                        overlaps.append(f"{s1} ({p1}) <-> {s2} ({p2})")
    return overlaps
            """.trimIndent(),
            language = "Python"
        )

        ArticleParagraph(
            "Si no hay solapamientos, cada worker corre en su hilo del ThreadPoolExecutor dentro de ../HomeTutorPro-wt-<slug> en la rama feat/<slug>. Cero colisiones en disco."
        )

        ArticleSectionHeader("5. Exponer Nuestras Reglas Locales vía MCP")

        ArticleParagraph(
            "Muchas de las comprobaciones que teníamos en Python —como verificar los bindings de Hilt en di/ o vigilar que ningún archivo pase de las 300 líneas que marca AGENTS.md— también son útiles cuando programo a mano desde el IDE. Para no duplicar scripts, monté un servidor MCP mínimo por stdio sin dependencias externas (agents_dev/mcp_server.py)."
        )

        ArticleParagraph(
            "Expone tres herramientas (check_hilt_bindings, check_code_metrics y list_specs) sobre JSON-RPC 2.0, de modo que cualquier cliente o editor compatible pueda consultar las mismas reglas del proyecto de forma nativa."
        )

        ArticleSectionHeader("6. Testear el Propio Sistema de Agentes: Evals Deterministas")

        ArticleParagraph(
            "Cada vez que ajustas una regex del parser de scope o cambias una condición en el revisor, puedes romper un filtro sin darte cuenta. Para evitar regresiones, añadí una pequeña suite de evaluación determinista (agents_dev/evals/eval_harness.py) con casos congelados en cases.json."
        )

        ComparisonTable(
            headers = listOf("Caso de Eval", "Qué Comprueba", "Comportamiento Esperado"),
            rows = listOf(
                listOf(
                    "Archivo modificado fuera de scope",
                    "El parser detecta una ruta no autorizada en el diff.",
                    "FAIL inmediato. NO se llama al LLM (0 tokens)."
                ),
                listOf(
                    "Fallo en Gradle o tests",
                    "El gate de verificación captura un exit code distinto de 0.",
                    "FAIL inmediato. NO se llama al LLM (0 tokens)."
                ),
                listOf(
                    "Diff limpio en scope + build verde",
                    "El flujo completo pasa filtros y evalúa criterios.",
                    "Se llama al LLM una vez; devuelve VERDICT: PASS."
                )
            )
        )

        ArticleParagraph(
            "El detalle clave es que cases.json no solo valida si el resultado final es PASS o FAIL, sino también expected_llm_called. Así nos aseguramos de que los cortocircuitos deterministas realmente cortan antes de gastar tokens."
        )

        ArticleSectionHeader("7. Conclusiones Prácticas")

        BulletItem(
            boldLabel = "Saca la exploración del historial principal:",
            text = "Los subagentes read-only son de las mejoras con mayor retorno. Un contexto limpio se traduce directamente en parches más precisos."
        )
        BulletItem(
            boldLabel = "No pagues modelos caros para revisar lo que ya compila y pasa tests:",
            text = "Los filtros deterministas de alcance y Gradle atrapan la gran mayoría de errores gratis. Si usas un Blind Reviewer con LLM, que sea con un modelo ligero o solo cuando el Builder use un modelo pequeño."
        )
        BulletItem(
            boldLabel = "Valida el paralelismo antes de lanzar procesos:",
            text = "Los git worktrees aíslan el disco, pero comprobar solapamientos de alcance antes de empezar te ahorra conflictos de merge después."
        )
    }
}
