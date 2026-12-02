package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.lab.LabProtocol
import me.weishu.kernelsu.data.lab.LabProvider
import me.weishu.kernelsu.data.lab.LabThinking
import me.weishu.kernelsu.ui.component.material.ExpressiveScaffold
import me.weishu.kernelsu.ui.component.material.SegmentedColumn
import me.weishu.kernelsu.ui.component.material.SegmentedDropdownItem
import me.weishu.kernelsu.ui.component.material.SegmentedListItem
import me.weishu.kernelsu.ui.component.material.TopBarBackButton
import me.weishu.kernelsu.ui.component.material.expressiveTopAppBarColors

@Composable
fun LabSettingsScreenMaterial(state: LabSettingsUiState, actions: LabSettingsActions) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.lab_settings_title)) },
                navigationIcon = { TopBarBackButton(onClick = actions.onBack) },
                scrollBehavior = scrollBehavior,
                colors = expressiveTopAppBarColors(),
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState()),
        ) {
            SegmentedColumn(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 13.dp),
                content = pickableProviders.map { provider ->
                    {
                        SegmentedListItem(
                            onClick = { actions.onProviderChange(provider) },
                            selected = provider == state.provider,
                            headlineContent = { Text(stringResource(provider.labelRes)) },
                            supportingContent = {
                                Text(
                                    if (provider.editable) {
                                        provider.baseUrl.ifBlank {
                                            stringResource(R.string.lab_endpoint_hint)
                                        }
                                    } else {
                                        stringResource(R.string.lab_provider_fixed)
                                    }
                                )
                            },
                        )
                    }
                },
            )

            SegmentedColumn(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 13.dp),
                content = buildList {
                    add {
                        SegmentedDropdownItem(
                            title = stringResource(R.string.lab_thinking),
                            summary = stringResource(state.thinking.labelRes),
                            items = LabThinking.entries.map { stringResource(it.labelRes) },
                            selectedIndex = LabThinking.entries.indexOf(state.thinking),
                            onItemSelected = { actions.onThinkingChange(LabThinking.entries[it]) },
                        )
                    }
                    if (state.provider == LabProvider.Custom) {
                        add {
                            SegmentedDropdownItem(
                                title = stringResource(R.string.lab_protocol),
                                summary = stringResource(state.protocol.labelRes),
                                items = LabProtocol.entries.map { stringResource(it.labelRes) },
                                selectedIndex = LabProtocol.entries.indexOf(state.protocol),
                                onItemSelected = { actions.onProtocolChange(LabProtocol.entries[it]) },
                            )
                        }
                    }
                    add {
                        SegmentedListItem(
                            onClick = actions.onTest,
                            enabled = !state.testing && state.configured,
                            headlineContent = { Text(stringResource(R.string.lab_test)) },
                            supportingContent = {
                                Text(
                                    when (state.testOk) {
                                        true -> stringResource(R.string.lab_test_ok, state.testMessage)
                                        false -> stringResource(R.string.lab_test_failed, state.testMessage)
                                        null -> stringResource(R.string.lab_key_storage_note)
                                    }
                                )
                            },
                        )
                    }
                },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
