package com.devsusana.portfolio.pages.posts

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.blog.*
import com.varabyte.kobweb.core.Page

@Page("/posts/operational-killswitches-remote-config-android")
@Composable
fun OperationalKillswitchesRemoteConfigAndroidPage() {
    ArticleScaffold(
        title = "Operational Kill-Switches in Android: Firebase Remote Config with Clean Architecture, Glance Widgets & Edge AI",
        date = "2026-11-02",
        readingTime = "9 min read",
        tags = listOf("Android", "Firebase", "Clean Architecture", "Edge AI", "Glance Widget", "Kotlin"),
        isSpanish = false
    ) {
        ArticleSectionHeader("1. The Production Reality: Why Feature Flags are Operational Brakes, Not Just A/B Toys")

        ArticleParagraph(
            "In mobile engineering tutorials, Firebase Remote Config is almost always relegated to marketing experiments: tweaking button colors, running 50/50 A/B rollouts, or testing CTA copy. However, when maintaining high-concurrency or resource-intensive mobile applications in production, feature flags fulfill a far more critical role: Operational Kill-Switches (Emergency Brakes)."
        )

        ArticleParagraph(
            "Unlike backend microservices where bad code can be rolled back in seconds via a Kubernetes pod redeploy, Android releases are bound to the Google Play Store lifecycle. Publishing an emergency hotfix requires code build, Play Console review (which can take hours or even days during holiday freezes), and user-side download adoption. If an edge-case bug causes Application Not Responding (ANR) lockups, battery drain, or memory leaks on specific chipsets, waiting for a store hotfix can destroy an app's rating and user trust."
        )

        ComparisonTable(
            headers = listOf("Dimension", "Play Store Emergency Hotfix", "Remote Config Operational Kill-Switch"),
            rows = listOf(
                listOf(
                    "Time to Mitigation",
                    "Several hours to 3 business days (build + Google review + client updates).",
                    "Sub-second to 60 seconds across active devices globally."
                ),
                listOf(
                    "Client Impact",
                    "Requires downloading and installing an entirely new APK / AAB binary.",
                    "Zero binary reinstallation. Instant in-memory reconfiguration via real-time WebSocket listeners."
                ),
                listOf(
                    "Targeted Blast Radius",
                    "All-or-nothing release rollouts.",
                    "Surgical gating: disable only the malfunctioning widget or ML model while preserving 95% of core app utility."
                ),
                listOf(
                    "Architecture Role",
                    "Corrective deployment after damage has occurred.",
                    "Proactive resilience barrier and runtime safety net built into Clean Architecture."
                )
            )
        )

        ArticleSectionHeader("2. Clean Architecture Isolation: Keeping Firebase Out of the Domain Layer")

        ArticleParagraph(
            "A pervasive anti-pattern in Android development is directly injecting FirebaseRemoteConfig into presentation ViewModels, Services, or BroadcastReceivers. This ties your core business logic to a third-party proprietary SDK, breaks offline testability, and prevents swapping remote providers in the future."
        )

        ArticleParagraph(
            "In HomeTutorPro, we strictly segregate configuration into pure domain entities and interfaces, completely insulating the domain layer from Google Play Services and Firebase dependencies:"
        )

        CodeSnippet(
            code = """// 1. Domain Layer: Pure Kotlin immutable entity (Zero Android / Firebase imports)
package com.devsusana.hometutorpro.domain.entities

data class AppFeatureFlags(
    val isWidgetActionsEnabled: Boolean = true,
    val isSueLocalAiEnabled: Boolean = true,
    val sueModelUrl: String = "",
    val maintenanceMessage: String = ""
)

// 2. Domain Layer: Contract defining reactive StateFlow streams and fetch operations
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
            language = "Kotlin (Domain Layer)"
        )

        ArticleSectionHeader("3. High-Performance Initialization & Real-Time Sync Strategy")

        ArticleParagraph(
            "Cold app startup time is a core vitals metric. A common mistake is blocking the main thread or delaying application launch while waiting for a remote network fetch. In our implementation of FirebaseConfigRepositoryImpl, we employ a multi-stage startup pipeline:"
        )

        BulletItem("XML In-Binary Defaults:", "Local XML resource (remote_config_defaults.xml) guarantees deterministic fallback values before any network call has ever been dispatched.")
        BulletItem("Synchronous Local Cache Activation:", "Activating previous cached settings immediately during init block ensures offline-first availability without a single dropped frame.")
        BulletItem("Real-Time Config Updates:", "Registering a ConfigUpdateListener pushes server-side flag updates to the device within seconds, instantly emitting a new AppFeatureFlags state across all subscribers.")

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

        // 1. Activate previous cached values immediately (Fast cold startup)
        remoteConfig.activate().addOnCompleteListener {
            _featureFlags.value = readCurrentFlags()
            notifyWidgetUpdate()
        }

        // 2. Real-time push listener: reacts instantly when flags change in Firebase Console
        remoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                remoteConfig.activate().addOnCompleteListener {
                    _featureFlags.value = readCurrentFlags()
                    notifyWidgetUpdate()
                }
            }
            override fun onError(error: FirebaseRemoteConfigException) {
                SafeLogger.w(TAG, "Config update listener error: ${'$'}{error.message}")
            }
        })

        // 3. Asynchronous background fetch
        scope.launch { fetchAndActivate() }
    }
}""",
            language = "Kotlin (Data Layer)"
        )

        ArticleSectionHeader("4. Real-World Case 1: Protecting Home Screen Widgets Against Race Conditions")

        ArticleParagraph(
            "In HomeTutorPro, mobile tutors rely on an interactive Home Screen Widget (built with Glance / RemoteViews) to start classes with a single tap from their smartphone launcher. When tapped, a non-exported BroadcastReceiver (ClassTimerActionReceiver) coordinates billing recalculations, database updates, and notification alarms."
        )

        ArticleParagraph(
            "However, if a database schema migration is in progress or a backend conflict arises, permitting tutors to trigger class start broadcasts could lead to corrupt session records or SQLite database locks. By tying our widget architecture to the remote kill-switch, we achieve two deterministic defenses:"
        )

        BulletItem("Instant Visual Invalidation:", "The moment enable_widget_actions is set to false in the console, notifyWidgetUpdate() triggers an immediate re-render, replacing interactive start buttons with a localized maintenance badge.")
        BulletItem("Receiver Defense-in-Depth:", "Even if a user taps a stale widget intent before the UI re-renders, ClassTimerActionReceiver validates the kill-switch at the entry point of onReceive() and safely drops the execution with a warning log.")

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

        // KILL-SWITCH GUARD: Reject class start operations if disabled remotely
        if (action == ACTION_START_CLASS && !isActionsEnabled) {
            SafeLogger.w(TAG, "Widget action rejected: start class action is disabled via remote config kill-switch")
            return
        }

        // Deliberate Senior Design: ACTION_STOP_CLASS is deliberately allowed so running sessions
        // can always be stopped cleanly, preventing tutors from being locked into infinite billing.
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
            language = "Kotlin (Widget Presentation)"
        )

        ArticleSectionHeader("5. Real-World Case 2: Dynamic RAM Eviction & OTA Control in On-Device Edge AI")

        ArticleParagraph(
            "Running Google Gemma on device silicon with MediaPipe Tasks GenAI is transformative for privacy and zero latency, but it demands ~1.5 GB to 2.0 GB of RAM. Under heavy multitasking, low-end devices or users running memory-intensive apps risk triggering Android's Low Memory Killer (LMK)."
        )

        ArticleParagraph(
            "To make on-device AI production-resilient, our MediaPipeModelRepository actively subscribes to the configRepository.featureFlags stream:"
        )

        CodeSnippet(
            code = """init {
    // Automatically evict model from RAM when on-device AI kill-switch is activated
    repositoryScope.launch {
        configRepository.featureFlags.collect { flags ->
            if (!flags.isSueLocalAiEnabled && _isModelLoaded.value) {
                SafeLogger.w(TAG, "Local AI kill-switch activated via remote config: releasing loaded model.")
                release() // Instantly frees 1.5 - 2 GB of device RAM
            }
        }
    }
}

override suspend fun generateResponse(prompt: String): String = withContext(Dispatchers.Default) {
    if (!configRepository.isSueLocalAiEnabled()) {
        SafeLogger.w(TAG, "Local LLM inference is disabled via remote configuration kill-switch.")
        release()
        val customMsg = configRepository.getMaintenanceMessage().trim()
        return@withContext if (customMsg.isNotBlank()) customMsg 
            else "On-device AI assistant is temporarily disabled for scheduled maintenance."
    }
    // Proceed with MediaPipe LLM inference...
}""",
            language = "Kotlin (Edge AI Repository)"
        )

        ArticleParagraph(
            "Furthermore, by introducing the sue_model_url remote parameter, we decoupled the AI weights from the APK. If an optimized INT4 quantization bundle or updated system prompt model is compiled, we can update the download target in Firebase Console and devices pull the new weights via Over-The-Air (OTA) download without requiring a store submission."
        )

        ArticleSectionHeader("6. Deterministic Testing: Robolectric and Unit Test Doubles")

        ArticleParagraph(
            "A common pitfall with Firebase integrations is that developers fail to unit test them because FirebaseRemoteConfig is final and difficult to mock. By adhering to Clean Architecture and exposing IConfigRepository, unit testing our kill-switches becomes effortless:"
        )

        CodeSnippet(
            code = """@Test
fun `when kill-switch is disabled then start class action is safely rejected`() {
    // Arrange: Mock config repository returning false for widget actions
    val mockConfigRepo = mockk<IConfigRepository> {
        every { isWidgetActionsEnabled() } returns false
    }
    receiver.configRepository = mockConfigRepo

    // Act: Send widget start broadcast intent
    val intent = Intent(ClassTimerActionReceiver.ACTION_START_CLASS)
    receiver.onReceive(context, intent)

    // Assert: Verify zero start session use cases were ever invoked
    coVerify(exactly = 0) { startActiveSessionUseCase.invoke(any()) }
}""",
            language = "Kotlin (Robolectric / MockK Unit Test)"
        )

        ArticleSectionHeader("7. Key Architectural Takeaways")

        BulletItem("Feature Flags are Operational Brakes:", "Treat remote flags as safety mechanisms to protect users and backend databases, not just UI marketing toggles.")
        BulletItem("Never Leak Third-Party SDKs into Domain:", "Expose immutable domain entities (AppFeatureFlags) and reactive flows (StateFlow) instead of raw SDK objects.")
        BulletItem("Real-Time Eviction Frees Physical Hardware:", "Subscribing hardware-heavy components (like local LLMs) to remote flags allows instant RAM recovery in the field.")
        BulletItem("Defensive Asymmetry:", "Always allow safety actions (e.g. stopping an active session) even when creation actions (starting a session) are locked down.")

        CalloutBox {
            ArticleParagraph(
                "💡 Architectural Rule: \"Design your mobile architecture assuming that any third-party service, device component, or machine learning model can and will fail in production\". Operational kill-switches turn catastrophic crashes into silent, controlled degradations that give your team time to diagnose and fix issues calmly."
            )
        }
    }
}
