package me.weishu.kernelsu.data.lab

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import org.json.JSONArray
import org.json.JSONObject

/** What the UI shows while a run is in progress. */
data class LabProgress(
    val round: Int = 0,
    val toolCalls: Int = 0,
    /** Name of the tool currently running, empty between rounds. */
    val step: String = "",
)

/**
 * Drives one feature to completion.
 *
 * The loop is feature-agnostic: it streams a turn, runs whatever tools the model asked for,
 * appends the results and repeats until the model answers in text or the round budget runs out.
 * A feature never touches HTTP and the client never touches a feature.
 */
class LabSession(
    private val client: LabClient,
    private val settings: LabSettingsRepository,
    private val tools: ModuleFileTools = ModuleFileTools(),
    /** The language the prompt asks the model to answer and think in. */
    private val language: LabLanguage = LabLanguage.SimplifiedChinese,
) {

    /**
     * Runs [feature] and streams everything it produces.
     *
     * [onText] receives visible answer text as it arrives, [onThinking] the reasoning summary,
     * and [onProgress] the tool activity. All three fire on the caller's dispatcher, so the UI
     * can append straight from them.
     */
    suspend fun run(
        feature: LabFeature,
        userMessage: String,
        onText: (String) -> Unit = {},
        onThinking: (String) -> Unit = {},
        onProgress: (LabProgress) -> Unit = {},
    ): Result<String> {
        val transcript = mutableListOf<JSONObject>()
        transcript += JSONObject().put("role", "user").put("content", userMessage)

        var pendingResults: List<Pair<LabToolCall, String>> = emptyList()
        var totalCalls = 0
        val maxRounds = settings.maxToolRounds

        try {
            for (round in 0 until maxRounds) {
                onProgress(LabProgress(round = round + 1, toolCalls = totalCalls))
                // Each round restarts the visible answer. A tool round's text is the model
                // narrating what it is about to read ("let me check zygisksu_next"), which is not
                // part of the answer; keeping it appended the whole transcript's worth of asides
                // into the card, which is what the user saw as raw JSON and tool chatter.
                onText("")
                val turn = streamTurn(
                    feature = feature,
                    transcript = transcript,
                    pendingResults = pendingResults,
                    useTools = true,
                    onText = onText,
                    onThinking = onThinking,
                ).getOrElse { return Result.failure(it) }

                android.util.Log.w("XenonLoop", "round=" + round + " tools=" + turn.toolCalls.size +
                    " text=" + turn.text.orEmpty().take(120).replace("\n", " ") +
                    " thinking=" + turn.thinking.orEmpty().take(80).replace("\n", " "))
                if (turn.toolCalls.isEmpty()) {
                    // Text with no tool calls *looks* like the answer, but a model that narrates
                    // ("only one module, let me read its metadata") and then stops mid-analysis
                    // produces exactly that shape. Returning on the first bare text ended the run
                    // after the reasoning, with no report at all.
                    //
                    // So a turn only ends the loop when the text is actually usable: the feature
                    // has to be able to parse it. Anything else is kept as context and the model is
                    // asked again — which is what makes it go on and call the tools it just
                    // announced.
                    val text = turn.text.orEmpty()
                    // A tool-less feature has nothing left to read on a later turn, so its first
                    // text reply is always final (the feature's parser or raw view handles format).
                    if (feature.tools().isEmpty() || feature.acceptsAnswer(text)) {
                        return Result.success(text)
                    }
                    if (text.isNotBlank()) {
                        transcript += JSONObject().put("role", "assistant").put("content", text)
                    }
                    if (round == maxRounds - 1) {
                        return Result.success(text)
                    }
                    continue
                }

                // Record the assistant turn so the next request has the calls it must answer.
                //
                // The Chat Completions shape, exactly: { id, type: "function", function: {
                // name, arguments } }. A flat { id, name, arguments } is accepted by OpenAI itself
                // but rejected by stricter gateways with 400 "`function` is not set", because the
                // nested object is what the schema declares and what every server reads.
                //
                // Each protocol rewrites this into its own shape in LabClient: Responses flattens it
                // into separate function_call items, Anthropic into tool_use blocks.
                transcript += JSONObject()
                    .put("role", "assistant")
                    .put("content", turn.text.orEmpty())
                    .put(
                        "tool_calls",
                        JSONArray(turn.toolCalls.map { call ->
                            JSONObject()
                                .put("id", call.id)
                                .put("type", "function")
                                .put(
                                    "function",
                                    JSONObject()
                                        .put("name", call.name)
                                        // The arguments go back out as the JSON string the API
                                        // handed in, never re-serialised from the parsed map: a
                                        // tool with no parameters must still send "{}".
                                        .put(
                                            "arguments",
                                            runCatching {
                                                JSONObject(call.arguments as Map<*, *>).toString()
                                            }.getOrDefault("{}"),
                                        ),
                                )
                        }),
                    )

                val allowed = feature.tools().map { it.name }.toSet()
                val results = turn.toolCalls.map { call ->
                    totalCalls++
                    onProgress(
                        LabProgress(
                            round = round + 1,
                            toolCalls = totalCalls,
                            step = call.name,
                        )
                    )
                    val output = if (call.name in allowed) {
                        tools.execute(call.name, call.arguments)
                    } else {
                        // The model may only run tools the feature declared. A feature that
                        // widens later declares more; nothing is inherited silently.
                        "refused: " + call.name + " is not available for this task"
                    }
                    call to output
                }

                // Attach this round's results to the assistant message that asked for them, in
                // place. Appending them at the end of the whole request instead is what produced
                // "An assistant message with 'tool_calls' must be followed by tool messages
                // responding to each 'tool_call_id'": by round two the array read
                //   assistant(A), assistant(B), tool(A), tool(B)
                // while the spec requires each call's responses directly after its own assistant
                // message. The transcript is therefore the single source of order, and the client
                // only serialises it.
                results.forEach { (call, output) ->
                    transcript += JSONObject()
                        .put("role", "tool")
                        .put("tool_call_id", call.id)
                        .put("content", output)
                }
                // Still handed to the final turn, which asks for an answer with tools withdrawn.
                pendingResults = results
            }

            // Out of rounds: ask once more with tools withdrawn so there is always an answer.
            onProgress(LabProgress(round = maxRounds, toolCalls = totalCalls, step = "final"))
            onText("")
            val final = streamTurn(
                feature = feature,
                transcript = transcript,
                pendingResults = pendingResults,
                useTools = false,
                onText = onText,
                onThinking = onThinking,
            ).getOrElse { return Result.failure(it) }
            val answer = final.text
            return if (answer.isNullOrBlank()) {
                Result.failure(IllegalStateException("the model did not answer"))
            } else {
                Result.success(answer)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    /**
     * One streamed request, collected to completion, retried while the failure is transient.
     *
     * The free tier is rate limited per minute and one analysis fires a request per tool round, so
     * a 429 halfway through is expected rather than exceptional. Backing off and retrying keeps
     * the analysis alive; a bad key or an unknown model is not retried, because repeating it would
     * only waste the user's time.
     */
    private suspend fun streamTurn(
        feature: LabFeature,
        transcript: List<JSONObject>,
        pendingResults: List<Pair<LabToolCall, String>>,
        useTools: Boolean,
        onText: (String) -> Unit,
        onThinking: (String) -> Unit,
    ): Result<LabTurn> {
        var done: LabTurn? = null
        var attempt = 0
        while (true) {
        try {
            client.stream(
                system = feature.systemPrompt(language),
                messages = transcript,
                toolResults = pendingResults,
                tools = if (useTools) feature.tools() else emptyList(),
            ).collect { event ->
                when (event) {
                    is StreamEvent.Text -> onText(event.delta)
                    is StreamEvent.Thinking -> onThinking(event.delta)
                    is StreamEvent.Done -> done = event.turn
                }
            }
            val turn = done ?: return Result.failure(IllegalStateException("stream ended without a result"))
            return Result.success(turn)
        } catch (e: CancellationException) {
            throw e
        } catch (e: TransientHttpException) {
            // 2s, 4s, 8s — long enough for a per-minute window to free up, short enough that the
            // user is still watching. Four tries total, then give up and say why.
            if (attempt >= 3) return Result.failure(e)
            kotlinx.coroutines.delay(2_000L shl attempt)
            attempt += 1
            done = null
        } catch (e: Exception) {
            return Result.failure(e)
        }
        }
    }

    /** Counts the installed modules, so a report can say what it looked at. */
    suspend fun moduleCount(): Int = runCatching {
        tools.listModules().lines().count { it.isNotBlank() && !it.startsWith("(") }
    }.getOrDefault(0)
}
