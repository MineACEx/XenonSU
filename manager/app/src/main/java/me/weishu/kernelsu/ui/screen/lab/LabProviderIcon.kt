package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.data.lab.LabProvider
import io.github.suqi8.coui.kmp.basic.Text

/**
 * A provider's mark.
 *
 * Drawn rather than shipped as an image: each brand would need its own drawable in four density
 * buckets, and the marks are a circle with a glyph in it. Nothing here reproduces a logo — these
 * are initial-and-colour stand-ins that stay legible at 28.dp and add no binary to the APK.
 */
@Composable
fun ProviderIcon(provider: LabProvider, modifier: Modifier = Modifier) {
    val (label, color, shape) = when (provider) {
        LabProvider.Free -> Triple("FREE", Color(0xFF34C759), CircleShape)
        LabProvider.OpenAi -> Triple("AI", Color(0xFF10A37F), CircleShape)
        LabProvider.DeepSeek -> Triple("DS", Color(0xFF4D6BFE), RoundedCornerShape(8.dp))
        LabProvider.Glm -> Triple("GLM", Color(0xFF2563EB), RoundedCornerShape(8.dp))
        LabProvider.Anthropic -> Triple("A", Color(0xFFD97757), RoundedCornerShape(8.dp))
        LabProvider.Kimi -> Triple("K", Color(0xFF1A1A1A), RoundedCornerShape(8.dp))
        LabProvider.Gemini -> Triple("G", Color(0xFF4285F4), CircleShape)
        LabProvider.Custom -> Triple("…", Color(0xFF8E8E93), CircleShape)
    }
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(shape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = if (label.length > 2) 8.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
