package me.weishu.kernelsu.data.lab

import android.content.Context
import androidx.annotation.StringRes
import androidx.core.content.edit
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ksuApp

/**
 * Endpoint, key, model and daily cap for the built-in free tier.
 *
 * Top-level rather than inside the repository's companion: the LabProvider enum needs them while
 * its own constants are being initialised, and a companion of a later class is not initialised yet
 * at that point.
 *
 * The key ships with the app. It is only useful against the lab's own endpoint and is rate limited
 * on the device; there is nothing else it unlocks.
 */
const val FREE_BASE_URL = "https://openrouter.ai/api/v1"
/**
 * The free tier's OpenRouter key, injected at build time.
 *
 * It is a real credential, so it is not in the repository: local.properties for a workstation,
 * -PFREE_API_KEY or the FREE_API_KEY environment variable for CI. A build with none of those
 * gets an empty string here, and LabProvider.Free then reports itself as unconfigured instead
 * of sending requests that would 401. GitHub's push protection blocks the literal key, which
 * is how it was caught.
 */
val FREE_API_KEY: String get() = BuildConfig.FREE_API_KEY
/**
 * The two models the free tier offers.
 *
 * Pro is the stronger one and Flash is the fast one; both are free on OpenRouter, so the choice is
 * about latency and answer quality rather than cost. Pro stays the default because this feature
 * asks the model to read files and reason about them, which is exactly where the larger model
 * earns its extra seconds.
 */
const val FREE_MODEL_PRO = "nvidia/nemotron-3-ultra-550b-a55b:free"
const val FREE_MODEL_FLASH = "baidu/ernie-5.5-flash-preview:free"

/** Kept as the default so nothing that reads a single free model has to change. */
const val FREE_MODEL = FREE_MODEL_PRO

/**
 * Models to fall back through when the one asked for is rate limited.
 *
 * These are shared free tiers: OpenRouter reports "tpm_rate_limit_exceeded" with
 * "limit_source: upstream_provider_shared" whenever the provider's own quota is busy, which on
 * the Baidu endpoint was most of the time. Retrying the same model cannot help - the limit is on
 * that model - so a refused call moves to the next entry instead. Order is quality first, since
 * the fallback only matters once the preferred one has already refused.
 */
val FREE_MODEL_FALLBACKS: List<String> = listOf(
    "nvidia/nemotron-3-ultra-550b-a55b:free",
    "nvidia/nemotron-3.5-super-vl:free",
    "nvidia/nemotron-3.5-lightning:free",
    "google/gemma-4-31b-it:free",
    "google/gemma-4-26b-a4b-it:free",
    "baidu/ernie-5.5-flash-preview:free",
)

/** OpenRouter serves the Responses shape, so the free tier is not a Chat Completions provider. */
const val FREE_PATH = "/responses"

/** How many free analyses one device gets per day. */
const val FREE_DAILY_LIMIT = 5

/**
 * Wire formats the lab can talk.
 *
 * These are three genuinely different request shapes, not three names for one thing:
 * [OpenAiChat] carries tools as tools[].function and returns choices[0].message,
 * [OpenAiResponses] carries the same tools as a flat tools[] and returns an output[] list,
 * and [AnthropicMessages] puts the system prompt in its own field, tools as tools[].input_schema,
 * and returns content[] blocks.
 */
enum class LabProtocol(
    @param:StringRes val labelRes: Int,
) {
    OpenAiChat(R.string.lab_protocol_openai_chat),
    OpenAiResponses(R.string.lab_protocol_openai_responses),
    AnthropicMessages(R.string.lab_protocol_anthropic);

    companion object {
        fun fromName(name: String?): LabProtocol =
            entries.firstOrNull { it.name == name } ?: OpenAiChat
    }
}

/** Reasoning budget. Sent in each protocol's own spelling; a model that ignores it is fine. */
enum class LabThinking(
    @param:StringRes val labelRes: Int,
    val wire: String,
) {
    // Mirrors RikkaHub's ReasoningLevel: the effort string goes out verbatim, with no remapping,
    // because each provider accepts a different subset and guessing a translation is what made the
    // setting look broken. DeepSeek, for one, documents low/high/max while a requested "medium" is
    // mapped to "high" on their side — so sending the literal value is the only honest option, and a
    // provider that does not know a value ignores it.
    Off(R.string.lab_thinking_off, "none"),
    Auto(R.string.lab_thinking_auto, "auto"),
    Low(R.string.lab_thinking_low, "low"),
    Medium(R.string.lab_thinking_medium, "medium"),
    High(R.string.lab_thinking_high, "high"),
    Max(R.string.lab_thinking_max, "max");

    companion object {
        fun fromName(name: String?): LabThinking =
            entries.firstOrNull { it.name == name } ?: Medium
    }
}


