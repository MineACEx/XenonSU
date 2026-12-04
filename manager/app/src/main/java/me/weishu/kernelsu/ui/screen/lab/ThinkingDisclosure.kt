package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ExpandMore
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import me.weishu.kernelsu.ui.util.Motion

private val BRAILLE_SPINNER_FRAMES = listOf("⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏")

/**
 * Braille dot-matrix thinking animation (`⠋ ⠙ ⠹ ⠸ ⠼ ⠴ ⠦ ⠧ ⠇ ⠏`).
 */
@Composable
fun BrailleThinkingSpinner(
    modifier: Modifier = Modifier,
    color: Color = colorScheme.primary,
    fontSize: TextUnit = 14.sp,
) {
    var frameIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(80L)
            frameIndex = (frameIndex + 1) % BRAILLE_SPINNER_FRAMES.size
        }
    }
    Text(
        text = BRAILLE_SPINNER_FRAMES[frameIndex],
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace,
        color = color,
        modifier = modifier,
    )
}

/**
 * The model's reasoning, folded away.
 *
 * Thinking arrives token by token and is usually several times longer than the answer, so it is
 * collapsed by default and stays collapsed while it streams: a panel that grows under a running
 * analysis pushes the answer off screen exactly when the user wants to read it.
 *
 * The whole header is the toggle, and there is no "expand"/"collapse" label: the chevron already
 * says which way it will turn, and the word only repeated it while taking a third of the row.
 */
@Composable
fun ThinkingDisclosure(
    thinking: String,
    streaming: Boolean,
    modifier: Modifier = Modifier,
) {
    if (thinking.isBlank()) return
    var expanded by remember { mutableStateOf(false) }
    // ExpandMore points down at rest, so a closed panel shows it turned a quarter turn to the
    // right and an open one shows it pointing down. This was 180f while open, which left the arrow
    // pointing up over a panel that had just opened downwards.
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        label = "thinkingArrow",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = COUIIcons.ExpandMore,
                contentDescription = null,
                // labelPrimary, not labelTertiary: with the text label gone this chevron is the
                // only affordance on the row, so it has to be readable at a glance.
                tint = colorScheme.labelPrimary,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(arrowRotation),
            )
            Spacer(Modifier.width(8.dp))
            if (streaming) {
                BrailleThinkingSpinner(
                    color = colorScheme.primary,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = stringResource(
                    if (streaming) R.string.lab_thinking_running else R.string.lab_thinking_done
                ),
                fontSize = 12.sp,
                color = colorScheme.labelSecondary,
                modifier = Modifier.weight(1f),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = Motion.verticalEnter(),
            exit = Motion.verticalExit(),
        ) {
            Text(
                text = thinking,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = colorScheme.labelTertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .padding(bottom = 8.dp),
            )
        }
    }
}