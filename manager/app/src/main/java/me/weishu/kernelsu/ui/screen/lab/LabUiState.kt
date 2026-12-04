package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.runtime.Immutable
import me.weishu.kernelsu.data.lab.ConflictReport
import me.weishu.kernelsu.data.lab.LabFeature
import me.weishu.kernelsu.data.lab.LabProtocol
import me.weishu.kernelsu.data.lab.LabProvider
import me.weishu.kernelsu.data.lab.LabThinking
import me.weishu.kernelsu.data.lab.ZipAuditReport
import me.weishu.kernelsu.data.lab.ZipInspectionResult

/** The lab home: just the registered features. */
@Immutable
data class LabUiState(
    val features: List<LabFeature> = emptyList(),
)

/** State of the analysis page: idle, streaming, or holding a result. */
@Immutable
data class LabConflictUiState(
    val running: Boolean = false,
    /** Tool activity while running, shown as a subtitle. */
    val step: String = "",
    val toolCalls: Int = 0,
    /** Visible answer so far, Markdown, streamed token by token. */
    val answer: String = "",
    /** Reasoning summary streamed so far. Folded behind ThinkingDisclosure. */
    val thinking: String = "",
    val report: ConflictReport? = null,
    val error: String? = null,
    val configured: Boolean = false,
    /** True while the built-in free tier is the selected provider. */
    val usingFree: Boolean = false,
    val freeRemaining: Int = 0,
    val freeLimit: Int = 0,
    /**
     * True until the stored report has been read back on a revisit.
     *
     * Without it the page's first frame has no report, shows the run button, and then hides it a
     * moment later when the restore arrives — a visible flash on every entry after the first.
     */
    val restoring: Boolean = false,
)

/** The settings page: one provider at a time, with its own key, endpoint and model. */
@Immutable
data class LabSettingsUiState(
    val provider: LabProvider = LabProvider.DeepSeek,
    val baseUrl: String = "",
    val apiKey: String = "",
    val model: String = "",
    val protocol: LabProtocol = LabProtocol.OpenAiChat,
    val thinking: LabThinking = LabThinking.High,
    val testing: Boolean = false,
    val testOk: Boolean? = null,
    val testMessage: String = "",
    val configured: Boolean = false,
)

@Immutable
data class LabActions(
    val onBack: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onOpenFeature: (LabFeature) -> Unit,
)

@Immutable
data class LabConflictActions(
    val onBack: () -> Unit,
    val onRun: () -> Unit,
    val onCancel: () -> Unit,
    val onExport: (String) -> Unit,
    val onScore: () -> Unit,
    /** Discards the current report and its stored copy, returning the page to its empty state. */
    val onDelete: () -> Unit,
)

@Immutable
data class LabSettingsActions(
    val onBack: () -> Unit,
    val onProviderChange: (LabProvider) -> Unit,
    val onBaseUrlChange: (String) -> Unit,
    val onApiKeyChange: (String) -> Unit,
    val onModelChange: (String) -> Unit,
    val onProtocolChange: (LabProtocol) -> Unit,
    val onThinkingChange: (LabThinking) -> Unit,
    val onTest: () -> Unit,
)

/** The module explanation page: a picker, then a streaming answer. */
@Immutable
data class LabExplainUiState(
    /** Module ids, as listed by the root tool. The picker shows these verbatim. */
    val modules: List<String> = emptyList(),
    val loadingModules: Boolean = true,
    val selected: String? = null,
    val running: Boolean = false,
    val step: String = "",
    val toolCalls: Int = 0,
    /** Explanation so far, Markdown, streamed. */
    val answer: String = "",
    val thinking: String = "",
    val error: String? = null,
    val configured: Boolean = false,
) {
    /** True once there is something to read, which is what swaps the picker for the answer. */
    val hasAnswer: Boolean get() = answer.isNotBlank()
}

@Immutable
data class LabExplainActions(
    val onBack: () -> Unit,
    val onSelect: (String) -> Unit,
    val onRun: () -> Unit,
    val onCancel: () -> Unit,
    val onExport: () -> Unit,
    val onClear: () -> Unit,
)

/** State of the pre-flash ZIP security audit page. */
@Immutable
data class LabZipAuditUiState(
    /** True while reading the chosen ZIP in memory. */
    val inspecting: Boolean = false,
    /** Read-only local snapshot of the selected ZIP; null until a ZIP is picked. */
    val inspection: ZipInspectionResult? = null,
    val running: Boolean = false,
    val answer: String = "",
    val thinking: String = "",
    val report: ZipAuditReport? = null,
    val error: String? = null,
    val configured: Boolean = false,
    val usingFree: Boolean = false,
    val freeRemaining: Int = 0,
    val freeLimit: Int = 0,
) {
    val hasResult: Boolean get() = report != null || answer.isNotBlank()
}

@Immutable
data class LabZipAuditActions(
    val onBack: () -> Unit,
    val onPickZip: () -> Unit,
    val onRun: () -> Unit,
    val onCancel: () -> Unit,
    val onExport: (String) -> Unit,
    val onDelete: () -> Unit,
)
