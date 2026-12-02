package me.weishu.kernelsu.data.lab

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.ksuApp
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSource
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Reads a string field, treating JSON null as absent.
 *
 * org.json's optString returns the *text* "null" for a JSON null value rather than an empty
 * string, so a provider that sends "content": null (most do, on a turn that only calls tools)
 * produced a literal "null" that passed every isNotEmpty check and was appended to the answer.
 * That is where the run of "nullnullnull" on screen came from.
 */
private fun JSONObject.textOrNull(key: String): String? =
    if (isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }

/** One tool the model may call. [parameters] is a JSON Schema object. */
data class LabTool(
    val name: String,
    val description: String,
    val parameters: JSONObject,
)

/** A tool invocation the model asked for. */
data class LabToolCall(val id: String, val name: String, val arguments: Map<String, String>)

/** What one turn produced: either text, tool calls, or both. */
data class LabTurn(
    val text: String?,
    val toolCalls: List<LabToolCall>,
    /** Summary of the model's reasoning, when the provider streams one. */
    val thinking: String? = null,
)

/**
 * A failure worth retrying: the free tier is rate limited per minute, and a transient 5xx is not
 * the request's fault. Carried as its own type so the session loop can tell it apart from a bad
 * key or a bad model, which must never be retried.
 */
class TransientHttpException(val code: Int, message: String) : IOException(message)

/** What a stream emits while it runs. */
sealed interface StreamEvent {
    /** A piece of the visible answer, already Markdown. */
    data class Text(val delta: String) : StreamEvent

    /** A piece of the reasoning summary. The page folds this away behind a disclosure. */
    data class Thinking(val delta: String) : StreamEvent

    /** The turn is complete; [turn] is what the session loop needs to continue. */
    data class Done(val turn: LabTurn) : StreamEvent
}

/**
 * Client for the three request shapes the lab supports.
 *
 * They are not interchangeable spellings of one API. The differences that matter here are where
 * the system prompt goes, how tools are declared, how a tool call is represented on the way back,
 * which field holds the assistant text, and for streaming, which event names carry the deltas.
 * Each branch is written against its provider's own documented body rather than a lowest common
 * denominator, because a "compatible" body silently drops tools on two of the three.
 */
class LabClient(private val settings: LabSettingsRepository) {

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    /**
     * Everything one HTTP call needs, resolved up front.
     *
     * The settings repository holds *one* provider - the one the user picked - but not every call
     * belongs to it: translation deliberately runs on the built-in free tier so a user who has
     * configured nothing still gets it, and must not be charged their own key for a small job. So
     * the provider is resolved per call instead of read from settings inside the body builders,
     * which would have forced a global mutable state and made two concurrent calls fight.
     */
    private data class Target(
        val url: String,
        val key: String,
        val protocol: LabProtocol,
        val model: String,
        val thinking: LabThinking,
    )

    /** The call's target: an explicit provider wins, otherwise whatever is configured. */
    private fun target(
        provider: LabProvider? = null,
        model: String? = null,
    ): Target {
        if (provider == null) {
            return Target(
                url = settings.endpoint,
                key = settings.apiKey,
                protocol = settings.protocol,
                model = model ?: settings.model,
                thinking = settings.thinking,
            )
        }
        return Target(
            url = provider.endpointFor(provider.baseUrl),
            key = if (provider == LabProvider.Free) FREE_API_KEY else settings.apiKey,
            protocol = provider.protocol,
            model = model ?: provider.defaultModel,
            thinking = settings.thinking,
        )
    }

