package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import me.weishu.kernelsu.data.lab.LabClient
import me.weishu.kernelsu.data.lab.LabProvider
import me.weishu.kernelsu.data.lab.LabSettingsRepository
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator

/**
 * Connection settings, one provider at a time.
 *
 * Each provider stores its own endpoint, key and model, so picking OpenAI after typing a DeepSeek
 * key does not erase it. The free provider is read-only: its endpoint is what the build ships, so
 * there is nothing to point elsewhere.
 */
@Composable
fun LabSettingsScreen() {
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val settings = remember { LabSettingsRepository() }
    val client = remember { LabClient(settings) }

    var provider by remember { mutableStateOf(settings.provider) }
    var baseUrl by remember { mutableStateOf(settings.baseUrl) }
    var apiKey by remember { mutableStateOf(settings.apiKey) }
    var model by remember { mutableStateOf(settings.model) }
    var protocol by remember { mutableStateOf(settings.protocol) }
    var thinking by remember { mutableStateOf(settings.thinking) }
    var testing by remember { mutableStateOf(false) }
    var testOk by remember { mutableStateOf<Boolean?>(null) }
    var testMessage by remember { mutableStateOf("") }

    val actions = LabSettingsActions(
        onBack = { navigator.pop() },
        onProviderChange = { picked ->
            provider = picked
            settings.provider = picked
            // Re-read every field: they are per provider, and leaving the previous provider's
            // key on screen would post it to the new endpoint.
            baseUrl = settings.baseUrl
            apiKey = settings.apiKey
            model = settings.model
            protocol = settings.protocol
            testOk = null
            testMessage = ""
        },
        onBaseUrlChange = {
            baseUrl = it
            settings.baseUrl = it
        },
        onApiKeyChange = {
            apiKey = it
            settings.apiKey = it
        },
        onModelChange = {
            model = it
            settings.model = it
        },
        onProtocolChange = {
            protocol = it
            settings.setProtocolOverride(it)
        },
        onThinkingChange = {
            thinking = it
            settings.thinking = it
        },
        onTest = {
            scope.launch {
                testing = true
                testOk = null
                testMessage = ""
                client.ping().fold(
                    onSuccess = {
                        testOk = true
                        testMessage = it
                    },
                    onFailure = {
                        testOk = false
                        testMessage = it.message ?: it.javaClass.simpleName
                    },
                )
                testing = false
            }
        },
    )

    val state = LabSettingsUiState(
        provider = provider,
        baseUrl = baseUrl,
        apiKey = apiKey,
        model = model,
        protocol = protocol,
        thinking = thinking,
        testing = testing,
        testOk = testOk,
        testMessage = testMessage,
        configured = settings.isConfigured,
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> LabSettingsScreenCoui(state, actions)
        UiMode.Material -> LabSettingsScreenMaterial(state, actions)
    }
}

/** Providers offered in the picker, free tier first. */
internal val pickableProviders: List<LabProvider> = LabProvider.entries
