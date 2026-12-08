package com.worldline.devview.networkmock.ktor.plugin

import co.touchlab.kermit.Logger
import com.worldline.devview.networkmock.core.model.FailureKind
import com.worldline.devview.networkmock.core.model.OperationKey
import com.worldline.devview.networkmock.core.model.OperationMockState
import com.worldline.devview.networkmock.core.repository.MockConfigRepository
import com.worldline.devview.utils.DevViewGate
import io.ktor.client.HttpClient
import io.ktor.client.call.HttpClientCall
import io.ktor.client.plugins.HttpClientPlugin
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.HttpRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.statement.HttpResponse
import io.ktor.http.Headers
import io.ktor.http.HeadersBuilder
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpProtocolVersion
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.content.OutgoingContent
import io.ktor.util.AttributeKey
import io.ktor.util.Attributes
import io.ktor.util.date.GMTDate
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.InternalAPI
import kotlin.coroutines.CoroutineContext
import kotlin.text.get
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.io.IOException

private val logger = Logger.withTag(tag = "DevViewNetworkMock")

/**
 * Plugin configuration wrapper.
 *
 * Wraps [NetworkMockConfig] to provide the plugin installation context.
 * Used internally by [NetworkMockPlugin] during the prepare phase.
 *
 * @property config The network mock configuration
 */
public data class NetworkMockPluginConfig(internal val config: NetworkMockConfig)

/**
 * Ktor client plugin for intercepting HTTP requests and returning mock responses.
 *
 * This plugin integrates with the DevView Network Mock module to allow developers
 * to mock API calls during development and testing. It intercepts outgoing HTTP
 * requests and can return predefined mock responses instead of making actual
 * network calls.
 *
 * ## Features
 * - **Request Interception**: Intercepts HTTP requests at the send phase
 * - **Selective Mocking**: Mock individual endpoints while others use real network
 * - **Global Toggle**: Master switch to enable/disable all mocking
 * - **Path Parameters**: Supports path parameters like `/users/{userId}`
 * - **Multiple Hosts**: Can mock different hosts (staging, production, etc.)
 * - **Request Body Disambiguation**: When two operations would otherwise collide on path,
 *   method, and query, a request body's shape (required fields, and/or a discriminator field's
 *   value — see [com.worldline.devview.networkmock.core.model.RequestBodyMatch]) picks the
 *   right one. Narrow matching, not full schema validation.
 * - **State Persistence**: Mock configuration persists across app restarts
 * - **Failure Simulation**: An operation can deterministically simulate a network failure
 *   (see [com.worldline.devview.networkmock.core.model.OperationMockState.Failure]), or fail a
 *   configurable percentage of the time via `x-devview.failureRate`
 *
 * ## How It Works
 * 1. Plugin intercepts every HTTP request using Ktor's `HttpSend` mechanism
 * 2. Checks if global mocking is enabled via DataStore state
 * 3. Attempts to match the request (host, path, method, query, and — for operations that
 *    declare their own constraints — request body) to a configured endpoint
 * 4. If matched and mock is enabled for that endpoint, loads and returns the mock response
 * 5. Otherwise, proceeds with the actual network call
 *
 * ## Disabled Builds
 * While [DevViewGate.isEnabled][com.worldline.devview.utils.DevViewGate.isEnabled] is `false`
 * (the default in non-debuggable builds), installing the plugin does nothing: no interceptor is
 * added and no repository is resolved, so every request goes to the real network. This also
 * applies to repositories passed explicitly through [NetworkMockConfig].
 *
 * ## Default Installation
 * When `NetworkMock` is registered via `rememberModules`, repositories are resolved
 * automatically from [com.worldline.devview.networkmock.core.NetworkMockInitializer]:
 * ```kotlin
 * val client = HttpClient(OkHttp) {
 *     install(NetworkMockPlugin)
 * }
 * ```
 *
 * ## Custom Installation
 * For testing or advanced scenarios, repositories can be injected explicitly:
 * ```kotlin
 * val client = HttpClient(OkHttp) {
 *     install(NetworkMockPlugin) {
 *         mockRepository = myMockConfigRepository
 *         stateRepository = myMockStateRepository
 *     }
 * }
 * ```
 *
 * ## Mock File Setup
 * Create an OpenAPI 3.x spec, e.g. `devview-networkmock/specs/my-backend.json`, in your debug
 * assets (Android) or app bundle (iOS):
 * ```json
 * {
 *   "info": { "title": "My Backend" },
 *   "servers": [{ "url": "https://api.example.com" }],
 *   "paths": {
 *     "/v1/users/{userId}": {
 *       "get": {
 *         "operationId": "getUser",
 *         "summary": "Get User Profile",
 *         "responses": {
 *           "200": {
 *             "content": {
 *               "application/json": {
 *                 "examples": {
 *                   "default": { "externalValue": "responses/getUser-200.json" }
 *                 }
 *               }
 *             }
 *           }
 *         }
 *       }
 *     }
 *   }
 * }
 * ```
 *
 * ## Error Handling
 * Missing/invalid configuration and unmatched requests pass through to the actual network.
 * Once a mock is selected, an unavailable variant or response-read error fails the request
 * without sending a real request or consuming a sequence step. State read/write failures
 * and coroutine cancellation propagate. Simulated failures intentionally throw to the caller.
 *
 * ## Concurrent Requests
 * Each request reads fresh state. Sequence consumption atomically validates the state revision
 * and selected step before committing, so concurrent consumers advance in commit order.
 * A superseded prepared response is discarded and retried against current state, with at most
 * one probability roll and one configured delay per HTTP request. The final step remains selected.
 *
 * @see NetworkMockConfig
 * @see com.worldline.devview.networkmock.core.repository.MockConfigRepository
 * @see com.worldline.devview.networkmock.core.repository.MockStateRepository
 */