    /**
     * Streams one request, emitting deltas as they arrive.
     *
     * The final [StreamEvent.Done] carries the assembled turn, which is what the session loop
     * needs to either run tools or finish. A failure closes the flow with the exception.
     */
    fun stream(
        system: String,
        messages: List<JSONObject>,
        toolResults: List<Pair<LabToolCall, String>>,
        tools: List<LabTool>,
    ): Flow<StreamEvent> = channelFlow {
        val body = buildBody(system, messages, toolResults, tools, stream = true)
        val call = ksuApp.okhttpClient.newCall(buildRequest(body))
        android.util.Log.w("XenonLab", "URL " + settings.endpoint)
        // Cancelling the collector must cancel the socket, or a stopped analysis keeps the
        // connection, and its token usage, alive until the server closes it.
        //
        // invokeOnClose, not awaitClose: awaitClose throws unless it is called directly from the
        // producer, and wrapping it in launch() puts it in a child coroutine instead.
        invokeOnClose { call.cancel() }
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val raw = response.body.string()
                    android.util.Log.w("XenonLab", "ERR " + response.code + " " + raw)
                    // 429 and 5xx from a free model are transient: OpenRouter rate-limits the
                    // shared free tier per minute, and one analysis sends several requests in a
                    // row (one per tool round), so the later rounds are what trip it. Retrying
                    // here is what keeps a multi-round analysis from dying halfway.
                    if (response.code == 429 || response.code >= 500) {
                        throw TransientHttpException(response.code, extractError(raw))
                    }
                    throw IOException("HTTP " + response.code + ": " + extractError(raw))
                }
                val source = response.body.source()
                when (settings.protocol) {
                    LabProtocol.OpenAiChat -> readOpenAiChat(source) { send(it) }
                    LabProtocol.OpenAiResponses -> readOpenAiResponses(source) { send(it) }
                    LabProtocol.AnthropicMessages -> readAnthropic(source) { send(it) }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            close(e)
        } finally {
            call.cancel()
        }
    }
        // channelFlow runs in the collector's context, and the collector is a ViewModel coroutine
        // on the main thread. Without this, call.execute() blocks the UI thread and Android throws
        // NetworkOnMainThreadException before a single byte is sent. flowOn moves the whole producer
        // — the blocking call and both SSE readers — onto IO.
        .flowOn(Dispatchers.IO)

    /**
     * One non-streaming completion against an explicitly chosen provider.
     *
     * Used by the module translator, which runs on the built-in free tier regardless of what the
     * user configured for analysis: a translation is a short, mechanical job, and spending the
     * user's own quota on it - or refusing to translate at all because no key is set - would both
     * be wrong. Tools are never sent, so the reply is plain text.
     */
    suspend fun complete(
        system: String,
        user: String,
        provider: LabProvider? = null,
        model: String? = null,
        maxTokens: Int = 2048,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val t = target(provider, model)
            val body = when (t.protocol) {
                LabProtocol.OpenAiChat -> JSONObject()
                    .put("model", t.model)
                    .put(
                        "messages",
                        JSONArray()
                            .put(JSONObject().put("role", "system").put("content", system))
                            .put(JSONObject().put("role", "user").put("content", user)),
                    )
                    .put("stream", false)
                    .put("max_tokens", maxTokens)

                LabProtocol.OpenAiResponses -> JSONObject()
                    .put("model", t.model)
                    .put("instructions", system)
                    .put(
                        "input",
                        JSONArray().put(
                            JSONObject()
                                .put("role", "user")
                                .put(
                                    "content",
                                    JSONArray().put(
                                        JSONObject().put("type", "input_text").put("text", user)
                                    )
                                )
                        )
                    )
                    .put("stream", false)
                    .put("max_output_tokens", maxTokens)

                LabProtocol.AnthropicMessages -> JSONObject()
                    .put("model", t.model)
                    .put("system", system)
                    .put(
                        "messages",
                        JSONArray().put(
                            JSONObject().put("role", "user").put("content", user)
                        ),
                    )
                    .put("stream", false)
                    .put("max_tokens", maxTokens)
            }
            val request = Request.Builder()
                .url(t.url)
                .post(body.toString().toRequestBody(jsonMedia))
                .apply {
                    if (t.protocol == LabProtocol.AnthropicMessages) {
                        header("x-api-key", t.key)
                        header("anthropic-version", ANTHROPIC_VERSION)
                    } else {
                        header("Authorization", "Bearer " + t.key)
                    }
                }
                .build()
            // Per-request deadline.
            //
            // execute() blocks the IO thread and does not observe coroutine cancellation, so a
            // withTimeoutOrNull around this call cannot stop it: the timer fires, the coroutine is
            // marked cancelled, and the socket read carries on regardless. The page then sits on
            // its spinner until the provider decides to answer. The timeout has to live on the
            // request itself, where OkHttp honours it.
            val limited = ksuApp.okhttpClient.newBuilder()
                .callTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .connectTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build()
            val raw = limited.newCall(request).execute().use { response ->
                val text = response.body.string()
                if (!response.isSuccessful) {
                    android.util.Log.w("XenonLab", "COMPLETE ERR " + response.code + " " + text.take(400))
                    throw IOException("HTTP " + response.code + ": " + extractError(text))
                }
                text
            }
            val json = JSONObject(raw)
            val out = when (t.protocol) {
                LabProtocol.OpenAiChat -> parseOpenAiChat(json).text
                LabProtocol.OpenAiResponses -> parseOpenAiResponses(json).text
                LabProtocol.AnthropicMessages -> parseAnthropic(json).text
            }
            out?.trim().orEmpty()
        }
    }

    /** Non-streaming round trip, used by the "test connection" button. */
    suspend fun ping(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val body = buildBody(
                system = "Reply with the single word OK.",
                messages = listOf(JSONObject().put("role", "user").put("content", "ping")),
                toolResults = emptyList(),
                tools = emptyList(),
                stream = false,
            )
            val raw = ksuApp.okhttpClient.newCall(buildRequest(body)).execute().use { response ->
                val text = response.body.string()
                if (!response.isSuccessful) throw IOException("HTTP " + response.code + ": " + extractError(text))
                text
            }
            val json = JSONObject(raw)
            val text = when (settings.protocol) {
                LabProtocol.OpenAiChat -> parseOpenAiChat(json).text
                LabProtocol.OpenAiResponses -> parseOpenAiResponses(json).text
                LabProtocol.AnthropicMessages -> parseAnthropic(json).text
            }
            text?.trim().orEmpty().ifBlank { "(empty reply)" }
        }
    }

    // ---- request building -------------------------------------------------

    private fun buildRequest(body: JSONObject): Request = Request.Builder()
        .url(settings.endpoint)
        .post(body.toString().toRequestBody(jsonMedia))
        .apply {
            when (settings.protocol) {
                LabProtocol.AnthropicMessages -> {
                    header("x-api-key", settings.apiKey)
                    header("anthropic-version", ANTHROPIC_VERSION)
                }

                else -> header("Authorization", "Bearer " + settings.apiKey)
            }
        }
        .build()

    private fun buildBody(
        system: String,
        messages: List<JSONObject>,
        toolResults: List<Pair<LabToolCall, String>>,
        tools: List<LabTool>,
        stream: Boolean,
    ): JSONObject = when (settings.protocol) {
        LabProtocol.OpenAiChat -> openAiChatBody(system, messages, toolResults, tools, stream)
        LabProtocol.OpenAiResponses -> openAiResponsesBody(system, messages, toolResults, tools, stream)
        LabProtocol.AnthropicMessages -> anthropicBody(system, messages, toolResults, tools, stream)
    }

    private fun openAiChatBody(
        system: String,
        messages: List<JSONObject>,
        toolResults: List<Pair<LabToolCall, String>>,
        tools: List<LabTool>,
        stream: Boolean,
    ): JSONObject {
        val array = JSONArray()
        array.put(JSONObject().put("role", "system").put("content", system))

        // The transcript now carries each round's own tool results, attached to the assistant
        // message that asked for them. This loop only has to keep their order.
        //
        // They used to be appended at the very end instead, which is what produced
        // "An assistant message with 'tool_calls' must be followed by tool messages responding to
        // each 'tool_call_id'". With two rounds the array was
        //   assistant(tool_calls A), assistant(tool_calls B), tool(A), tool(B)
        // and the spec requires each call's responses to come directly after its own assistant
        // message — so round one's calls were answered two messages too late, every time.
        messages.forEach { message ->
            // A tool round produces an assistant turn with no visible text, because the model's
            // words went into its reasoning and not into content. The schema allows content to be
            // null there; several gateways reject the empty string that orEmpty() would produce.
            if (message.optString("role") == "assistant" &&
                message.optString("content").isBlank() &&
                message.has("tool_calls")
            ) {
                array.put(message.put("content", JSONObject.NULL))
            } else {
                array.put(message)
            }
        }

        // No tool results are appended here.
        //
        // The transcript already carries each round's results, attached to the assistant message
        // that asked for them. Adding the caller's `toolResults` at the end put them in twice — the
        // second copy sat after the last assistant message with no tool_calls in front of it, which
        // is what produced "Messages with role 'tool' must be a response to a preceding message
        // with 'tool_calls'". The parameter is kept for the other two protocols, which build their
        // own message lists, but Chat Completions serialises the transcript and nothing else.
        return JSONObject()
            .put("model", settings.model)
            .put("messages", array)
            .put("stream", stream)
            .apply {
                // reasoning_effort is an OpenAI o-series / DeepSeek reasoner field; a model that
                // does not know it ignores the key rather than failing the request.
                put("reasoning_effort", settings.thinking.wire)
            }
            .apply {
                if (tools.isNotEmpty()) {
                    put(
                        "tools",
                        JSONArray(tools.map { tool ->
                            JSONObject()
                                .put("type", "function")
                                .put(
                                    "function",
                                    JSONObject()
                                        .put("name", tool.name)
                                        .put("description", tool.description)
                                        .put("parameters", tool.parameters),
                                )
                        }),
                    )
                    put("tool_choice", "auto")
                }
            }
    }

    private fun openAiResponsesBody(
        system: String,
        messages: List<JSONObject>,
        toolResults: List<Pair<LabToolCall, String>>,
        tools: List<LabTool>,
        stream: Boolean,
    ): JSONObject {
        // The Responses API takes a flat input list where tool results are their own item type
        // and carry call_id, not tool_call_id.
        val input = JSONArray()
        messages.forEach { message ->
            val role = message.optString("role", "user")
            if (role == "assistant") {
                message.optString("content").takeIf { it.isNotBlank() }?.let {
                    input.put(JSONObject().put("role", "assistant").put("content", it))
                }
                message.optJSONArray("tool_calls")?.let { calls ->
                    for (i in 0 until calls.length()) {
                        val call = calls.getJSONObject(i)
                        // The transcript keeps the Chat Completions shape, so name and arguments
                        // live under "function"; Responses wants them flat on the item.
                        val fn = call.optJSONObject("function")
                        input.put(
                            JSONObject()
                                .put("type", "function_call")
                                .put("call_id", call.optString("id"))
                                .put("name", fn?.optString("name").orEmpty())
                                .put("arguments", fn?.optString("arguments", "{}") ?: "{}")
                        )
                    }
                }
            } else if (role == "tool") {
                // The transcript's tool rows are Chat Completions shaped; Responses wants its own
                // function_call_output item, tied by call_id.
                input.put(
                    JSONObject()
                        .put("type", "function_call_output")
                        .put("call_id", message.optString("tool_call_id"))
                        .put("output", message.optString("content"))
                )
            } else {
                input.put(JSONObject().put("role", role).put("content", message.optString("content")))
            }
        }
        return JSONObject()
            .put("model", settings.model)
            .put("instructions", system)
            .put("input", input)
            .put("stream", stream)
            .put("reasoning", JSONObject().put("effort", settings.thinking.wire))
            .apply {
                if (tools.isNotEmpty()) {
                    put(
                        "tools",
                        JSONArray(tools.map { tool ->
                            JSONObject()
                                .put("type", "function")
                                .put("name", tool.name)
                                .put("description", tool.description)
                                .put("parameters", tool.parameters)
                        }),
                    )
                }
            }
    }

    private fun anthropicBody(
        system: String,
        messages: List<JSONObject>,
        toolResults: List<Pair<LabToolCall, String>>,
        tools: List<LabTool>,
        stream: Boolean,
    ): JSONObject {
        // Anthropic keeps the system prompt out of messages, and puts every tool result of one
        // turn into a single user message as content blocks.
        val array = JSONArray()
        var pendingBlocks = JSONArray()
        messages.forEach { message ->
            val role = message.optString("role", "user")
            if (role == "assistant") {
                if (pendingBlocks.length() > 0) {
                    array.put(JSONObject().put("role", "user").put("content", pendingBlocks))
                    pendingBlocks = JSONArray()
                }
                val blocks = JSONArray()
                message.optString("content").takeIf { it.isNotBlank() }?.let {
                    blocks.put(JSONObject().put("type", "text").put("text", it))
                }
                message.optJSONArray("tool_calls")?.let { calls ->
                    for (i in 0 until calls.length()) {
                        val call = calls.getJSONObject(i)
                        val fn = call.optJSONObject("function")
                        blocks.put(
                            JSONObject()
                                .put("type", "tool_use")
                                .put("id", call.optString("id"))
                                .put("name", fn?.optString("name").orEmpty())
                                .put("input", JSONObject(fn?.optString("arguments", "{}") ?: "{}"))
                        )
                    }
                }
                array.put(JSONObject().put("role", "assistant").put("content", blocks))
            } else if (role == "tool") {
                // Every tool_result of one round belongs in a single user message. The transcript
                // stores them as separate Chat Completions rows, so they are collected here and
                // flushed as one block when the next assistant message starts — or at the end.
                pendingBlocks.put(
                    JSONObject()
                        .put("type", "tool_result")
                        .put("tool_use_id", message.optString("tool_call_id"))
                        .put("content", message.optString("content"))
                )
            } else {
                if (pendingBlocks.length() > 0) {
                    array.put(JSONObject().put("role", "user").put("content", pendingBlocks))
                    pendingBlocks = JSONArray()
                }
                array.put(
                    JSONObject().put("role", "user")
                        .put("content", message.optString("content"))
                )
            }
        }
        if (pendingBlocks.length() > 0) {
            array.put(JSONObject().put("role", "user").put("content", pendingBlocks))
        }
        return JSONObject()
            .put("model", settings.model)
            .put("system", system)
            .put("messages", array)
            .put("stream", stream)
            .put("max_tokens", MAX_TOKENS)
            .apply {
                if (tools.isNotEmpty()) {
                    put(
                        "tools",
                        JSONArray(tools.map { tool ->
                            JSONObject()
                                .put("name", tool.name)
                                .put("description", tool.description)
                                .put("input_schema", tool.parameters)
                        }),
                    )
                }
            }
    }

    // ---- streaming readers ------------------------------------------------
    //
    // Every provider speaks server-sent events: one JSON object per data: line. Only the meaning
    // of that object differs, so the transport is one helper and each protocol gets a small
    // reader on top of it.

    /**
     * Returns the next `data:` payload, or null at the end of the stream.
     *
     * Keep-alive comments, blank lines and the `[DONE]` sentinel are skipped here so the readers
     * never have to think about them.
     */
    private fun nextPayload(source: BufferedSource): String? {
        while (true) {
            val line = source.readUtf8Line() ?: return null
            if (!line.startsWith("data:")) continue
            val payload = line.removePrefix("data:").trim()
            if (payload.isEmpty() || payload == "[DONE]") continue
            return payload
        }
    }

    private suspend fun readOpenAiChat(
        source: BufferedSource,
        emit: suspend (StreamEvent) -> Unit,
    ) {
        val text = StringBuilder()
        val thinking = StringBuilder()
        // Control-token stripping for the visible answer; see [StreamMarkupFilter].
        val markup = StreamMarkupFilter()
        // Keyed by tool call index with a stable fallback id. RikkaHub does the same
        // (toolIdsByIndex + "<responseId>:tool-<index>"): a missing id must not collapse several
        // calls onto one key.
        val order = mutableListOf<Int>()
        val ids = mutableMapOf<Int, String>()
        val names = mutableMapOf<Int, String>()
        val args = mutableMapOf<Int, StringBuilder>()
        /** id to the slot it occupies, for servers that omit the per-call index. */
        val seenIds = mutableMapOf<String, Int>()
        /** The next slot to hand out when a call arrives without an index. */
        var nextImplicitIndex = 0
        var responseId: String? = null

        while (true) {
            val payload = nextPayload(source) ?: break
            val json = runCatching { JSONObject(payload) }.getOrNull() ?: continue
            responseId = responseId ?: json.textOrNull("id")
            val delta = json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("delta")
                ?: continue
            delta.textOrNull("reasoning_content")?.let {
                thinking.append(it)
                emit(StreamEvent.Thinking(it))
            }
            delta.textOrNull("content")?.let {
                text.append(it)
                // The raw text is kept whole for the transcript, but only the part that is
                // actually prose is shown: see [StreamMarkupFilter].
                markup.feed(it).takeIf { clean -> clean.isNotEmpty() }?.let { clean ->
                    emit(StreamEvent.Text(clean))
                }
            }
            delta.optJSONArray("tool_calls")?.let { calls ->
                var fallback = nextImplicitIndex
                for (i in 0 until calls.length()) {
                    val call = calls.getJSONObject(i)
                    val fn = call.optJSONObject("function")
                    val callId = call.textOrNull("id")
                    // The wire index is what the spec provides and what every conforming server
                    // sends. Some gateways omit it, and then "position within this chunk" is NOT a
                    // substitute: two independent calls arriving in two separate chunks are both at
                    // position 0, so keying on it merged them into one and the request went back
                    // with a tool_calls entry that had no matching tool message — which is exactly
                    // the 400 "insufficient tool messages following tool_calls message".
                    //
                    // So an id that has been seen before is a later slice of that call, and an id
                    // that has not is a new call, taking the next free slot.
                    val index = if (call.has("index")) {
                        call.optInt("index", i)
                    } else {
                        val existing = callId?.let { seenIds[it] }
                        if (existing != null) {
                            existing
                        } else {
                            while (fallback in ids) fallback++
                            nextImplicitIndex = fallback + 1
                            fallback
                        }
                    }
                    if (index !in ids) {
                        order += index
                        val assigned = callId ?: ((responseId ?: "response") + ":tool-" + index)
                        ids[index] = assigned
                        callId?.let { seenIds[it] = index }
                        names[index] = fn?.textOrNull("name").orEmpty()
                        args[index] = StringBuilder()
                    } else {
                        // The name can arrive in a later chunk than the id, so keep filling it.
                        fn?.textOrNull("name")?.takeIf { it.isNotEmpty() }
                            ?.let { names[index] = it }
                    }
                    fn?.textOrNull("arguments")?.let { args[index]?.append(it) }
                }
            }
        }
        // Release whatever the filter held back: it was not the start of a marker after all.
        markup.flush().takeIf { rest -> rest.isNotEmpty() }?.let { rest ->
            emit(StreamEvent.Text(rest))
        }
        emit(
            StreamEvent.Done(
                LabTurn(
                    text = text.toString().takeIf { it.isNotBlank() },
                    toolCalls = order.map { index ->
                        LabToolCall(
                            id = ids[index].orEmpty(),
                            name = names[index].orEmpty(),
                            arguments = parseArguments(args[index]?.toString().orEmpty()),
                        )
                    },
                    thinking = thinking.toString().takeIf { it.isNotBlank() },
                )
            )
        )
    }

    private suspend fun readOpenAiResponses(
        source: BufferedSource,
        emit: suspend (StreamEvent) -> Unit,
    ) {
        val text = StringBuilder()
        val thinking = StringBuilder()
        // Control-token stripping for the visible answer; see [StreamMarkupFilter].
        val markup = StreamMarkupFilter()
        // Three lookups, the way RikkaHub's ResponseApiStreamDecoder keeps them: item id -> call id,
        // output index -> call id, and the calls themselves. Argument deltas carry item_id on the
        // official API, only call_id on some gateways, and only output_index on others.
        val callIdByItemId = mutableMapOf<String, String>()
        val callIdByOutputIndex = mutableMapOf<Int, String>()
        val order = mutableListOf<String>()
        val names = mutableMapOf<String, String>()
        val args = mutableMapOf<String, StringBuilder>()

        fun startCall(callId: String, name: String, initial: String) {
            if (callId !in names) {
                order += callId
                names[callId] = name
                args[callId] = StringBuilder(initial)
            } else if (name.isNotEmpty()) {
                names[callId] = name
            }
        }

        fun resolveCallId(json: JSONObject): String? {
            val itemId = json.textOrNull("item_id")
            val outputIndex = json.optInt("output_index", -1)
            return itemId?.let { callIdByItemId[it] ?: it }
                ?: json.textOrNull("call_id")
                ?: outputIndex.takeIf { it >= 0 }?.let { callIdByOutputIndex[it] }
        }

        while (true) {
            val payload = nextPayload(source) ?: break
            val json = runCatching { JSONObject(payload) }.getOrNull() ?: continue
            when (json.optString("type")) {
                "response.output_text.delta" -> json.textOrNull("delta")?.let {
                    text.append(it)
                    markup.feed(it).takeIf { clean -> clean.isNotEmpty() }?.let { clean ->
                        emit(StreamEvent.Text(clean))
                    }
                }

                "response.reasoning_summary_text.delta",
                "response.reasoning_text.delta",
                -> json.textOrNull("delta")?.let {
                    thinking.append(it)
                    emit(StreamEvent.Thinking(it))
                }

                "response.output_item.added" -> {
                    val item = json.optJSONObject("item") ?: continue
                    if (item.optString("type") == "function_call") {
                        // The spec makes item.id optional and call_id required, so fall back to it.
                        val itemId = item.textOrNull("id") ?: item.textOrNull("call_id")
                        val callId = item.textOrNull("call_id") ?: itemId ?: continue
                        if (itemId != null) callIdByItemId[itemId] = callId
                        json.optInt("output_index", -1).takeIf { it >= 0 }
                            ?.let { callIdByOutputIndex[it] = callId }
                        // Some gateways put the whole argument string in the item itself.
                        startCall(
                            callId = callId,
                            name = item.textOrNull("name").orEmpty(),
                            initial = item.textOrNull("arguments").orEmpty(),
                        )
                    }
                }

                "response.function_call_arguments.delta" -> {
                    val callId = resolveCallId(json) ?: continue
                    if (callId !in names) startCall(callId, "", "")
                    json.textOrNull("delta")?.let { args[callId]?.append(it) }
                }

                "error", "response.failed" -> {
                    val message = json.optJSONObject("error")?.textOrNull("message")
                        ?: json.optJSONObject("response")?.optJSONObject("error")?.textOrNull("message")
                        ?: json.textOrNull("message")
                    if (!message.isNullOrBlank()) throw IOException(message)
                }
            }
        }
        // Release whatever the filter held back: it was not the start of a marker after all.
        markup.flush().takeIf { rest -> rest.isNotEmpty() }?.let { rest ->
            emit(StreamEvent.Text(rest))
        }
        emit(
            StreamEvent.Done(
                LabTurn(
                    text = text.toString().takeIf { it.isNotBlank() },
                    toolCalls = order.map { callId ->
                        LabToolCall(
                            id = callId,
                            name = names[callId].orEmpty(),
                            arguments = parseArguments(args[callId]?.toString().orEmpty()),
                        )
                    },
                    thinking = thinking.toString().takeIf { it.isNotBlank() },
                )
            )
        )
    }

    private suspend fun readAnthropic(
        source: BufferedSource,
        emit: suspend (StreamEvent) -> Unit,
    ) {
        val text = StringBuilder()
        // Control-token stripping for the visible answer; see [StreamMarkupFilter].
        val markup = StreamMarkupFilter()
        val thinking = StringBuilder()
        // Anthropic names each block by content-block index and gives tool_use its own id, while the
        // argument fragments carry only the index, so the block is remembered from
        // content_block_start the way RikkaHub's ClaudeStreamDecoder does it.
        val order = mutableListOf<Int>()
        val blockId = mutableMapOf<Int, String>()
        val blockName = mutableMapOf<Int, String>()
        val blockArgs = mutableMapOf<Int, StringBuilder>()
        var currentIndex = -1

        while (true) {
            val payload = nextPayload(source) ?: break
            val json = runCatching { JSONObject(payload) }.getOrNull() ?: continue
            when (json.optString("type")) {
                "content_block_start" -> {
                    currentIndex = json.optInt("index", -1)
                    val block = json.optJSONObject("content_block") ?: continue
                    if (block.optString("type") == "tool_use") {
                        val index = currentIndex
                        order += index
                        blockId[index] = block.textOrNull("id").orEmpty()
                        blockName[index] = block.textOrNull("name").orEmpty()
                        blockArgs[index] = StringBuilder()
                    }
                }

                "content_block_delta" -> {
                    val delta = json.optJSONObject("delta") ?: continue
                    val index = json.optInt("index", currentIndex)
                    when (delta.optString("type")) {
                        "text_delta" -> delta.textOrNull("text")?.let {
                            text.append(it)
                            markup.feed(it).takeIf { clean -> clean.isNotEmpty() }?.let { clean ->
                                emit(StreamEvent.Text(clean))
                            }
                        }

                        "thinking_delta" -> delta.textOrNull("thinking")?.let {
                            thinking.append(it)
                            emit(StreamEvent.Thinking(it))
                        }

                        "input_json_delta" -> delta.textOrNull("partial_json")
                            ?.let { blockArgs[index]?.append(it) }
                    }
                }

                "error" -> {
                    val message = json.optJSONObject("error")?.textOrNull("message")
                        ?: json.textOrNull("message")
                    if (!message.isNullOrBlank()) throw IOException(message)
                }
            }
        }
        // Release whatever the filter held back: it was not the start of a marker after all.
        markup.flush().takeIf { rest -> rest.isNotEmpty() }?.let { rest ->
            emit(StreamEvent.Text(rest))
        }
        emit(
            StreamEvent.Done(
                LabTurn(
                    text = text.toString().takeIf { it.isNotBlank() },
                    toolCalls = order.map { index ->
                        LabToolCall(
                            id = blockId[index].orEmpty(),
                            name = blockName[index].orEmpty(),
                            arguments = parseArguments(blockArgs[index]?.toString().orEmpty()),
                        )
                    },
                    thinking = thinking.toString().takeIf { it.isNotBlank() },
                )
            )
        )
    }

    // ---- reply parsing for the non-streaming path -------------------------

    private fun parseOpenAiChat(json: JSONObject): LabTurn {
        val message = json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")
            ?: return LabTurn(null, emptyList())
        val calls = mutableListOf<LabToolCall>()
        message.optJSONArray("tool_calls")?.let { array ->
            for (i in 0 until array.length()) {
                val call = array.getJSONObject(i)
                val fn = call.optJSONObject("function") ?: continue
                calls += LabToolCall(
                    id = call.optString("id"),
                    name = fn.optString("name"),
                    arguments = parseArguments(fn.optString("arguments")),
                )
            }
        }
        return LabTurn(
            text = message.textOrNull("content"),
            toolCalls = calls,
            thinking = message.textOrNull("reasoning_content"),
        )
    }

    private fun parseOpenAiResponses(json: JSONObject): LabTurn {
        val text = StringBuilder()
        val thinking = StringBuilder()
        val calls = mutableListOf<LabToolCall>()
        json.optJSONArray("output")?.let { output ->
            for (i in 0 until output.length()) {
                val item = output.getJSONObject(i)
                when (item.optString("type")) {
                    "message" -> item.optJSONArray("content")?.let { content ->
                        for (j in 0 until content.length()) {
                            val part = content.getJSONObject(j)
                            if (part.optString("type") == "output_text") {
                                part.textOrNull("text")?.let { text.append(it) }
                            }
                        }
                    }

                    "reasoning" -> item.optJSONArray("summary")?.let { summary ->
                        for (j in 0 until summary.length()) {
                            summary.getJSONObject(j).textOrNull("text")?.let { thinking.append(it) }
                        }
                    }

                    "function_call" -> calls += LabToolCall(
                        id = item.optString("call_id").ifBlank { item.optString("id") },
                        name = item.optString("name"),
                        arguments = parseArguments(item.optString("arguments")),
                    )
                }
            }
        }
        // A refusal is still an answer worth showing rather than an empty bubble.
        if (text.isBlank()) {
            json.textOrNull("output_text")?.let { text.append(it) }
        }
        return LabTurn(
            text = text.toString().takeIf { it.isNotBlank() },
            toolCalls = calls,
            thinking = thinking.toString().takeIf { it.isNotBlank() },
        )
    }

    private fun parseAnthropic(json: JSONObject): LabTurn {
        val text = StringBuilder()
        val thinking = StringBuilder()
        val calls = mutableListOf<LabToolCall>()
        json.optJSONArray("content")?.let { content ->
            for (i in 0 until content.length()) {
                val block = content.getJSONObject(i)
                when (block.optString("type")) {
                    "text" -> block.textOrNull("text")?.let { text.append(it) }
                    "thinking" -> block.textOrNull("thinking")?.let { thinking.append(it) }
                    "tool_use" -> calls += LabToolCall(
                        id = block.optString("id"),
                        name = block.optString("name"),
                        arguments = block.optJSONObject("input")?.let { input ->
                            input.keys().asSequence().associateWith { key -> input.optString(key) }
                        }.orEmpty(),
                    )
                }
            }
        }
        return LabTurn(
            text = text.toString().takeIf { it.isNotBlank() },
            toolCalls = calls,
            thinking = thinking.toString().takeIf { it.isNotBlank() },
        )
    }

    /**
     * Reads tool arguments as a string map.
     *
     * Every tool this app declares takes only string parameters, so flattening here keeps the
     * dispatch table simple; a nested object is stringified rather than dropped.
     */
    private fun parseArguments(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val json = JSONObject(raw)
            json.keys().asSequence().associateWith { key ->
                when (val value = json.opt(key)) {
                    null, JSONObject.NULL -> ""
                    is String -> value
                    else -> value.toString()
                }
            }
        }.getOrDefault(emptyMap())
    }

    /** Pulls a readable message out of an error body, which differs per provider. */
    private fun extractError(body: String): String = runCatching {
        val json = JSONObject(body)
        json.optJSONObject("error")?.let { err ->
            return@runCatching err.optString("message").ifBlank { err.toString() }
        }
        json.optString("message").ifBlank { body.take(400) }
    }.getOrElse { body.take(400) }

    companion object {
        /** Deadline for one model call, covering connect, write, read and the whole exchange. */
        private const val REQUEST_TIMEOUT_SECONDS = 12L
        private const val ANTHROPIC_VERSION = "2023-06-01"
        private const val MAX_TOKENS = 8192
    }
}

