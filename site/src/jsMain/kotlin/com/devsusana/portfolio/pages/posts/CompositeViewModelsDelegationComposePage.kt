package com.devsusana.portfolio.pages.posts

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/composite-viewmodels-delegation-jetpack-compose")
@Composable
fun CompositeViewModelsDelegationComposePage() {
    ArticleScaffold(
        title = "Composite ViewModels: Using Delegation to Kill the God ViewModel in Jetpack Compose",
        date = "2026-12-15",
        readingTime = "9 min read",
        tags = listOf("Android", "Jetpack Compose", "MVVM", "Clean Architecture", "Hilt", "Kotlin"),
        isSpanish = false
    ) {
        ArticleSectionHeader("1. How a God ViewModel Creeps Up on You")

        ArticleParagraph(
            "If you have been shipping Android apps for a few years, you already know how this goes. You start a simple detail screen: load an entity, show a form, wire up a save button. Your ViewModel is 120 lines long with 3 use cases. Clean, readable, easy to test."
        )

        ArticleParagraph(
            "Then real product requirements show up. In HomeTutorPro, the student detail screen (StudentDetailScreen) started out just like that: name, subject, and hourly rate. In practice, a private tutor opens a student's profile and expects to handle everything in one place without bouncing across four screens: checking and editing the pending balance, logging payments, starting or stopping a live class synced with the home widget, managing recurring schedules, bulk-creating time slots, adding one-off extra classes, and sharing PDFs."
        )

        ArticleParagraph(
            "Shove all of that into a single StudentDetailViewModel and you end up with a ~1,000-line class (in my actual codebase, adding up all the logic behind that screen comes to 966 lines of production code) and over 25 use cases crammed into one constructor. At that point, touching payment logic makes you nervous about breaking the schedule tab, and writing a unit test means setting up 40 lines of mocks before your first assertion."
        )

        ArticleSectionHeader("2. Why I Didn't Just Create One ViewModel per Tab")

        ArticleParagraph(
            "The knee-jerk reaction when a ViewModel grows too big is splitting it into multiple ViewModels—one per tab or section. I ruled that out quickly for this screen for three practical reasons:"
        )

        BulletItem(
            boldLabel = "Genuinely shared state:",
            text = "When creating a brand-new student (studentId == \"new\"), the record does not exist in Room yet. If the tutor adds schedules in the Schedules tab before hitting Save, those live in pendingSchedules and get persisted right after the student gets a real ID. Coordinating that across three separate ViewModels is asking for sync bugs."
        )
        BulletItem(
            boldLabel = "Screen-wide UI feedback:",
            text = "The loading indicator, success/error Snackbar messages, and active class session banner belong to the whole screen. Wiring cross-ViewModel communication via SharedFlows usually creates more noise than it removes."
        )
        BulletItem(
            boldLabel = "One source of truth for Compose:",
            text = "I want StudentDetailScreen to keep receiving a single StudentDetailState and dispatching a single onEvent(StudentDetailEvent). Compose should not care how the ViewModel is sliced behind the scenes."
        )

        ComparisonTable(
            headers = listOf("Approach", "Upside", "Where it hurts in production"),
            rows = listOf(
                listOf(
                    "Single God ViewModel",
                    "Zero indirection early on.",
                    "966+ lines, 25+ constructor params, painful test setup, and noisy PR diffs."
                ),
                listOf(
                    "One ViewModel per tab",
                    "Clear physical split in Compose.",
                    "Shared flows (new student creation, snackbars, active class timer) force awkward cross-ViewModel sync."
                ),
                listOf(
                    "Orchestrator ViewModel + Delegates",
                    "Single StateFlow and intact UDF, files under 300 lines, isolated unit tests per subdomain.",
                    "You need to watch out for concurrent updates to the shared MutableStateFlow (more on that below)."
                )
            )
        )

        ArticleSectionHeader("3. The Pattern: One Thin Orchestrator and Three Subdomain Delegates")

        ArticleParagraph(
            "The setup I use in HomeTutorPro requires no extra libraries or framework magic. StudentDetailViewModel stays in charge of lifecycle initialization, loading the student, and basic form editing. Everything that belongs to a distinct subdomain moves to an interface-backed delegate:"
        )

        BulletItem(
            boldLabel = "IStudentFinanceDelegate (273 lines, 10 use cases):",
            text = "Payment registration, atomic balance updates, starting/stopping live class sessions with the 15-minute billing rule, notifications, and widget refresh."
        )
        BulletItem(
            boldLabel = "IStudentScheduleDelegate (284 lines, 8 use cases):",
            text = "Loading schedules, single and bulk schedule creation, conflict detection, and one-off extra classes."
        )
        BulletItem(
            boldLabel = "IStudentResourceDelegate (111 lines, 3 use cases):",
            text = "Loading, sharing, and deleting PDF study resources per student."
        )

        ArticleParagraph(
            "With that split, StudentDetailViewModel sits at 298 lines and only injects 6 use cases of its own plus the 3 delegates. Every single file stays under the 300-line ceiling enforced in AGENTS.md. The constructor and event routing stay readable:"
        )

        CodeSnippet(
            code = """
@HiltViewModel
class StudentDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getStudentByIdUseCase: IGetStudentByIdUseCase,
    private val saveStudentUseCase: ISaveStudentUseCase,
    private val deleteStudentUseCase: IDeleteStudentUseCase,
    private val getCurrentUserUseCase: IGetCurrentUserUseCase,
    private val validateStudentUseCase: IValidateStudentUseCase,
    private val saveScheduleUseCase: ISaveScheduleUseCase,
    private val financeDelegate: IStudentFinanceDelegate,
    private val scheduleDelegate: IStudentScheduleDelegate,
    private val resourceDelegate: IStudentResourceDelegate,
    private val application: Application
) : ViewModel() {

    private val _state = MutableStateFlow(StudentDetailState())
    val state: StateFlow<StudentDetailState> = _state.asStateFlow()

    fun onEvent(event: StudentDetailEvent) {
        val student = _state.value.student ?: return
        when (event) {
            is StudentDetailEvent.RegisterPayment ->
                financeDelegate.registerPayment(
                    student.professorId, student.id, event.amount, event.type, _state, viewModelScope
                )
            is StudentDetailEvent.StartClass ->
                financeDelegate.startClass(
                    student.professorId, student.id, event.durationMinutes, _state, viewModelScope
                )
            is StudentDetailEvent.SaveSchedule ->
                scheduleDelegate.saveSchedule(
                    student.professorId, student.id, event.schedule, _state, viewModelScope
                )
            is StudentDetailEvent.ShareResource ->
                resourceDelegate.shareResource(
                    student.professorId, student.id, event.fileType, event.size, event.method, _state, viewModelScope
                )
            // ... remaining core profile events
        }
    }
}
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "One detail worth calling out: delegates never spin up their own CoroutineScope or hold parallel state. They receive viewModelScope and MutableStateFlow<StudentDetailState> from the ViewModel. When the user leaves the screen and the ViewModel is cleared, every coroutine launched by any delegate gets cancelled automatically via structured concurrency. No leaks."
        )

        ArticleSectionHeader("4. Hilt Wiring: @ViewModelScoped, Never @Singleton")

        ArticleParagraph(
            "Wiring the delegates in Hilt takes 25 lines in DelegateModule.kt. Each delegate sits behind an interface (making StudentDetailViewModelTest trivial to mock) and is scoped to the ViewModel:"
        )

        CodeSnippet(
            code = """
@Module
@InstallIn(ViewModelComponent::class)
abstract class DelegateModule {

    @Binds
    @ViewModelScoped
    abstract fun bindStudentFinanceDelegate(
        impl: StudentFinanceDelegate
    ): IStudentFinanceDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindStudentScheduleDelegate(
        impl: StudentScheduleDelegate
    ): IStudentScheduleDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindStudentResourceDelegate(
        impl: StudentResourceDelegate
    ): IStudentResourceDelegate
}
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "Using ViewModelComponent + @ViewModelScoped matters: instances are born with the screen and die with it. Even if your delegates are stateless today, tying their lifecycle to the ViewModel prevents someone from adding a temporary field tomorrow and accidentally leaking state between two different students."
        )

        ArticleSectionHeader("5. The Real Race Condition I Hit Sharing the StateFlow")

        ArticleParagraph(
            "No pattern is free of trade-offs, so here is a real bug I ran into. On init, StudentDetailViewModel collects the Room Flow from getStudentByIdUseCase(user.uid, studentId). Whenever the student row changes in SQLite, Room emits and the ViewModel updates _state."
        )

        ArticleParagraph(
            "When StudentFinanceDelegate called registerPaymentUseCase, Room updated the balance immediately. Because Room is reactive, the ViewModel's Flow sometimes emitted the already-updated student before the delegate resumed inside Result.Success. If the delegate computed state.value.student.pendingBalance - amount, it subtracted the payment twice in the UI."
        )

        CodeSnippet(
            code = """
override fun registerPayment(
    professorId: String,
    studentId: String,
    amount: Double,
    paymentType: PaymentType,
    state: MutableStateFlow<StudentDetailState>,
    scope: CoroutineScope
) {
    scope.launch {
        // Snapshot BEFORE writing to Room to prevent double-subtraction
        // if the reactive Room Flow in the ViewModel emits first.
        val studentBefore = state.value.student
        state.value = state.value.copy(isLoading = true)

        when (val result = registerPaymentUseCase(professorId, studentId, amount, paymentType)) {
            is Result.Success -> {
                val baseStudent = state.value.student ?: studentBefore
                val targetBalance = if (studentBefore != null) {
                    studentBefore.pendingBalance - amount
                } else {
                    baseStudent?.pendingBalance ?: 0.0
                }
                state.value = state.value.copy(
                    student = baseStudent?.copy(
                        pendingBalance = targetBalance,
                        lastPaymentDate = System.currentTimeMillis()
                    ),
                    isLoading = false,
                    successMessage = application.getString(
                        R.string.student_detail_success_payment_registered,
                        amount
                    )
                )
            }
            is Result.Error -> handlePaymentError(result.error, state)
        }
    }
}
            """.trimIndent(),
            language = "Kotlin"
        )

        CalloutBox {
            ArticleParagraph(
                "💡 One improvement I would make from day one next time: instead of passing MutableStateFlow<StudentDetailState> straight into the delegate and doing state.value = state.value.copy(...), pass an updateState: ((StudentDetailState) -> StudentDetailState) -> Unit lambda backed by _state.update { ... }. That avoids lost updates under concurrent coroutines and keeps Flow mutability encapsulated inside the ViewModel."
            )
        }

        ArticleSectionHeader("6. Where It Pays Off Most: Unit Testing")

        ArticleParagraph(
            "Before extracting delegates, testing a single billing rule meant instantiating the entire StudentDetailViewModel along with SavedStateHandle, user streams, schedules, resources, and validators that had zero relevance to the test. Now StudentFinanceDelegateTest wires up only its own dependencies, passes a plain MutableStateFlow and TestScope, and gets straight to the point:"
        )

        CodeSnippet(
            code = """
@Test
fun `registerPayment success updates student state with new balance`() = testScope.runTest {
    val state = MutableStateFlow(StudentDetailState(student = testStudent))
    coEvery {
        registerPaymentUseCase("prof1", "1", 63.0, PaymentType.EFFECTIVE)
    } returns Result.Success(Unit)

    delegate.registerPayment("prof1", "1", 63.0, PaymentType.EFFECTIVE, state, this)
    testDispatcher.scheduler.advanceUntilIdle()

    val updatedStudent = state.value.student!!
    assertEquals(0.0, updatedStudent.pendingBalance, 0.001)
}
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "Meanwhile, StudentDetailViewModelTest focuses on initialization, form validation, and verifying that events are routed to the right delegate—without duplicating 30 edge cases for payments or schedule conflicts."
        )

        ArticleSectionHeader("7. When to Use This (and When Not to Bother)")

        ArticleParagraph(
            "Do not blindly add delegates to every screen in your app. HomeTutorPro has plenty of smaller screens where a single 120-line ViewModel is completely fine and splitting it would just add boilerplate. For me, the trigger is simple:"
        )

        BulletItem(
            boldLabel = "Bloated constructor:",
            text = "Once a ViewModel passes 8–10 injected dependencies or crosses 300 lines, it is already juggling more than one job."
        )
        BulletItem(
            boldLabel = "Obvious subdomains on the same screen:",
            text = "If your sealed Event class naturally groups into clusters (finance, schedules, resources) that barely talk to each other, the delegate boundaries are already staring at you."
        )
        BulletItem(
            boldLabel = "Painful test setup:",
            text = "When your @Before block takes more lines than the actual test, your design is asking to be split."
        )

        ArticleParagraph(
            "At the end of the day, this is not about showing off a design pattern. It is about opening a file three months from now, understanding it in two minutes, and changing a payment rule without breaking the schedule tab."
        )
    }
}
