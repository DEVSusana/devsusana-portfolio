package com.devsusana.portfolio.pages.posts.es

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/es/composite-viewmodels-delegation-jetpack-compose")
@Composable
fun CompositeViewModelsDelegationComposePageEs() {
    ArticleScaffold(
        title = "Composite ViewModels: usar Delegation para no acabar con un God ViewModel en Jetpack Compose",
        date = "2026-12-15",
        readingTime = "9 min de lectura",
        tags = listOf("Android", "Jetpack Compose", "MVVM", "Clean Architecture", "Hilt", "Kotlin"),
        isSpanish = true
    ) {
        ArticleSectionHeader("1. Cómo nace un God ViewModel sin que te des cuenta")

        ArticleParagraph(
            "Si llevas unos años haciendo Android, esta historia te suena fijo. Arrancas una pantalla de detalle sencilla: cargas una entidad, pintas un formulario, metes un botón de guardar. Tu ViewModel tiene 120 líneas y 3 casos de uso. Todo limpio, todo feliz."
        )

        ArticleParagraph(
            "Luego llega el producto real. En HomeTutorPro, la ficha de un alumno (StudentDetailScreen) empezó siendo eso: nombre, asignatura y precio por hora. Pero claro, un profesor particular entra en la ficha de un alumno y quiere hacerlo todo ahí sin ir saltando por media app: ver y editar el saldo pendiente, registrar pagos, arrancar o parar una clase en directo sincronizada con el widget, gestionar horarios recurrentes, añadir clases en bloque o clases extra sueltas, y compartir PDFs con notas."
        )

        ArticleParagraph(
            "Si metes todo eso en un único StudentDetailViewModel, acabas con un monstruo de casi 1.000 líneas (en mi caso concreto, sumando la lógica actual de esa pantalla, serían 966 líneas de código de producción) y más de 25 casos de uso en el constructor. A partir de ahí, cada vez que tocas algo de pagos tiemblas por si rompes la pestaña de horarios, y montar un test unitario se convierte en escribir 40 líneas de mocks antes del primer assert."
        )

        ArticleSectionHeader("2. Por qué descarté montar un ViewModel por pestaña")

        ArticleParagraph(
            "La primera reacción cuando un ViewModel engorda suele ser partirlo en varios ViewModels, uno por pestaña o sección. Yo lo descarté rápido para esta pantalla por tres motivos muy prácticos:"
        )

        BulletItem(
            boldLabel = "Estado compartido de verdad:",
            text = "Cuando creas un alumno nuevo (studentId == \"new\"), todavía no existe en Room. Si el profesor añade horarios en la pestaña de horarios antes de pulsar Guardar, esos horarios se quedan como pendingSchedules y se persisten en cadena en cuanto el alumno recibe su ID real. Tener eso repartido entre tres ViewModels es buscarse problemas de sincronización."
        )
        BulletItem(
            boldLabel = "Feedback global de pantalla:",
            text = "El spinner de carga, el Snackbar de error o éxito y el estado de sesión activa son únicos para toda la pantalla. Coordinar eventos de UI entre varios ViewModels suele acabar en SharedFlows de comunicación que ensucian más de lo que limpian."
        )
        BulletItem(
            boldLabel = "Una única fuente de verdad para Compose:",
            text = "Quiero que StudentDetailScreen siga recibiendo un solo StudentDetailState y despachando un solo onEvent(StudentDetailEvent). Si la UI ni se entera de cómo está troceado el ViewModel por detrás, mejor."
        )

        ComparisonTable(
            headers = listOf("Enfoque", "Ventaja", "Dónde duele en producción"),
            rows = listOf(
                listOf(
                    "Un solo God ViewModel",
                    "Cero indirección al principio.",
                    "966+ líneas, 25+ use cases en el constructor, tests eternos y diffs imposibles de revisar."
                ),
                listOf(
                    "Un ViewModel por pestaña",
                    "Separación física clara en Compose.",
                    "Sincronizar estado compartido (alta de alumno, snackbars, sesiones activas) mete acoplamiento artificial."
                ),
                listOf(
                    "ViewModel orquestador + Delegates",
                    "Un único StateFlow y UDF intacto, con archivos < 300 líneas y tests aislados por bloque.",
                    "Hay que tener cuidado con concurrencia si dos flujos tocan el mismo MutableStateFlow (lo vemos abajo)."
                )
            )
        )

        ArticleSectionHeader("3. El patrón: un orquestador delgado y tres delegados por subdominio")

        ArticleParagraph(
            "La solución que tengo en HomeTutorPro no tiene magia rara ni librerías extra: el StudentDetailViewModel se queda como orquestador del ciclo de vida, la carga inicial del alumno y la edición básica de la ficha. Todo lo que pertenece a un subdominio propio sale a un delegado con interfaz:"
        )

        BulletItem(
            boldLabel = "IStudentFinanceDelegate (273 líneas, 10 use cases):",
            text = "Registro de pagos, actualización atómica de saldo, inicio/parada de sesiones de clase con la regla de los 15 minutos, notificaciones y refresco del widget."
        )
        BulletItem(
            boldLabel = "IStudentScheduleDelegate (284 líneas, 8 use cases):",
            text = "Carga de horarios, guardado individual y en bloque, detección de conflictos y creación de clases extra."
        )
        BulletItem(
            boldLabel = "IStudentResourceDelegate (111 líneas, 3 use cases):",
            text = "Carga, compartido y borrado de recursos PDF del alumno."
        )

        ArticleParagraph(
            "Con esto, StudentDetailViewModel se queda en 298 líneas y solo inyecta 6 casos de uso propios más los 3 delegados. Ningún archivo pasa del límite de 300 líneas que tengo fijado en AGENTS.md. El constructor y el enrutado de eventos quedan así de legibles:"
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
            // ... resto de eventos de la ficha base
        }
    }
}
            """.trimIndent(),
            language = "Kotlin"
        )

        ArticleParagraph(
            "Fíjate en un detalle importante: los delegados no crean su propio CoroutineScope ni guardan estado paralelo. Reciben el viewModelScope y el MutableStateFlow<StudentDetailState> desde el ViewModel. Así, cuando el usuario sale de la pantalla y el ViewModel se destruye, todas las corrutinas de todos los delegados se cancelan automáticamente con structured concurrency. Cero leaks."
        )

        ArticleSectionHeader("4. Inyección con Hilt: @ViewModelScoped, nunca @Singleton")

        ArticleParagraph(
            "El cableado con Hilt ocupa literalmente 25 líneas en DelegateModule.kt. Cada delegado implementa su interfaz (para poder mockearlo fácil en StudentDetailViewModelTest) y va anotado con @ViewModelScoped:"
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
            "Usar ViewModelComponent + @ViewModelScoped es clave: las instancias nacen con la pantalla y mueren con ella. Aunque hoy los delegados sean prácticamente stateless, dejar el scope atado al ViewModel evita que mañana alguien meta una caché temporal en un delegado y acabe filtrando datos de un alumno a otro."
        )

        ArticleSectionHeader("5. El bug real que me comí compartiendo el StateFlow")

        ArticleParagraph(
            "Este patrón no es perfecto y conviene contar también dónde muerde. En StudentDetailViewModel, al abrir la pantalla me suscribo al Flow de Room de getStudentByIdUseCase(user.uid, studentId). Cada vez que cambia algo del alumno en base de datos, Room emite y el ViewModel actualiza _state."
        )

        ArticleParagraph(
            "¿Qué pasó al registrar un pago desde StudentFinanceDelegate? El delegado llamaba a registerPaymentUseCase, que actualizaba el saldo en Room. Como Room es reactivo, a veces el Flow del ViewModel emitía el alumno ya con el saldo restado antes de que la corrutina del delegado terminara su bloque Result.Success. Si el delegado hacía state.value.student.pendingBalance - amount, ¡restaba el pago dos veces en pantalla!"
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
        // Snapshot ANTES de escribir en Room para evitar doble resta
        // si el Flow reactivo del ViewModel emite antes de volver aquí.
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
                "💡 Mejora que aplicaría hoy desde el día uno: en vez de pasar MutableStateFlow<StudentDetailState> directo al delegado y hacer state.value = state.value.copy(...), pasar una lambda updateState: ((StudentDetailState) -> StudentDetailState) -> Unit apoyada en _state.update { ... } evita escrituras pisadas entre corrutinas concurrentes y además oculta la mutabilidad del Flow fuera del ViewModel. Es un refactor pequeño que tengo en lista para la siguiente pasada."
            )
        }

        ArticleSectionHeader("6. Donde más se nota la ganancia: en los tests unitarios")

        ArticleParagraph(
            "Antes de extraer los delegados, probar una regla de cobro te obligaba a levantar todo el StudentDetailViewModel con SavedStateHandle, flujos de usuario, horarios, recursos y validadores que no tenían nada que ver con el test. Ahora StudentFinanceDelegateTest instancia solo lo que necesita, le pasa un MutableStateFlow de prueba y el TestScope, y listo:"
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
            "Y por su lado, StudentDetailViewModelTest se centra en verificar la carga inicial, la validación del formulario y que cada evento delega en el sitio correcto, sin repetir los 30 casos borde de pagos o conflictos horarios."
        )

        ArticleSectionHeader("7. Cuándo usarlo y cuándo ni molestarse")

        ArticleParagraph(
            "No metas delegados en todas las pantallas de tu app por inercia. En HomeTutorPro tengo pantallas pequeñas donde un único ViewModel de 120 líneas es perfecto y trocearlo solo añadiría ficheros de ruido. Para mí, la señal de que toca sacar delegados es muy concreta:"
        )

        BulletItem(
            boldLabel = "Constructor inflado:",
            text = "En cuanto un ViewModel pasa de 8–10 dependencias inyectadas o supera las 300 líneas, ya estás mezclando más de una responsabilidad."
        )
        BulletItem(
            boldLabel = "Subdominios claros dentro de la misma pantalla:",
            text = "Si puedes agrupar los eventos de tu sealed class en bloques obvios (finanzas, horarios, recursos) que apenas hablan entre sí, tienes los límites de los delegados prácticamente dibujados."
        )
        BulletItem(
            boldLabel = "Tests que duelen:",
            text = "Si preparar el @Before de un test de ViewModel te lleva más líneas que el propio test, el diseño te está pidiendo a gritos que separes piezas."
        )

        ArticleParagraph(
            "Al final, el objetivo no es presumir de patrón de diseño, sino poder abrir un archivo tres meses después, entender qué hace en dos minutos y tocar una regla de pagos sin miedo a romper los horarios."
        )
    }
}