/**
 * Drops the model's own control tokens from the visible answer.
 *
 * When tools are withdrawn for the final turn some servers still emit the call as text, wrapped
 * in the model's control tokens (`<|DSML| ... name="run_shell" ... |>`), instead of using the
 * structured `tool_calls` field. Rendered as Markdown that is a wall of pseudo-XML in the middle
 * of an explanation.
 *
 * Only `<|` … `|>` is treated as a marker, so ordinary text that happens to contain `<` (an HTML
 * tag in a code sample, a comparison) passes through untouched. The filter runs on the stream
 * because the answer is displayed as it arrives: anything that could still be the start of a
 * marker is held back until it either completes or turns out to be ordinary text.
 */
internal class StreamMarkupFilter {

    private val buffer = StringBuilder()
    private var dropping = false

    fun feed(delta: String): String {
        if (delta.isEmpty()) return ""
        buffer.append(delta)
        val out = StringBuilder()
        while (true) {
            if (dropping) {
                val close = buffer.indexOf(CLOSE)
                if (close < 0) {
                    // Still inside the marker: keep only enough to spot the closing token.
                    trimToTail(buffer, CLOSE.length - 1)
                    return out.toString()
                }
                buffer.delete(0, close + CLOSE.length)
                dropping = false
                continue
            }
            val open = buffer.indexOf(OPEN)
            if (open < 0) {
                // Emit everything that cannot be the beginning of a marker.
                val keep = partialSuffix(buffer, OPEN)
                out.append(buffer, 0, buffer.length - keep)
                buffer.delete(0, buffer.length - keep)
                return out.toString()
            }
            out.append(buffer, 0, open)
            buffer.delete(0, open)
            dropping = true
        }
    }

    /** Whatever is still held back when the stream ends is not a marker after all. */
    fun flush(): String {
        if (dropping) {
            buffer.setLength(0)
            dropping = false
            return ""
        }
        val rest = buffer.toString()
        buffer.setLength(0)
        return rest
    }

    private fun trimToTail(builder: StringBuilder, keep: Int) {
        if (builder.length > keep) builder.delete(0, builder.length - keep)
    }

    /** Length of the longest tail of [builder] that is a prefix of [token]. */
    private fun partialSuffix(builder: StringBuilder, token: String): Int {
        val max = minOf(token.length - 1, builder.length)
        for (length in max downTo 1) {
            val tail = builder.substring(builder.length - length)
            if (token.startsWith(tail)) return length
        }
        return 0
    }

    private companion object {
        const val OPEN = "<|"
        const val CLOSE = "|>"
    }
}
