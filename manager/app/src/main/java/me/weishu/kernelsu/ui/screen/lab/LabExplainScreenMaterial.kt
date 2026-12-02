package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent

/**
 * The module explanation page, Material build.
 *
 * Same states as the COUI build and the same markdown renderer, laid out with Material
 * components. Kept deliberately plain: this build exists for users who turned the COUI skin off,
 * and the page's job is the text, not the chrome.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabExplainScreenMaterial(state: LabExplainUiState, actions: LabExplainActions) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(me.weishu.kernelsu.R.string.lab_explain_title)) },
                navigationIcon = {
                    TextButton(onClick = actions.onBack) { Text("<") }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(innerPadding).padding(horizontal = 12.dp),
        ) {
            when {
                state.loadingModules -> item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator() }
                }

                state.selected == null -> items(state.modules) { moduleId ->
                    ListItem(
                        headlineContent = { Text(moduleId) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Box(Modifier.fillMaxWidth()) {
                        TextButton(onClick = { actions.onSelect(moduleId) }) { Text("explain") }
                    }
                }

                else -> {
                    item {
                        Column(modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(state.selected, style = MaterialTheme.typography.titleMedium)
                            if (state.running) {
                                Text(state.step, style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = actions.onCancel) { Text("cancel") }
                            } else {
                                TextButton(onClick = actions.onRun) { Text("explain") }
                            }
                        }
                    }
                    if (state.thinking.isNotBlank()) {
                        item {
                            ThinkingDisclosure(
                                thinking = state.thinking,
                                streaming = state.running,
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                            )
                        }
                    }
                    state.error?.let { err ->
                        item {
                            Text(
                                text = err,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    if (state.answer.isNotBlank()) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                                // MarkdownContent for the same reason as the COUI build: it owns a
                                // verticalScroll, so a capped card scrolls its long answer instead of
                                // growing the WebView past the list's unbounded item height.
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 120.dp, max = 420.dp)
                                        .padding(12.dp),
                                ) {
                                    MarkdownContent(
                                        content = state.answer,
                                        isMarkdown = true,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (state.hasAnswer && !state.running) {
                item {
                    Text(
                        text = stringResource(me.weishu.kernelsu.R.string.lab_ai_disclaimer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 24.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            } else {
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