public val NetworkMockPlugin: HttpClientPlugin<NetworkMockConfig, NetworkMockPluginConfig> =
    object : HttpClientPlugin<NetworkMockConfig, NetworkMockPluginConfig> {
        override val key: AttributeKey<NetworkMockPluginConfig> = AttributeKey(
            name = "NetworkMockPlugin"
        )

        override fun prepare(block: NetworkMockConfig.() -> Unit): NetworkMockPluginConfig {
            val config = NetworkMockConfig().apply(block = block)
            return NetworkMockPluginConfig(config = config)
        }

        @OptIn(InternalAPI::class)
        // A rejected snapshot must restart selection without reapplying delay or probability.
        @Suppress("LongMethod", "ThrowsCount", "LoopWithTooManyJumpStatements")
        override fun install(plugin: NetworkMockPluginConfig, scope: HttpClient) {
            if (!DevViewGate.isEnabled) {
                logger.d { "NetworkMock plugin not installed: DevView is disabled" }
                return
            }

            val mockRepository = plugin.config.resolvedMockRepository()
            val stateRepository = plugin.config.resolvedStateRepository()
            val random = plugin.config.random

            logger.d { "NetworkMock plugin installed" }

            scope.plugin(plugin = HttpSend).intercept { requestBuilder ->
                val request = requestBuilder.build()
                val host = request.url.host
                val path = request.url.encodedPath
                val method = request.method.value
                val queryParameters = request.url.parameters
                    .entries()
                    .associate { (key, values) -> key to values }
                val requestBodyText = extractRequestBodyText(content = request.body)

                var snapshot = stateRepository.getStateSnapshot()
                if (!snapshot.state.globalMockingEnabled) {
                    logger.d { "$method $path -> NETWORK (global mocking disabled)" }
                    return@intercept execute(requestBuilder = requestBuilder)
                }

                @Suppress("TooGenericExceptionCaught")
                val mockMatch = try {
                    mockRepository.findMatchingMock(
                        host = host,
                        path = path,
                        method = method,
                        queryParameters = queryParameters,
                        requestBody = requestBodyText
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logger.w(
                        throwable = e
                    ) { "$method $path -> NETWORK (error loading configuration)" }
                    return@intercept execute(requestBuilder = requestBuilder)
                }
                if (mockMatch == null) {
                    logger.d { "$method $path -> NETWORK (no operation match)" }
                    return@intercept execute(requestBuilder = requestBuilder)
                }

                snapshot = stateRepository.getStateSnapshot()
                var failureChecked = false
                var shouldFail = false
                var delayApplied = false
                var acceptedCall: HttpClientCall? = null
                while (acceptedCall == null) {
                    currentCoroutineContext().ensureActive()
                    if (!snapshot.state.globalMockingEnabled) {
                        logger.d { "$method $path -> NETWORK (global mocking disabled)" }
                        return@intercept execute(requestBuilder = requestBuilder)
                    }
                    val operationState = snapshot.state.getOperationState(key = mockMatch.key)
                    val step = when (operationState) {
                        null, OperationMockState.Network -> {
                            logger.d { "$method $path -> NETWORK (operation set to pass-through)" }
                            return@intercept execute(requestBuilder = requestBuilder)
                        }
                        is OperationMockState.Failure -> {
                            val latest = stateRepository.getStateSnapshot()
                            if (latest.revision != snapshot.revision) {
                                snapshot = latest
                                continue
                            }
                            logger.d { "$method $path -> FAILURE (${operationState.kind}, forced)" }
                            throw simulatedFailure(
                                kind = operationState.kind,
                                requestData = request
                            )
                        }
                        is OperationMockState.Mock -> operationState
                        is OperationMockState.Sequence -> operationState.currentResponse
                    }
                    if (step == null) {
                        logger.w { "$method $path -> NETWORK (sequence has no current response)" }
                        return@intercept execute(requestBuilder = requestBuilder)
                    }

                    if (!failureChecked) {
                        failureChecked = true
                        val failureRate = mockMatch.config.failureRate
                        shouldFail = failureRate != null && random.nextDouble() < failureRate
                    }
                    if (shouldFail) {
                        val latest = stateRepository.getStateSnapshot()
                        if (latest.revision != snapshot.revision) {
                            snapshot = latest
                            continue
                        }
                        logger.d { "$method $path -> FAILURE (probabilistic)" }
                        throw simulatedFailure(
                            kind = FailureKind.CONNECTION_REFUSED,
                            requestData = request
                        )
                    }

                    @Suppress("TooGenericExceptionCaught")
                    val call = try {
                        buildMockCall(
                            mockRepository = mockRepository,
                            client = scope,
                            request = request,
                            key = mockMatch.key,
                            statusCode = step.statusCode,
                            mediaType = step.mediaType,
                            exampleName = step.exampleName,
                            delayMs = if (delayApplied) null else mockMatch.delayMs
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        val latest = stateRepository.getStateSnapshot()
                        if (latest.revision != snapshot.revision) {
                            snapshot = latest
                            continue
                        }
                        logger.w(
                            throwable = e
                        ) { "$method $path -> ERROR (could not load selected mock response)" }
                        throw e
                    }
                    if (call == null) {
                        val latest = stateRepository.getStateSnapshot()
                        if (latest.revision != snapshot.revision) {
                            snapshot = latest
                            continue
                        }
                    }
                    checkNotNull(value = call) {
                        "Selected mock response ${mockMatch.key.compositeKey} " +
                            "${step.statusCode}/${step.mediaType}/${step.exampleName} is unavailable"
                    }
                    delayApplied = true
                    currentCoroutineContext().ensureActive()
                    val accepted = if (operationState is OperationMockState.Sequence) {
                        stateRepository.compareAndAdvanceSequence(
                            key = mockMatch.key,
                            expectedRevision = snapshot.revision,
                            expectedSequence = operationState
                        )
                    } else {
                        stateRepository.getStateSnapshot().revision == snapshot.revision
                    }
                    if (!accepted) {
                        call.response.rawContent.cancel(cause = null)
                        snapshot = stateRepository.getStateSnapshot()
                        continue
                    }
                    logger.d {
                        "$method $path -> MOCK ${step.statusCode}/${step.mediaType}/${step.exampleName}"
                    }
                    acceptedCall = call
                }
                acceptedCall
            }
        }
    }

/**
 * Extracts a request's body as text for
 * [com.worldline.devview.networkmock.core.model.RequestBodyMatch] matching, without consuming
 * or mutating anything `execute(requestBuilder)` still needs to send.
 *
 * Only [OutgoingContent.ByteArrayContent] is read — this covers Ktor's own `TextContent`, the
 * shape content negotiation produces for a JSON-serialized request body — because its
 * [OutgoingContent.ByteArrayContent.bytes] is a pure, repeatable read of bytes already fully
 * materialized in memory, not a stream: calling it here doesn't consume anything the later
 * `execute(requestBuilder)` call needs, and [content] itself is never touched or replaced. Any
 * other content shape (a streaming [OutgoingContent.ReadChannelContent]/
 * [OutgoingContent.WriteChannelContent], multipart, no content) returns `null` rather than risk
 * consuming a body that still needs to reach the network intact — see #83's scope decision:
 * body matching only applies when reading it is free.
 *
 * @param content The request's already-built body, from [io.ktor.client.request.HttpRequestData.body]
 * @return The decoded body text, or `null` if [content] isn't an [OutgoingContent.ByteArrayContent]
 */
@Suppress("DocumentationOverPrivateFunction")
private fun extractRequestBodyText(content: OutgoingContent): String? =
    (content as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString()

/**
 * Builds the [Throwable] to throw for a simulated [FailureKind], mirroring what a real Ktor
 * HTTP engine throws for the equivalent real condition so an app's existing error handling
 * exercises the same code path against the simulated failure as it would the real one.
 *
 * `NamedArguments` is suppressed below because on the JVM target, [IOException] is a plain
 * `java.io.IOException` constructor with no retained parameter name to reference.
 *
 * @param kind Which failure to simulate
 * @param requestData The original request data, used to build a realistic timeout exception
 * @return The exception to throw — never returns normally, the caller always `throw`s the result
 */
@Suppress("DocumentationOverPrivateFunction", "NamedArguments")
private fun simulatedFailure(kind: FailureKind, requestData: HttpRequestData): Throwable =
    when (kind) {
        FailureKind.TIMEOUT -> HttpRequestTimeoutException(request = requestData)
        FailureKind.CONNECTION_REFUSED ->
            IOException("Connection refused (simulated by DevView NetworkMock)")
    }

/**
 * Loads the declared `(statusCode, exampleName)` variant and builds a mock [HttpClientCall] for
 * it, applying [delayMs] after loading the response. Shared by [OperationMockState.Mock] and
 * [OperationMockState.Sequence] branches, which differ only in where the pair comes from.
 *
 * @return The call to return, or `null` if the variant is unavailable. The caller revalidates
 *   the selection and fails closed if the unavailable variant is still selected.
 */
@Suppress("DocumentationOverPrivateFunction")
private suspend fun buildMockCall(
    mockRepository: MockConfigRepository,
    client: HttpClient,
    request: HttpRequestData,
    key: OperationKey,
    statusCode: Int,
    mediaType: String,
    exampleName: String,
    delayMs: Long?
): HttpClientCall? {
    val mockResponse = mockRepository.loadMockResponse(
        key = key,
        statusCode = statusCode,
        mediaType = mediaType,
        exampleName = exampleName
    ) ?: return null
    delayMs?.let { ms -> delay(timeMillis = ms) }
    return createMockHttpClientCall(
        client = client,
        requestData = request,
        statusCode = HttpStatusCode.fromValue(value = mockResponse.statusCode),
        content = mockResponse.content,
        contentType = mockResponse.contentType,
        headers = mockResponse.headers
    )
}

/**
 * Creates a mock [HttpClientCall] without making an actual network request.
 *
 * Constructs a complete [HttpClientCall] that mimics a real HTTP response but
 * without any network activity. Used by the plugin to return mock responses.
 *
 * @param client The [HttpClient] instance
 * @param requestData The original request data
 * @param statusCode The HTTP status code for the mock response
 * @param content The response body content as a string
 * @param contentType The response's declared media type, or empty to omit the derived header
 *   (see [com.worldline.devview.networkmock.core.model.MockResponse.contentType])
 * @param headers Additional headers declared on the response (see
 *   [com.worldline.devview.networkmock.core.model.MockResponse.headers]) — merged over the
 *   [contentType]-derived `Content-Type`, not replacing it, unless the spec explicitly
 *   declares its own `Content-Type` header, which then wins.
 * @return A mock [HttpClientCall] that appears as a real HTTP call to the application
 */
@Suppress("DocumentationOverPrivateFunction")
private fun createMockHttpClientCall(
    client: HttpClient,
    requestData: HttpRequestData,
    statusCode: HttpStatusCode,
    content: String,
    contentType: String,
    headers: Map<String, String>
): HttpClientCall {
    val responseData = HttpResponseData(
        statusCode = statusCode,
        requestTime = GMTDate(),
        headers = HeadersBuilder()
            .apply {
                if (contentType.isNotBlank()) {
                    set(name = HttpHeaders.ContentType, value = contentType)
                }
                headers.forEach { (name, value) -> set(name = name, value = value) }
            }.build(),
        version = HttpProtocolVersion.HTTP_1_1,
        body = ByteReadChannel(content = content.encodeToByteArray()),
        callContext = requestData.executionContext
    )

    return MockHttpClientCall(
        client = client,
        mockRequestData = requestData,
        mockResponseData = responseData
    )
}

/**
 * A mock implementation of [HttpClientCall] that returns a predefined response
 * without making an actual network request.
 *
 * Constructed by [createMockHttpClientCall] with the original request data and
 * a synthetic response. Both [request] and [response] are set immediately in
 * the secondary constructor so the call is fully usable upon creation.
 */
internal class MockHttpClientCall(client: HttpClient) : HttpClientCall(client) {
    constructor(
        client: HttpClient,
        mockRequestData: HttpRequestData,
        mockResponseData: HttpResponseData
    ) : this(client = client) {
        request = object : HttpRequest {
            override val call: HttpClientCall
                get() = this@MockHttpClientCall
            override val method: HttpMethod
                get() = mockRequestData.method
            override val url: Url
                get() = mockRequestData.url
            override val attributes: Attributes
                get() = mockRequestData.attributes
            override val content: OutgoingContent
                get() = mockRequestData.body
            override val headers: Headers
                get() = mockRequestData.headers
            override val coroutineContext: CoroutineContext
                get() = super.coroutineContext
        }
        response = object : HttpResponse() {
            override val call: HttpClientCall
                get() = this@MockHttpClientCall
            override val status: HttpStatusCode
                get() = mockResponseData.statusCode
            override val version: HttpProtocolVersion
                get() = mockResponseData.version
            override val requestTime: GMTDate
                get() = mockResponseData.requestTime
            override val responseTime: GMTDate
                get() = mockResponseData.responseTime

            @InternalAPI
            override val rawContent: ByteReadChannel
                get() = mockResponseData.body as? ByteReadChannel
                    ?: ByteReadChannel.Empty
            override val headers: Headers
                get() = mockResponseData.headers
            override val coroutineContext: CoroutineContext
                get() = mockResponseData.callContext
        }

        attributes.remove(key = AttributeKey(name = "CustomResponse"))
        if (mockResponseData.body !is ByteReadChannel) {
            attributes.put(
                key = AttributeKey(name = "CustomResponse"),
                value = mockResponseData.body
            )
        }
    }
}
