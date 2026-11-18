package com.devsusana.portfolio.pages.posts.es

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/es/recurring-schedules-delta-exception-sqlite")
@Composable
fun RecurringSchedulesDeltaExceptionSqlitePageEs() {
    ArticleScaffold(
        title = "Calendarios Recurrentes Infinitos sin Saturar SQLite: El Patrón Delta-Exception en Android y Clean Architecture",
        date = "2026-11-18",
        readingTime = "10 min de lectura",
        tags = listOf("Android", "Clean Architecture", "Room", "SQLite", "Algoritmos", "Kotlin"),
        isSpanish = true
    ) {
        ArticleSectionHeader("1. La Realidad de Producción: La Trampa de la Pre-Generación Masiva de Filas")

        ArticleParagraph(
            "Cualquier ingeniero de software que construye una aplicación de reservas, agendas o productividad en Android se enfrenta tarde o temprano al dilema de la recurrencia: Un usuario crea una clase o reunión recurrente 'todos los martes a las 17:00' de forma indefinida. ¿Cómo se almacena y consulta esto en una base de datos local SQLite / Room?"
        )

        ArticleParagraph(
            "La solución intuitiva y simplista en la que caen muchos desarrolladores es la Pre-Generación: en el momento en que el usuario guarda la regla recurrente, un bucle genera e inserta filas individuales en la base de datos para los próximos 6, 12 o 24 meses. Para un profesor particular que gestiona 20 alumnos con dos clases semanales, un solo año genera más de 2.080 filas en la base de datos. En 3 años, son más de 6.240 registros en SQLite."
        )

        ArticleParagraph(
            "Aunque 6.000 filas parezcan poco para un servidor o base de datos de escritorio, en un dispositivo móvil esto desencadena efectos secundarios críticos en rendimiento y arquitectura:"
        )

        BulletItem(
            boldLabel = "Bloqueos de escritura (Write Contention) y consumo de batería:",
            text = "Insertar miles de registros genera escrituras masivas en el journal de SQLite, degradando el almacenamiento flash y consumiendo ciclos innecesarios de batería en gamas medias y bajas."
        )
        BulletItem(
            boldLabel = "Efecto cascada en actualizaciones:",
            text = "Si un alumno cambia su clase fija de los martes a los miércoles, la app debe ejecutar un UPDATE masivo sobre cientos de filas futuras. Esto bloquea temporalmente la base de datos y puede causar bloqueos en el hilo principal (ANRs)."
        )
        BulletItem(
            boldLabel = "El problema del horizonte finito:",
            text = "La pre-generación es intrínsecamente limitada. Tarde o temprano necesitas un worker en segundo plano (WorkManager) que vaya 'rellenando' nuevos meses conforme avanza el tiempo, introduciendo fragilidad, lógica de sincronización redundante y errores de frontera."
        )

        ComparisonTable(
            headers = listOf("Dimensión", "Pre-Generación Ingenua (Row Explosion)", "Patrón Delta-Exception (Proyección)"),
            rows = listOf(
                listOf(
                    "Filas en SQLite (20 alumnos, 1 año)",
                    "~2.080+ filas concretas en disco.",
                    "Exactamente 20 filas base + excepciones delta puntuales."
                ),
                listOf(
                    "Crecimiento de la Base de Datos",
                    "Lineal O(N × semanas). Crece sin límite.",
                    "Constante O(S) para reglas + O(E) para excepciones ocasionales."
                ),
                listOf(
                    "Cambio Permanente de Horario",
                    "UPDATE / DELETE masivo sobre cientos de registros.",
                    "Un único UPDATE de 1 fila en la tabla de horarios base."
                ),
                listOf(
                    "Cambios Puntuales (Festivos, Cancelaciones)",
                    "Modifica o borra filas pregeneradas, destruyendo la intención recurrente histórica.",
                    "Inserta una excepción delta aislada sin alterar la regla recurrente base."
                ),
                listOf(
                    "Impacto en CPU y Memoria",
                    "Operaciones pesadas de disco y WorkManager de relleno continuo.",
                    "Proyección puramente en memoria y CPU mediante Dispatchers.Default."
                )
            )
        )

        ArticleSectionHeader("2. La Solución Arquitectónica: Plantillas Invariantes vs. Excepciones Delta")

        ArticleParagraph(
            "En HomeTutorPro resolvimos este reto aplicando un principio estricto de separación de responsabilidades: el Horario Base Recurrente representa la regla fija infinita, mientras que las Excepciones de Horario representan las desviaciones puntuales en fechas específicas."
        )

        ArticleParagraph(
            "Bajo este paradigma, la base de datos únicamente persiste las reglas maestras y los deltas. La cuadrícula de calendario que ve el usuario no existe en la base de datos: es una proyección dinámica en memoria calculada exclusivamente para la ventana de tiempo que el usuario está viendo (la semana o el mes actual):"
        )

        CodeSnippet(
            code = """
// 1. Regla recurrente pura (Plantilla perpetua)
data class Schedule(
    val id: String = "",
    val studentId: String = "",
    val professorId: String = "",
    val dayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val startTime: String = "09:00", // Formato: HH:mm
    val endTime: String = "10:00",
    val isCompleted: Boolean = false,
    val completedDate: Long? = null
)

// 2. Tipos de Excepción: Desviaciones puntuales sobre la plantilla
enum class ExceptionType {
    CANCELLED,    // Clase cancelada para esta fecha (libera el hueco)
    RESCHEDULED,  // Clase movida a otra hora o día en esta ocurrencia
    EXTRA         // Clase adicional puntual para esta fecha específica
}

// 3. Registro delta aislado
data class ScheduleException(
    val id: String = "",
    val studentId: String = "",
    val professorId: String = "",
    val date: Long = 0L,                 // Timestamp epoch de la fecha puntual
    val type: ExceptionType = ExceptionType.CANCELLED,
    val originalScheduleId: String = "", // Puntero foráneo a la regla recurrente
    val newStartTime: String = "",       // Horario reubicado
    val newEndTime: String = "",
    val newDayOfWeek: DayOfWeek? = null, // Permite mover la clase a otro día de la semana
    val reason: String = ""
)
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "Fíjate en la pureza de Clean Architecture: estas entidades de dominio no tienen imports del SDK de Android, ni anotaciones de Room, ni dependencias de frameworks. Expresan la verdad matemática del negocio."
        )

        ArticleSectionHeader("3. El Motor de Proyección en Memoria: GenerateCalendarOccurrencesUseCase")

        ArticleParagraph(
            "¿Cómo transformamos un puñado de plantillas recurrentes y excepciones delta en una agenda visual fluida? Aquí es donde los casos de uso brillan. En lugar de forzar a SQLite a hacer cálculos de fechas mediante subconsultas complejas, delegamos la proyección a un caso de uso puro que se ejecuta en Dispatchers.Default sin bloquear la interfaz:"
        )

        CodeSnippet(
            code = """
class GenerateCalendarOccurrencesUseCase @Inject constructor() : IGenerateCalendarOccurrencesUseCase {

    override suspend fun invoke(
        students: List<StudentSummary>,
        schedules: List<Schedule>,
        exceptions: List<ScheduleException>,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<CalendarOccurrence> = withContext(Dispatchers.Default) {
        val allOccurrences = mutableListOf<CalendarOccurrence>()

        // 1. Indexar excepciones en mapa O(1) con clave compuesta
        val exceptionsMap = exceptions.groupBy { 
            "${'$'}{it.studentId}_${'$'}{it.originalScheduleId}_${'$'}{it.date}"
        }
        val consumedExceptionIds = mutableSetOf<String>()
        val studentsMap = students.associateBy { it.id }

        // 2. Proyectar reglas recurrentes en la ventana temporal [startDate, endDate]
        schedules.forEach { schedule ->
            val student = studentsMap[schedule.studentId]
            if (student != null && student.isActive) {
                var currentDate = startDate
                while (!currentDate.isAfter(endDate)) {
                    if (currentDate.dayOfWeek == schedule.dayOfWeek) {
                        val dateTimestamp = currentDate.atStartOfDay(ZoneId.systemDefault())
                            .toInstant().toEpochMilli()
                        val key = "${'$'}{student.id}_${'$'}{schedule.id}_${'$'}dateTimestamp"
                        val exception = exceptionsMap[key]?.firstOrNull()

                        if (exception != null && exception.id.isNotEmpty()) {
                            consumedExceptionIds.add(exception.id)
                        }

                        // Proyectar ocurrencia combinando la regla base con su excepción (si existe)
                        allOccurrences.add(
                            CalendarOccurrence(schedule, student, exception, currentDate)
                        )
                    }
                    currentDate = currentDate.plusDays(1)
                }
            }
        }

        // 3. Incorporar excepciones independientes (clases EXTRA o RESCHEDULED a otro día)
        exceptions.filter { 
            it.type == ExceptionType.EXTRA || 
            (it.type == ExceptionType.RESCHEDULED && 
             it.newStartTime.isNotBlank() && 
             (!consumedExceptionIds.contains(it.id) || 
              (it.newDayOfWeek != null && it.newDayOfWeek != schedules.find { s -> s.id == it.originalScheduleId }?.dayOfWeek)))
        }.forEach { exception ->
            val student = studentsMap[exception.studentId]
            if (student != null && student.isActive) {
                val origDate = Instant.ofEpochMilli(exception.date)
                    .atZone(ZoneId.systemDefault()).toLocalDate()
                val targetDate = if (exception.newDayOfWeek != null && exception.newDayOfWeek != origDate.dayOfWeek) {
                    val diff = (exception.newDayOfWeek.value - origDate.dayOfWeek.value).toLong()
                    origDate.plusDays(diff)
                } else origDate

                if (!targetDate.isBefore(startDate) && !targetDate.isAfter(endDate)) {
                    val virtualSchedule = Schedule(
                        id = if (exception.type == ExceptionType.EXTRA) "EXTRA_${'$'}{exception.id}" else "RESCHEDULED_${'$'}{exception.id}",
                        studentId = student.id,
                        dayOfWeek = exception.newDayOfWeek ?: targetDate.dayOfWeek,
                        startTime = exception.newStartTime,
                        endTime = exception.newEndTime
                    )
                    allOccurrences.add(CalendarOccurrence(virtualSchedule, student, exception, targetDate))
                }
            }
        }

        // 4. Devolver lista ordenada por fecha y hora de inicio
        allOccurrences.sortedWith(
            compareBy<CalendarOccurrence> { it.date }.thenBy { it.startTime }
        )
    }
}
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "Este algoritmo es ultrarrápido: proyectar una ventana de 7 días o 30 días con 50 horarios tarda menos de 2 milisegundos en un procesador móvil moderno. Y lo mejor de todo: la base de datos se mantiene absolutamente limpia."
        )

        ArticleSectionHeader("4. Liberación Dinámica de Huecos (isFreeSlot): Cancelaciones que No Destruyen la Agenda")

        ArticleParagraph(
            "En el mundo real de las clases particulares, cuando un alumno cancela su clase de un viernes concreto por enfermedad, el profesor no quiere borrar el horario recurrente del alumno para siempre. Solo quiere marcar ese viernes como cancelado y, fundamentalmente: **liberar ese hueco para que otro alumno pueda aprovecharlo para una clase de refuerzo**."
        )

        ArticleParagraph(
            "Como las excepciones son deltas aislados, nuestro modelo de dominio resuelve esto de forma natural:"
        )

        BulletItem(
            boldLabel = "Liberación del hueco original (isFreeSlot):",
            text = "Cuando una ocurrencia tiene una excepción CANCELLED o RESCHEDULED, la capa de presentación marca ese bloque horario como libre. Las semanas siguientes permanecen intactas."
        )
        BulletItem(
            boldLabel = "Clases puntuales de reemplazo (EXTRA):",
            text = "El profesor puede asignar una clase puntual en ese hueco liberado con el identificador 'EXTRA'. Aparecerá en el calendario únicamente esa semana sin modificar la ficha del alumno."
        )
        BulletItem(
            boldLabel = "Deshacer instantáneo (Undo):",
            text = "Si el alumno avisa de que finalmente sí puede dar la clase, revertir la cancelación es tan simple como eliminar la fila de la excepción: DELETE FROM schedule_exceptions WHERE id = :id. La clase recurrente vuelve a emerger automáticamente."
        )

        ArticleSectionHeader("5. Detección de Conflictos en Memoria: La Fórmula de Solapamiento")

        ArticleParagraph(
            "Antes de permitir guardar un nuevo horario o mover una clase con RESCHEDULED, el sistema debe comprobar que el tramo solicitado no choca con otra clase existente. Tratar de resolver esto con SQL puro mediante comparaciones de texto ('17:30' vs '18:15') es una fuente inagotable de errores."
        )

        ArticleParagraph(
            "En HomeTutorPro, la detección de conflictos está encapsulada en un caso de uso de dominio independiente (CheckScheduleConflictUseCase):"
        )

        CodeSnippet(
            code = """
class CheckScheduleConflictUseCase @Inject constructor() : ICheckScheduleConflictUseCase {

    override operator fun invoke(newSchedule: Schedule, existingSchedules: List<Schedule>): Boolean {
        return existingSchedules.any { existing ->
            if (existing.id == newSchedule.id && existing.id.isNotEmpty()) return@any false
            
            existing.dayOfWeek == newSchedule.dayOfWeek &&
            areTimesOverlapping(existing.startTime, existing.endTime, newSchedule.startTime, newSchedule.endTime)
        }
    }

    /**
     * Comprueba si dos intervalos semiabiertos [start1, end1) y [start2, end2) se solapan.
     * Fórmula: max(start1, start2) < min(end1, end2)
     */
    private fun areTimesOverlapping(start1: String, end1: String, start2: String, end2: String): Boolean {
        return try {
            val s1 = timeToMinutes(start1)
            val e1 = timeToMinutes(end1)
            val s2 = timeToMinutes(start2)
            val e2 = timeToMinutes(end2)
            
            kotlin.math.max(s1, s2) < kotlin.math.min(e1, e2)
        } catch (_: Exception) {
            false
        }
    }

    private fun timeToMinutes(time: String): Int {
        val parts = time.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }
}
            """.trimIndent(),
            language = "Kotlin"
        )

        CalloutBox {
            ArticleParagraph(
                "💡 Clave Matemática: La condición max(s1, s2) < min(e1, e2) es la forma más elegante de validar colisiones temporales. Gestiona a la perfección las clases consecutivas: si una clase termina a las 17:00 y la siguiente empieza a las 17:00, max(16:00, 17:00) = 17:00, que NO es estrictamente menor que min(17:00, 18:00) = 17:00. Resultado: no hay solapamiento y se permite guardar sin falsos positivos."
            )
        }

        ArticleSectionHeader("6. Esquema de Base de Datos en Room e Índices")

        ArticleParagraph(
            "Para soportar este modelo en SQLite mediante Room, solo necesitamos dos entidades ultraligeras, indexadas estratégicamente para que las consultas por ventana temporal sean instantáneas:"
        )

        CodeSnippet(
            code = """
@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = StudentEntity::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("studentId"),
        Index("dayOfWeek") // Esencial para la proyección semanal rápida
    ]
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val dayOfWeek: Int, // 1 = Lunes .. 7 = Domingo
    val startTime: String,
    val endTime: String,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null
)

@Entity(
    tableName = "schedule_exceptions",
    indices = [
        Index("studentId"),
        Index("date"), // Filtrado rápido para el mes o semana actual
        Index(value = ["studentId", "originalScheduleId", "date"], unique = true)
    ]
)
data class ScheduleExceptionEntity(
    @PrimaryKey val id: String,
    val studentId: Long,
    val date: Long,
    val type: String, // "CANCELLED", "RESCHEDULED", "EXTRA"
    val originalScheduleId: Long?,
    val newStartTime: String?,
    val newEndTime: String?,
    val newDayOfWeek: Int?,
    val reason: String
)
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleSectionHeader("7. Conclusiones y Aprendizajes de Arquitectura")

        BulletItem(
            boldLabel = "No guardes en disco lo que puedes proyectar en memoria:",
            text = "La recurrencia no es un dato estático que deba rellenar tu base de datos; es una regla computable. Mantener la base de datos pequeña asegura que tu app vuele incluso tras años de uso continuado."
        )
        BulletItem(
            boldLabel = "Preserva la intención histórica mediante deltas:",
            text = "Modificar un registro recurrente para registrar un festivo destruye la regla original. El patrón Delta-Exception te da soporte para cancelaciones, reprogramaciones y deshacer cambios sin esfuerzo."
        )
        BulletItem(
            boldLabel = "Clean Architecture aísla la complejidad temporal:",
            text = "Toda la lógica de proyección vive en un Use Case de dominio puro que corre en Dispatchers.Default. Ni Room sufre por la aritmética de fechas, ni la UI se congela calculando calendarios."
        )

        CalloutBox {
            ArticleParagraph(
                "🚀 Conclusión: Al abandonar la pregeneración ingenua y adoptar el patrón Delta-Exception, HomeTutorPro consigue agendas infinitas, consultas de calendario en menos de 2 milisegundos y cero tareas de mantenimiento en segundo plano. Esta es la diferencia entre un código que funciona en un tutorial y un sistema diseñado para escalar en producción real."
            )
        }
    }
}
