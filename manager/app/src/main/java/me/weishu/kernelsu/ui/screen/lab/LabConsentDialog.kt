package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme

/**
 * The terms shown once, before the lab is used for the first time.
 *
 * The agree button is dead for five seconds and says so while counting down. That is not a
 * formality: the text says module contents leave the device, and a button that can be hit before
 * the paragraph is even on screen defeats the point of showing it.
 *
 * The button is red because agreeing here authorises an upload, not a preference change.
 */
@Composable
fun LabConsentDialog(
    show: Boolean,
    onAgree: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    if (!show) return
    var remaining by remember { mutableIntStateOf(SECONDS) }

    LaunchedEffect(show) {
        remaining = SECONDS
        while (remaining > 0) {
            delay(1000)
            remaining -= 1
        }
    }

    OverlayDialog(
        show = show,
        title = stringResource(R.string.lab_consent_title),
        onDismissRequest = onDismissRequest,
        insideMargin = DpSize(24.dp, 24.dp),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = stringResource(R.string.lab_consent_body),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = colorScheme.labelSecondary,
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                TextButton(
                    text = if (remaining > 0) {
                        stringResource(R.string.lab_consent_wait, remaining)
                    } else {
                        stringResource(R.string.lab_consent_agree)
                    },
                    onClick = onAgree,
                    modifier = Modifier.weight(1f),
                    enabled = remaining == 0,
                    // While counting down the button looks exactly like the Cancel beside it, so
                    // nothing suggests it is pressable. Once the countdown ends it flips to the
                    // accent — the change itself is the cue that the wait is over, which a greyed
                    // label never managed to communicate.
                    colors = if (remaining > 0) {
                        ButtonDefaults.textButtonColors()
                    } else {
                        ButtonDefaults.textButtonColorsPrimary()
                    },
                )
            }
        },
    )
}

private const val SECONDS = 5