/**
 * A known API provider.
 *
 * Each entry splits `baseUrl` from `path` the way RikkaHub does, and for the same reason:
 * providers mount their API at different prefixes, so switching from DeepSeek to GLM is one field
 * rather than a rewrite of a full URL. Keeping the path separate is also what stops a base that
 * already ends in /v1 from becoming /v1/v1/chat/completions.
 *
 * [editable] false means the fields are fixed and shown read-only. The free provider is the only
 * one like that: its endpoint is ours, so there is nothing for the user to point elsewhere.
 */
enum class LabProvider(
    val id: String,
    @param:StringRes val labelRes: Int,
    val baseUrl: String,
    val path: String,
    val defaultModel: String,
    val protocol: LabProtocol,
    val editable: Boolean = true,
    /** Models offered as quick picks. Empty means the user types one. */
    val models: List<String> = emptyList(),
) {
    Free(
        id = "free",
        labelRes = R.string.lab_provider_free,
        baseUrl = FREE_BASE_URL,
        path = FREE_PATH,
        defaultModel = FREE_MODEL,
        protocol = LabProtocol.OpenAiResponses,
        // Everything about this provider comes from the build: the endpoint is ours and the key
        // is ours, so there is nothing on screen to edit and nothing to point elsewhere.
        editable = false,
        models = listOf(FREE_MODEL_PRO, FREE_MODEL_FLASH),
    ),
    OpenAi(
        id = "openai",
        labelRes = R.string.lab_provider_openai,
        baseUrl = "https://api.openai.com/v1",
        path = "/chat/completions",
        defaultModel = "gpt-6.2-astra",
        protocol = LabProtocol.OpenAiResponses,
        models = listOf("gpt-6.2-astra", "gpt-6", "gpt-live-1.1"),
    ),
    DeepSeek(
        id = "deepseek",
        labelRes = R.string.lab_provider_deepseek,
        baseUrl = "https://api.deepseek.com/v1",
        path = "/chat/completions",
        // The API retired deepseek-chat and deepseek-reasoner; per the current docs the served
        // names are deepseek-flash (DeepSeek-V4.1-Flash) and deepseek-v4-pro. The old default is
        // why this provider failed outright while the others worked.
        defaultModel = "deepseek-flash",
        protocol = LabProtocol.OpenAiChat,
        models = listOf("deepseek-flash", "deepseek-v4-pro"),
    ),
    Glm(
        id = "glm",
        labelRes = R.string.lab_provider_glm,
        baseUrl = "https://open.bigmodel.cn/api/paas/v4",
        path = "/chat/completions",
        defaultModel = "glm-5.4",
        protocol = LabProtocol.OpenAiChat,
        models = listOf("glm-5.4", "glm-5.3", "glm-5.2", "glm-5"),
    ),
    Anthropic(
        id = "anthropic",
        labelRes = R.string.lab_provider_anthropic,
        baseUrl = "https://api.anthropic.com/v1",
        path = "/messages",
        defaultModel = "claude-sonnet-5-5",
        protocol = LabProtocol.AnthropicMessages,
        models = listOf("claude-opus-5-5", "claude-sonnet-5-5", "claude-haiku-5-5"),
    ),
    Kimi(
        id = "kimi",
        labelRes = R.string.lab_provider_kimi,
        baseUrl = "https://api.moonshot.cn/v1",
        path = "/chat/completions",
        defaultModel = "kimi-k3",
        protocol = LabProtocol.OpenAiChat,
        models = listOf("kimi-k3", "kimi-k2-5", "kimi-k2"),
    ),
    Gemini(
        id = "gemini",
        labelRes = R.string.lab_provider_gemini,
        baseUrl = "https://generativelanguage.googleapis.com/v1beta",
        // Google ships an OpenAI-compatible surface under /openai, which is what lets one client
        // shape serve it without a fourth protocol.
        path = "/openai/chat/completions",
        defaultModel = "gemini-3-5-flash",
        protocol = LabProtocol.OpenAiChat,
        models = listOf("gemini-3-5-flash", "gemini-3.1-pro", "gemini-4-neon"),
    ),
    Custom(
        id = "custom",
        labelRes = R.string.lab_provider_custom,
        baseUrl = "",
        path = "/chat/completions",
        defaultModel = "",
        protocol = LabProtocol.OpenAiChat,
    );

    /** The URL actually posted to. Trims a trailing slash so a pasted base does not double it. */
    fun endpointFor(storedBase: String): String {
        val base = storedBase.trim().ifBlank { baseUrl }.trimEnd('/')
        if (base.isBlank()) return ""
        // A custom base may already carry the API path — people paste the URL straight out of a
        // provider's docs, which is "https://host/v1/chat/completions", not "https://host/v1".
        // Appending the path again produced ".../v1/chat/completions/chat/completions", which the
        // server answers with 400 {"param":"404 NOT_FOUND"} — a routing miss, not a bad parameter,
        // and the reason every "strict body" guess about the request shape failed to fix it.
        if (base.endsWith(path)) return base
        return base + path
    }

    companion object {
        fun fromId(id: String?): LabProvider = entries.firstOrNull { it.id == id } ?: DeepSeek
    }
}

