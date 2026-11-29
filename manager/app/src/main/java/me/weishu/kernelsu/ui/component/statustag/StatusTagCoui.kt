package me.weishu.kernelsu.ui.component.statustag

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.TagViewDefaults
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner

/**
 * Status tag built from the same COUI primitives as the module "META" tag (ModuleCoui):
 * [TagView] with an [SquircleShape] gives the G2 corner and the same typography, so every tag in
 * the app is one visual family instead of the hand-drawn Box this used to be.
 */
@Composable
fun StatusTagCoui(
    label: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    contentColor: Color
) {
    TagView(
        text = label,
        modifier = modifier,
        shape = SquircleShape(6.dp, COUIRoundCorner.UnspecifiedWeight),
        colors = TagViewDefaults.tagViewColors(
            containerColor = backgroundColor,
            contentColor = contentColor,
        ),
        textSize = 11.dp,
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
    )
}
