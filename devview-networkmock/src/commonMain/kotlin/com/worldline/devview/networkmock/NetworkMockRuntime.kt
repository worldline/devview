package com.worldline.devview.networkmock

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.worldline.devview.networkmock.core.NetworkMockDataStoreDelegate
import com.worldline.devview.networkmock.core.NetworkMockInitializer
import com.worldline.devview.networkmock.core.NetworkMockResourceLoader
import com.worldline.devview.networkmock.viewmodel.NetworkMockSessionViewModel
import com.worldline.devview.networkmock.viewmodel.NetworkMockViewModel
import com.worldline.devview.networkmock.viewmodel.OperationDetailViewModel
import com.worldline.devview.utils.DataStoreDelegate
import com.worldline.devview.utils.DevViewGate
import org.jetbrains.compose.resources.MissingResourceException

/**
 * Real behaviour behind [NetworkMock]: spec loading, repositories, the retained session and the
 * screens. `devview-networkmock-noop` provides an inert class with the same internal shape.
 */
internal class NetworkMockRuntime(
    private val resourceLoader: NetworkMockResourceLoader,
    private val specPaths: List<String>
) {
    /**
     * Points to [NetworkMockDataStoreDelegate], the process-level singleton in
     * `devview-networkmock-core`. Both this module and `devview-networkmock-ktor`
     * reference the same delegate, guaranteeing a single DataStore instance.
     */
    val dataStoreDelegate: DataStoreDelegate = NetworkMockDataStoreDelegate

    private var session: NetworkMockSessionViewModel? = null

    /** Asks the retained session to reload specs; does nothing before [Initialize] has run. */
    fun requestReload() {
        session?.requestReload()
    }

    /** Asks the retained session to reset every operation; does nothing before [Initialize]. */
    fun resetAll() {
        session?.resetAll()
    }

    /**
     * Initialises the repositories and the retained session; [NetworkMock.initModule] delegates
     * here. The session is not a default parameter because `initModule()` has none to forward.
     */
    @Suppress("ViewModelInjection")
    @Composable
    fun Initialize() {
        // The gate is constant for the process, so this early return never changes between recompositions.
        if (!DevViewGate.isEnabled) return

        NetworkMockInitializer.initialize(
            dataStore = dataStoreDelegate.get(),
            specPaths = specPaths,
            resourceLoader = { path ->
                try {
                    resourceLoader.load(path = path)
                } catch (e: MissingResourceException) {
                    throw IllegalStateException(e.message, e)
                }
            }
        )
        val retainedSession = viewModel {
            NetworkMockSessionViewModel(
                stateRepository = NetworkMockInitializer.requireStateRepository()
            )
        }
        session = retainedSession
        DisposableEffect(key1 = retainedSession) {
            onDispose {
                if (session === retainedSession) session = null
            }
        }
    }

    /**
     * Registers the three screens; [NetworkMock.registerContent] delegates here. Each owned
     * destination is registered explicitly so its lifecycle and metadata remain visible.
     */
    @Suppress("LongMethod")
    fun registerContent(
        scope: EntryProviderScope<NavKey>,
        onNavigateBack: () -> Unit,
        onNavigate: (NavKey) -> Unit,
        bottomPadding: Dp
    ) {
        scope.entry<NetworkMockDestination.Main>(
            metadata = mapOf(
                pairs = arrayOf(
                    "com.worldline.devview.internal.interactionsEnabled" to
                        { session?.interactionsEnabled == true }
                )
            )
        ) {
            val retainedSession = checkNotNull(value = session) {
                "Register NetworkMock with rememberModules before displaying DevView"
            }
            NetworkMockScreen(
                modifier = Modifier
                    .fillMaxSize(),
                viewModel = viewModel {
                    NetworkMockViewModel(
                        configRepository = NetworkMockInitializer.requireConfigRepository(),
                        stateRepository = NetworkMockInitializer.requireStateRepository(),
                        savedStateHandle = createSavedStateHandle(),
                        sharedMutations = retainedSession.mutations
                    )
                },
                bottomPadding = bottomPadding,
                session = retainedSession,
                onOpenResponse = { operation, response ->
                    onNavigate(
                        NetworkMockDestination.ResponseDetail(
                            operation = operation,
                            statusCode = response.statusCode,
                            mediaType = response.mediaType,
                            exampleName = response.exampleName
                        )
                    )
                },
                onBuildSequence = { operation ->
                    onNavigate(
                        NetworkMockDestination.SequenceBuilder(operation = operation)
                    )
                }
            )
        }
        scope.entry<NetworkMockDestination.ResponseDetail>(
            metadata = mapOf(
                pairs = arrayOf(
                    "com.worldline.devview.internal.interactionsEnabled" to
                        { session?.interactionsEnabled == true }
                )
            )
        ) { destination ->
            val retainedSession = checkNotNull(value = session) {
                "Register NetworkMock with rememberModules before displaying DevView"
            }
            ResponseDetailScreen(
                destination = destination,
                viewModel = viewModel {
                    OperationDetailViewModel(
                        operation = destination.operation,
                        configRepository = NetworkMockInitializer.requireConfigRepository(),
                        stateRepository = NetworkMockInitializer.requireStateRepository(),
                        savedStateHandle = createSavedStateHandle(),
                        mutations = retainedSession.mutations
                    )
                },
                onBack = onNavigateBack,
                bottomPadding = bottomPadding
            )
        }
        scope.entry<NetworkMockDestination.SequenceBuilder>(
            metadata = mapOf(
                pairs = arrayOf(
                    "com.worldline.devview.internal.interactionsEnabled" to
                        { session?.interactionsEnabled == true }
                )
            )
        ) { destination ->
            val retainedSession = checkNotNull(value = session) {
                "Register NetworkMock with rememberModules before displaying DevView"
            }
            SequenceBuilderScreen(
                viewModel = viewModel {
                    OperationDetailViewModel(
                        operation = destination.operation,
                        configRepository = NetworkMockInitializer.requireConfigRepository(),
                        stateRepository = NetworkMockInitializer.requireStateRepository(),
                        savedStateHandle = createSavedStateHandle(),
                        mutations = retainedSession.mutations
                    )
                },
                onBack = onNavigateBack,
                bottomPadding = bottomPadding
            )
        }
    }
}
