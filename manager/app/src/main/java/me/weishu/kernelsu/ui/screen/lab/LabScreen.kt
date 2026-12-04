package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import me.weishu.kernelsu.data.lab.LabConsent
import me.weishu.kernelsu.data.lab.LabFeatures
import me.weishu.kernelsu.ui.LocalUiMode
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route

/**
 * The lab home: one row per registered feature.
 *
 * It holds no analysis state of its own. Each feature runs on its own page ([LabConflictScreen]),
 * which is what lets a running analysis survive leaving and coming back, and what keeps this page
 * a list rather than a stack of timers and streams.
 */
@Composable
fun LabScreen() {
    val navigator = LocalNavigator.current
    // Shown once, before anything else on this page can be used. Dismissing it leaves the page
    // visible but the analysis button stays blocked, because `accepted` is re-read on every run.
    var showConsent by remember { mutableStateOf(!LabConsent.accepted) }
    val state = LabUiState(features = LabFeatures.all)
    val actions = LabActions(
        onBack = { navigator.pop() },
        onOpenSettings = { navigator.push(Route.LabSettings) },
        onOpenFeature = { feature ->
            when (feature.id) {
                "module_conflict" -> navigator.push(Route.LabConflict)
                "module_explain" -> navigator.push(Route.LabExplain)
                "zip_audit" -> navigator.push(Route.LabZipAudit)
                // A new feature adds its own branch and its own route.
            }
        },
    )

    when (LocalUiMode.current) {
        UiMode.Coui -> LabScreenCoui(state, actions)
        UiMode.Material -> LabScreenMaterial(state, actions)
    }

    LabConsentDialog(
        show = showConsent,
        onAgree = {
            LabConsent.accept()
            showConsent = false
        },
        onDismissRequest = { showConsent = false },
    )
}
