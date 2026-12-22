package com.devsusana.portfolio.pages.posts.es

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/es/operational-killswitches-remote-config-android")
@Composable
fun OperationalKillswitchesRemoteConfigAndroidPageEs() {
    ArticleScaffold(
        title = "Kill-Switches Operativos en Android: Firebase Remote Config con Clean Architecture, Glance Widgets y Edge AI",
        date = "2026-11-02",
        readingTime = "9 min de lectura",
        tags = listOf("Android", "Firebase", "Clean Architecture", "Edge AI", "Glance Widget", "Kotlin"),
        isSpanish = true
    ) {
        ArticleSectionHeader("1. La Realidad en Producción: Por Qué las Feature Flags son Frenos de Emergencia y no Solo Juguetes de A/B Testing")

        ArticleParagraph(
            "En la mayoría de tutoriales sobre desarrollo móvil, Firebase Remote Config se suele relegar a experimentos de marketing: cambiar el color de un botón, desplegar pruebas A/B 50/50 o alterar el copy de una llamada a la acción. Sin embargo, al mantener aplicaciones en producción con alta concurrencia o un uso intensivo de recursos, las banderas de configuración cumplen una función infinitamente más crítica: actuar como Kill-Switches operativos (frenos de emergencia)."
        )

        ArticleParagraph(
            "A diferencia de los microservicios backend donde un commit defectuoso se puede revertir en cuestión de segundos mediante el redespliegue de un contenedor en Kubernetes, las versiones de Android están sujetas a los tiempos de publicación de Google Play Store. Publicar un hotfix de emergencia exige compilar el binario, superar la revisión de Google Play (que puede dilatarse horas o días en periodos festivos) y esperar a que los usuarios actualicen la app. Si un fallo imprevisto genera bloqueos por ANR (Application Not Responding), drena la batería o provoca fugas de memoria en ciertos chipsets, esperar a un parche en la tienda puede destruir la reputación y valoración de la aplicación."
        )

        ComparisonTable(
            headers = listOf("Dimensión", "Hotfix Tradicional en Play Store", "Kill-Switch Operativo con Remote Config"),
            rows = listOf(
                listOf(
                    "Tiempo de Mitigación",
                    "De varias horas a 3 días hábiles (compilación + revisión de Google + descarga del usuario).",
                    "De menos de un segundo a 60 segundos en todos los dispositivos activos del mundo."
                ),
                listOf(
                    "Impacto en el Usuario",
                    "Requiere descargar e instalar un binario APK / AAB completamente nuevo.",
                    "Cero descargas de binarios. Reconfiguración inmediata en memoria mediante listeners WebSocket en tiempo real."
                ),
                listOf(
                    "Radio de Impacto Quirúrgico",
                    "Todo o nada en el despliegue de la versión.",
                    "Aislamiento selectivo: apaga únicamente el widget o el modelo ML afectado mientras el 95% restante de la app sigue operativa."
                ),
                listOf(
                    "Rol Arquitectónico",
                    "Despliegue correctivo reactivo una vez que el daño ya ha ocurrido.",
                    "Barrera de resiliencia proactiva y red de seguridad en tiempo de ejecución integrada en Clean Architecture."
                )
            )
        )

        ArticleSectionHeader("2. Aislamiento en Clean Architecture: Manteniendo Firebase Lejos de la Capa de Dominio")

        ArticleParagraph(
            "Un antipatrón muy extendido en proyectos Android consiste en inyectar la instancia de FirebaseRemoteConfig directamente en los ViewModels, servicios o BroadcastReceivers de la capa de presentación. Esta práctica acopla las reglas de negocio a un SDK propietario de terceros, destruye la testabilidad offline e impide sustituir el proveedor de configuración remota en el futuro."
        )

        ArticleParagraph(
            "En HomeTutorPro aislamos de forma estricta la configuración remota mediante entidades e interfaces puras de Kotlin en el Domain layer, blindando las reglas de negocio frente a cualquier dependencia de Google Play Services o Firebase:"
        )

        CodeSnippet(
            code = """// 1. Capa de Dominio: Data class inmutable en Kotlin puro (Cero dependencias de Android / Firebase)
package com.devsusana.hometutorpro.domain.entities

data class AppFeatureFlags(
    val isWidgetActionsEnabled: Boolean = true,
    val isSueLocalAiEnabled: Boolean = true,
    val sueModelUrl: String = "",
    val maintenanceMessage: String = ""
)

// 2. Capa de Dominio: Contrato que expone flujos reactivos StateFlow y operaciones de fetch
package com.devsusana.hometutorpro.domain.repository

import com.devsusana.hometutorpro.domain.entities.AppFeatureFlags
import kotlinx.coroutines.flow.StateFlow

interface IConfigRepository {
    val featureFlags: StateFlow<AppFeatureFlags>
    suspend fun fetchAndActivate(): Boolean
    fun isWidgetActionsEnabled(): Boolean
    fun isSueLocalAiEnabled(): Boolean
    fun getSueModelUrl(): String
    fun getMaintenanceMessage(): String
}""",
            language = "Kotlin (Capa de Dominio)"
        )

        ArticleSectionHeader("3. Inicialización de Alto Rendimiento y Estrategia de Sincronización en Tiempo Real")

        ArticleParagraph(
            "El tiempo de arranque en frío (*cold startup*) es una métrica fundamental para la experiencia de usuario. Un fallo recurrente es bloquear el hilo principal o retrasar el inicio de la app a la espera de una petición HTTP remota. En nuestra implementación de FirebaseConfigRepositoryImpl diseñamos una tubería de arranque en tres fases:"
        )

        BulletItem("Valores por Defecto en XML Local:", "El recurso XML local (remote_config_defaults.xml) garantiza valores predeterminados seguros antes de que se lance cualquier petición a la red.")
        BulletItem("Activación Inmediata de la Caché Local:", "Activar de forma síncrona la configuración en caché durante el bloque init asegura un comportamiento offline-first sin ralentizar la interfaz.")
        BulletItem("Actualizaciones en Tiempo Real:", "Al registrar un ConfigUpdateListener, cualquier cambio de flags en la consola de Firebase se propaga al dispositivo en cuestión de segundos, emitiendo un nuevo estado en StateFlow de forma automática.")

        CodeSnippet(
            code = """@Singleton
class FirebaseConfigRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val remoteConfig: FirebaseRemoteConfig
) : IConfigRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _featureFlags = MutableStateFlow(readCurrentFlags())
    override val featureFlags: StateFlow<AppFeatureFlags> = _featureFlags.asStateFlow()

    init {
        initializeConfig()
    }

    private fun initializeConfig() {
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setFetchTimeoutInSeconds(10L)
            .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 60L)
            .build()

        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)

        // 1. Activar valores cacheados previos al instante (Arranque ultra-rápido)
        remoteConfig.activate().addOnCompleteListener {
            _featureFlags.value = readCurrentFlags()
            notifyWidgetUpdate()
        }

        // 2. Listener en tiempo real: reacciona en segundos ante cambios en la consola
        remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                remoteConfig.activate().addOnCompleteListener {
                    _featureFlags.value = readCurrentFlags()
                    notifyWidgetUpdate()
                }
            }
            override fun onError(error: FirebaseRemoteConfigException) {
                SafeLogger.w(TAG, "Error en listener de Remote Config: ${'$'}{error.message}")
            }
        })

        // 3. Petición en segundo plano sin bloquear el arranque
        scope.launch { fetchAndActivate() }
    }
}""",
            language = "Kotlin (Capa de Datos)"
        )

        ArticleSectionHeader("4. Caso Real 1: Blindando los Widgets de Pantalla de Inicio contra Condiciones de Carrera")

        ArticleParagraph(
            "En HomeTutorPro, los profesores particulares disponen de un Widget interactivo en la pantalla de inicio (desarrollado con Glance / RemoteViews) para iniciar y finalizar clases con un solo toque sin abrir la aplicación. Al pulsarse, un BroadcastReceiver no exportado (ClassTimerActionReceiver) coordina el recálculo de saldos, la persistencia en Room y las alarmas de notificación."
        )

        ArticleParagraph(
            "Sin embargo, si una migración de base de datos presenta incidencias o surge un conflicto de concurrencia, permitir que se lancen estas acciones podría corromper sesiones o bloquear la base de datos local. Al conectar el widget con el kill-switch remoto conseguimos una doble línea de defensa determinista:"
        )

        BulletItem("Invalidación Visual Inmediata:", "En cuanto el parámetro enable_widget_actions se desactiva en la nube, notifyWidgetUpdate() fuerza un re-renderizado en caliente que oculta los botones de acción y muestra un aviso de mantenimiento localizado.")
        BulletItem("Defensa en Profundidad en el Receiver:", "Si un usuario pulsa un intent pendiente antes de que la pantalla se actualice, ClassTimerActionReceiver comprueba el estado del kill-switch en la primera línea de onReceive() y descarta la ejecución de forma segura con un registro de advertencia.")

        CodeSnippet(
            code = """@AndroidEntryPoint
class ClassTimerActionReceiver : BroadcastReceiver() {

    @Inject lateinit var configRepository: IConfigRepository

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != ACTION_START_CLASS && action != ACTION_STOP_CLASS) return

        val isActionsEnabled = try {
            configRepository.isWidgetActionsEnabled()
        } catch (_: Exception) { true }

        // GUARDA DEL KILL-SWITCH: Rechaza iniciar nuevas clases si la operativa está apagada
        if (action == ACTION_START_CLASS && !isActionsEnabled) {
            SafeLogger.w(TAG, "Acción de widget rechazada: inicio de clase deshabilitado por kill-switch remoto")
            return
        }

        // Diseño Senior Defensivo: ACTION_STOP_CLASS se permite intencionadamente para que las clases
        // en curso siempre puedan cerrarse, evitando que el profesor quede atrapado en un cobro infinito.
        val pendingResult = goAsync()
        coroutineScope.launch {
            try {
                if (action == ACTION_START_CLASS) handleStartClass(context, intent)
                else handleStopClass(context)
            } finally {
                pendingResult?.finish()
            }
        }
    }
}""",
            language = "Kotlin (Presentación de Widgets)"
        )

        ArticleSectionHeader("5. Caso Real 2: Liberación Dinámica de Memoria RAM y Control OTA en IA On-Device")

        ArticleParagraph(
            "Ejecutar modelos como Google Gemma directamente en el silicio del smartphone con MediaPipe Tasks GenAI es un salto cualitativo en privacidad y coste cero, pero exige entre 1,5 GB y 2,0 GB de memoria RAM. En situaciones de multitarea agresiva o terminales con recursos moderados, existe riesgo de que el Low Memory Killer (LMK) de Android cierre procesos en segundo plano."
        )

        ArticleParagraph(
            "Para dotar a esta solución de resiliencia en producción, MediaPipeModelRepository se suscribe activamente al flujo reactivo configRepository.featureFlags:"
        )

        CodeSnippet(
            code = """init {
    // Liberación automática del modelo de la RAM si se activa el kill-switch remoto
    repositoryScope.launch {
        configRepository.featureFlags.collect { flags ->
            if (!flags.isSueLocalAiEnabled && _isModelLoaded.value) {
                SafeLogger.w(TAG, "Kill-switch de IA local activado: liberando el modelo cargado en memoria.")
                release() // Libera al instante entre 1,5 y 2 GB de memoria RAM física
            }
        }
    }
}

override suspend fun generateResponse(prompt: String): String = withContext(Dispatchers.Default) {
    if (!configRepository.isSueLocalAiEnabled()) {
        SafeLogger.w(TAG, "Inferencia LLM local deshabilitada mediante kill-switch remoto.")
        release()
        val customMsg = configRepository.getMaintenanceMessage().trim()
        return@withContext if (customMsg.isNotBlank()) customMsg 
            else "La asistente de IA local está pausada temporalmente por mantenimiento programado."
    }
    // Proceder con la inferencia normal en MediaPipe...
}""",
            language = "Kotlin (Repositorio de Edge AI)"
        )

        ArticleParagraph(
            "Adicionalmente, el parámetro remoto sue_model_url desacopla los pesos del modelo del archivo binario APK. Si se compila una cuantización INT4 más eficiente o se ajustan los pesos del sistema, basta con actualizar la URL en la consola de Firebase para que las aplicaciones descarguen el nuevo paquete vía Over-The-Air (OTA) sin requerir una nueva versión en Google Play."
        )

        ArticleSectionHeader("6. Pruebas Deterministas: Robolectric y Dobles de Test en Arquitectura Limpia")

        ArticleParagraph(
            "Un error habitual en integraciones con Firebase es omitir los tests unitarios porque FirebaseRemoteConfig es una clase compleja de mockear. Gracias a Clean Architecture y al contrato IConfigRepository, la validación de nuestros frenos de emergencia resulta inmediata y determinista:"
        )

        CodeSnippet(
            code = """@Test
fun `when kill-switch is disabled then start class action is safely rejected`() {
    // Arrange: Simular repositorio devolviendo false para acciones de widgets
    val mockConfigRepo = mockk<IConfigRepository> {
        every { isWidgetActionsEnabled() } returns false
    }
    receiver.configRepository = mockConfigRepo

    // Act: Emitir el broadcast de inicio de clase
    val intent = Intent(ClassTimerActionReceiver.ACTION_START_CLASS)
    receiver.onReceive(context, intent)

    // Assert: Comprobar que jamás se invocó el caso de uso de inicio de sesión
    coVerify(exactly = 0) { startActiveSessionUseCase.invoke(any()) }
}""",
            language = "Kotlin (Test Unitario Robolectric / MockK)"
        )

        ArticleSectionHeader("7. Conclusiones y Principios de Arquitectura")

        BulletItem("Las Feature Flags son Frenos de Emergencia:", "Trata las banderas remotas como salvaguardas operativas para proteger a los usuarios y la integridad de la base de datos, no solo como interruptores visuales.")
        BulletItem("Nunca Filtres SDKs Externos al Dominio:", "Expón entidades de dominio inmutables (AppFeatureFlags) y flujos reactivos (StateFlow) en lugar de clases propietarias.")
        BulletItem("La Invalidación en Tiempo Real Recupera Hardware:", "Conectar componentes de alto consumo (como LLMs locales) a banderas remotas permite liberar gigabytes de memoria física en los dispositivos de los usuarios en tiempo real.")
        BulletItem("Asimetría Defensiva:", "Permite siempre acciones de cierre y seguridad (finalizar una sesión en curso) incluso cuando las acciones de creación (comenzar una nueva sesión) estén bloqueadas.")

        CalloutBox {
            ArticleParagraph(
                "💡 Máxima de Arquitectura: «Diseña tu arquitectura móvil asumiendo que cualquier servicio de terceros, sensor del dispositivo o modelo de inteligencia artificial fallará en producción tarde o temprano». Los kill-switches operativos transforman un fallo catastrófico en una degradación controlada y silenciosa, concediendo a tu equipo el tiempo necesario para resolver incidencias con tranquilidad."
            )
        }
    }
}