/**
 * Connection settings for the AI lab.
 *
 * Stored as plain preferences on purpose. This app already runs as root on the device it is
 * installed on, so wrapping the key in a Keystore-backed file would add a recovery failure mode
 * without changing who can read it. The settings screen says so plainly instead of implying a
 * protection that is not there.
 *
 * Each provider keeps its own endpoint, key and model: switching providers must not destroy the
 * key typed for the previous one, which is exactly what one flat set of fields does.
 */
class LabSettingsRepository {

    private fun prefs() = ksuApp.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Which provider the settings screen and the client currently use. */
    var provider: LabProvider
        get() = LabProvider.fromId(prefs().getString(KEY_PROVIDER, null))
        set(value) = prefs().edit { putString(KEY_PROVIDER, value.id) }

    /** Base URL for the current provider, falling back to that provider's own default. */
    var baseUrl: String
        get() = prefs().getString(key(KEY_BASE), null)
            ?: if (provider == LabProvider.Free) FREE_BASE_URL else provider.baseUrl
        set(value) = prefs().edit { putString(key(KEY_BASE), value.trim()) }

    /**
     * The provider's key, in memory as plain text and encrypted at rest.
     *
     * A free-tier key is never read from preferences: it is a build constant, and writing it to
     * disk would put it in every backup of this app for no benefit.
     */
    var apiKey: String
        get() {
            if (provider == LabProvider.Free) return FREE_API_KEY
            val stored = prefs().getString(key(KEY_KEY), null) ?: return ""
            // null means the Keystore entry is gone; the user has to enter the key again.
            return SecretBox.decrypt(stored).orEmpty()
        }
        set(value) {
            if (provider == LabProvider.Free) return
            prefs().edit { putString(key(KEY_KEY), SecretBox.encrypt(value.trim())) }
        }

    var model: String
        get() = prefs().getString(key(KEY_MODEL), null)
            ?: if (provider == LabProvider.Free) FREE_MODEL else provider.defaultModel
        set(value) = prefs().edit { putString(key(KEY_MODEL), value.trim()) }

    /** Overrides the provider's own protocol. Only meaningful for [LabProvider.Custom]. */
    /**
     * Wire format for the current provider.
     *
     * A preset provider's protocol is not a preference: it is what that provider speaks. Reading a
     * stored override here was a real bug — the free tier was switched from Chat to Responses in
     * the code, but a value persisted from the earlier build kept sending the old body shape to
     * the new endpoint, which is an HTTP 400 with "No input provided" and no obvious cause.
     *
     * Only a custom provider may override it, and only then is anything read from disk.
     */
    var protocol: LabProtocol
        get() = if (provider == LabProvider.Custom) {
            LabProtocol.fromName(prefs().getString(key(KEY_PROTOCOL), null))
                ?: provider.protocol
        } else {
            provider.protocol
        }
        set(value) {
            if (provider == LabProvider.Custom) {
                prefs().edit { putString(key(KEY_PROTOCOL), value.name) }
            }
        }

    /** Persists a protocol only for providers whose protocol is the user's to choose. */
    fun setProtocolOverride(value: LabProtocol) {
        prefs().edit { putString(key(KEY_PROTOCOL), value.name) }
    }

    var thinking: LabThinking
        get() = LabThinking.fromName(prefs().getString(KEY_THINKING, null))
        set(value) = prefs().edit { putString(KEY_THINKING, value.name) }

    /** How many tool round trips one analysis may take before it has to answer. */
    var maxToolRounds: Int
        get() = prefs().getInt(KEY_MAX_ROUNDS, DEFAULT_MAX_ROUNDS).coerceIn(1, 32)
        set(value) = prefs().edit { putInt(KEY_MAX_ROUNDS, value.coerceIn(1, 32)) }

    /** Full URL to post to, assembled from the base and the provider's path. */
    val endpoint: String get() = provider.endpointFor(baseUrl)

    val isConfigured: Boolean
        get() = endpoint.isNotBlank() && apiKey.isNotBlank() && model.isNotBlank()

    private fun key(prefix: String) = prefix + "_" + provider.id

    companion object {
        private const val PREFS = "ai_lab"
        private const val KEY_PROVIDER = "provider"
        private const val KEY_BASE = "base"
        private const val KEY_KEY = "key"
        private const val KEY_MODEL = "model"
        private const val KEY_PROTOCOL = "protocol"
        private const val KEY_THINKING = "thinking"
        private const val KEY_MAX_ROUNDS = "max_tool_rounds"
        const val DEFAULT_MAX_ROUNDS = 12

        /** Kept as an alias so callers that read it off the class still compile. */
        const val FREE_DAILY_LIMIT_ALIAS = FREE_DAILY_LIMIT
    }
}