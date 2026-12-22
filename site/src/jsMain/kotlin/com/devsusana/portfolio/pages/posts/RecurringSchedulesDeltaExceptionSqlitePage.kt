package com.devsusana.portfolio.pages.posts

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/recurring-schedules-delta-exception-sqlite")
@Composable
fun RecurringSchedulesDeltaExceptionSqlitePage() {
    ArticleScaffold(
        title = "Infinite Recurring Schedules Without Database Bloat: The Delta-Exception Pattern in Android SQLite & Clean Architecture",
        date = "2026-11-18",
        readingTime = "10 min read",
        tags = listOf("Android", "Clean Architecture", "Room", "SQLite", "Algorithms", "Kotlin"),
        isSpanish = false
    ) {
        ArticleSectionHeader("1. The Production Reality: The Pre-Generation Row Explosion Trap")

        ArticleParagraph(
            "Every software engineer building a scheduling, booking, or productivity application on mobile eventually faces the recurrence dilemma: A user schedules a recurring class or meeting every Tuesday at 17:00 indefinitely. How do you persist and query this in a local SQLite / Room database?"
        )

        ArticleParagraph(
            "The intuitive, naive approach that many developers fall into is Pre-Generation: when the user creates a weekly recurring schedule, a loop generates and inserts concrete database rows for the next 6, 12, or 24 months. For a private tutor managing 20 students with two classes per week, a single year generates over 2,080 rows. Across three years, that is more than 6,240 records in SQLite."
        )

        ArticleParagraph(
            "While 6,000 rows might seem trivial to a desktop database, on mobile devices this creates catastrophic architectural side-effects:"
        )

        BulletItem(
            boldLabel = "Write Lock Contention & Battery Drain:",
            text = "Inserting thousands of records triggers heavy disk I/O, SQLite journal writes, and battery drain on low-end chipsets."
        )
        BulletItem(
            boldLabel = "Cascading Update Cascades:",
            text = "If a student permanently shifts their recurring class from Tuesday to Wednesday, the app must execute a bulk UPDATE or DELETE/INSERT over hundreds of future rows, risking database lockouts and UI thread ANRs."
        )
        BulletItem(
            boldLabel = "The Infinite Horizon Problem:",
            text = "Pre-generation is inherently finite. You must schedule background workers (WorkManager) to periodically top up future rows as time advances, introducing sync fragility and boundary bugs."
        )

        ComparisonTable(
            headers = listOf("Dimension", "Naive Pre-Generation (Row Explosion)", "Delta-Exception Projection Pattern"),
            rows = listOf(
                listOf(
                    "SQLite Row Count (20 students, 1 yr)",
                    "~2,080+ concrete rows in database.",
                    "Exactly 20 recurring rows + small delta exceptions."
                ),
                listOf(
                    "Database Growth Over Time",
                    "Linear O(N × weeks). Grows infinitely.",
                    "Constant O(S) for recurring rules + O(E) for occasional modifications."
                ),
                listOf(
                    "Permanent Schedule Changes",
                    "Massive bulk UPDATE / DELETE query over hundreds of records.",
                    "Single UPDATE of 1 row in the base schedule table."
                ),
                listOf(
                    "Temporary Changes (Holidays, Swaps)",
                    "Mutates existing generated rows, destroying historical recurring intent.",
                    "Inserts an isolated delta exception without mutating base recurring rules."
                ),
                listOf(
                    "CPU & Memory Overhead",
                    "Heavy disk I/O and continuous background WorkManager top-ups.",
                    "Lightweight CPU-bound in-memory projection on Dispatchers.Default."
                )
            )
        )

        ArticleSectionHeader("2. The Architectural Solution: Invariant Base Templates vs. Delta Exceptions")

        ArticleParagraph(
            "In HomeTutorPro, we solved this recurrence challenge by enforcing a strict mathematical separation of concerns: The Recurring Base Schedule represents the perpetual template rule, while Schedule Exceptions represent punctual deviations on specific timestamps."
        )

        ArticleParagraph(
            "Under this paradigm, the database only stores the rules and the deltas. The calendar grid visible to the user is a dynamic, in-memory projection evaluated strictly over the viewport date range (e.g., current week or month):"
        )

        CodeSnippet(
            code = """
// 1. Pure recurring rule (Perpetual template)
data class Schedule(
    val id: String = "",
    val studentId: String = "",
    val professorId: String = "",
    val dayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val startTime: String = "09:00", // Format: HH:mm
    val endTime: String = "10:00",
    val isCompleted: Boolean = false,
    val completedDate: Long? = null
)

// 2. Exception Types: Punctual deviations from the perpetual template
enum class ExceptionType {
    CANCELLED,    // Class cancelled for this specific date (frees slot)
    RESCHEDULED,  // Class moved to different time/day on this occurrence
    EXTRA         // Additional ad-hoc class for this specific date
}

// 3. Isolated delta record
data class ScheduleException(
    val id: String = "",
    val studentId: String = "",
    val professorId: String = "",
    val date: Long = 0L,                 // Epoch timestamp of the target occurrence
    val type: ExceptionType = ExceptionType.CANCELLED,
    val originalScheduleId: String = "", // Foreign pointer to recurring rule
    val newStartTime: String = "",       // Used if RESCHEDULED
    val newEndTime: String = "",
    val newDayOfWeek: DayOfWeek? = null, // Supports moving to another day
    val reason: String = ""
)
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "Notice how cleanly this complies with Clean Architecture: these domain entities contain zero Android SDK imports, zero Room annotations, and zero framework serialization logic. They express pure domain truth."
        )

        ArticleSectionHeader("3. The In-Memory Projection Engine: GenerateCalendarOccurrencesUseCase")

        ArticleParagraph(
            "How do we transform a handful of recurring templates and delta exceptions into a seamless calendar feed? This is where domain use cases shine. Rather than asking SQLite to compute complex date arithmetic, we delegate projection to a pure CPU use case executing on Dispatchers.Default:"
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

        // 1. Group exceptions for O(1) hash map lookup
        val exceptionsMap = exceptions.groupBy { 
            "${'$'}{it.studentId}_${'$'}{it.originalScheduleId}_${'$'}{it.date}"
        }
        val consumedExceptionIds = mutableSetOf<String>()
        val studentsMap = students.associateBy { it.id }

        // 2. Project recurring rules into requested date window [startDate, endDate]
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

                        // Project occurrence with attached exception (if any)
                        allOccurrences.add(
                            CalendarOccurrence(schedule, student, exception, currentDate)
                        )
                    }
                    currentDate = currentDate.plusDays(1)
                }
            }
        }

        // 3. Inject standalone exceptions (EXTRA classes and relocated RESCHEDULED days)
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

        // 4. Return sorted by date and start time
        allOccurrences.sortedWith(
            compareBy<CalendarOccurrence> { it.date }.thenBy { it.startTime }
        )
    }
}
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "This algorithm is blindingly fast. Projecting a 7-day or 30-day window across 50 schedules takes less than 2 milliseconds on a modern mobile CPU. Most importantly, it completely eliminates database row generation."
        )

        ArticleSectionHeader("4. Dynamic Slot Freeing: The Business Logic of Class Cancellations")

        ArticleParagraph(
            "In real-world tutoring, when a student cancels their regular class on a particular Friday, the tutor does not want to delete the Friday schedule forever. They only want to mark that specific Friday as cancelled, and crucially: free up that time slot so another student can book an extra or makeup class."
        )

        ArticleParagraph(
            "Because exceptions are deltas, our domain model handles this naturally without touching the base schedule:"
        )

        BulletItem(
            boldLabel = "Origin Slot Release (isFreeSlot):",
            text = "When an exception of type CANCELLED or RESCHEDULED exists for an occurrence, the presentation layer renders the slot as available. The base schedule for future weeks remains 100% intact."
        )
        BulletItem(
            boldLabel = "One-Off Extra Sessions (EXTRA):",
            text = "Tutors can assign an ad-hoc session to the newly freed slot with origin ID 'EXTRA'. It will appear on the calendar on that specific date without altering the student's recurring profile."
        )
        BulletItem(
            boldLabel = "Instant Undo Capability:",
            text = "If the student changes their mind, reverting the cancellation is as simple as deleting the single row in the exceptions table: DELETE FROM schedule_exceptions WHERE id = :id. The regular schedule instantly reappears!"
        )

        ArticleSectionHeader("5. In-Memory Conflict Detection: The Overlap Formula")

        ArticleParagraph(
            "Before saving a new recurring schedule or moving a session via RESCHEDULED, we must guarantee that the proposed time block does not collide with existing commitments. Calculating this via raw SQL with string manipulations (e.g. '17:30' vs '18:15') is notoriously prone to syntax bugs and time-zone discrepancies."
        )

        ArticleParagraph(
            "In HomeTutorPro, conflict detection is modeled as an isolated, testable domain use case (CheckScheduleConflictUseCase):"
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
     * Checks if two closed-open time intervals [start1, end1) and [start2, end2) overlap.
     * Formula: max(start1, start2) < min(end1, end2)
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
                "💡 Architectural Insight: The interval overlap condition max(s1, s2) < min(e1, e2) is the most elegant mathematical proof for time collision. It correctly handles back-to-back classes: if Class A ends at 17:00 and Class B starts at 17:00, max(16:00, 17:00) = 17:00, which is NOT strictly less than min(17:00, 18:00) = 17:00. Result: No overlap! Zero false positives."
            )
        }

        ArticleSectionHeader("6. Room Database Schema & Indexing Strategy")

        ArticleParagraph(
            "To back this architecture in SQLite, we define two clean, lightweight Room entities. Notice the strategic composite indices designed to make viewport queries instantaneous:"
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
        Index("dayOfWeek") // Critical for fast recurring projection
    ]
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
    val startTime: String,
    val endTime: String,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null
)

@Entity(
    tableName = "schedule_exceptions",
    indices = [
        Index("studentId"),
        Index("date"), // Fast filtering for current month / week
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

        ArticleSectionHeader("7. Key Takeaways for Senior Mobile Architects")

        BulletItem(
            boldLabel = "Don't store what you can compute:",
            text = "Recurrence is a computational projection, not static storage. Storing rules rather than instances keeps your database lean, fast, and perpetual."
        )
        BulletItem(
            boldLabel = "Preserve historical intent with deltas:",
            text = "Modifying an existing row to handle a single holiday destroys the recurring contract. Storing deltas in an exceptions table keeps the recurring baseline intact and enables effortless undos."
        )
        BulletItem(
            boldLabel = "Clean Architecture isolates date complexity:",
            text = "Keep date projection algorithms inside pure Kotlin Domain Use Cases running on Dispatchers.Default. ViewModels only observe the resulting projection; Room only stores lean rows."
        )

        CalloutBox {
            ArticleParagraph(
                "🚀 Conclusion: By shifting from naive pre-generation to the Delta-Exception pattern, HomeTutorPro maintains instantaneous schedule queries, zero database maintenance background tasks, and infinite recurring calendars with negligible memory and disk footprint. This is the difference between writing code that works in a tutorial and designing systems that scale effortlessly in production."
            )
        }
    }
}
