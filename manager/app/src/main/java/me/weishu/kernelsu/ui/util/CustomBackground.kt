package me.weishu.kernelsu.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.CardColors
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.ViewBlurStyle
import io.github.suqi8.coui.kmp.blur.couiViewBlur
import io.github.suqi8.coui.kmp.blur.isRuntimeShaderSupported
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.squircle.LocalSquircleEnabled
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

/**
 * Lightweight in-memory live preview overrides used while dragging Theme Settings sliders.
 * Updating these mutates only Draw/Card alpha without writing SharedPreferences or recomposing
 * MainActivity / NavDisplay, keeping sliders silky-smooth at 120fps.
 */
@Stable
class CustomBgLivePreview {
    var dimOverride by mutableStateOf<Float?>(null)
    var cardOpacityOverride by mutableStateOf<Float?>(null)
    var cardBlurRadiusOverride by mutableStateOf<Float?>(null)
    var tabBarOpacityOverride by mutableStateOf<Float?>(null)
    var tabBarBlurRadiusOverride by mutableStateOf<Float?>(null)
    var heroBgDimOverride by mutableStateOf<Float?>(null)
}

val LocalCustomBgLivePreview = staticCompositionLocalOf<CustomBgLivePreview?> { null }

/** Snapshot of the currently loaded custom wallpaper and scrim settings. */
@Immutable
data class CustomBackgroundState(
    val active: Boolean = false,
    val bitmap: ImageBitmap? = null,
    val dimAlpha: Float = 0.25f,
    val cardOpacity: Float = 0.62f,
    val cardBlurRadius: Float = 44f,
    val cardBorderEnabled: Boolean = true,
    val tabBarOpacity: Float = 0.72f,
    val tabBarBlurRadius: Float = 36f,
    val isDark: Boolean = false,
    val cardBlurEnabled: Boolean = false,
)

/** Shared wallpaper snapshot so every opaque route & backdrop draws pixel-aligned wallpaper. */
val LocalCustomBgState = staticCompositionLocalOf { CustomBackgroundState() }

/** Snapshot of the optional custom background image for the Home Hero (Working) card. */
@Immutable
data class HeroBackgroundState(
    val active: Boolean = false,
    val bitmap: ImageBitmap? = null,
    val dimAlpha: Float = 0.32f,
)

val LocalHeroBgState = staticCompositionLocalOf { HeroBackgroundState() }

/** True when the user enabled custom background AND a valid image is loaded. */
val LocalCustomBgActive = staticCompositionLocalOf { false }

/** True only when [LocalCustomBgActive] is true AND card Gaussian blur is enabled. */
val LocalCustomBgCardBlur = staticCompositionLocalOf { false }

/**
 * Disjoint [LayerBackdrop] recording ONLY the root custom wallpaper layer behind the UI tree.
 *
 * Because no UI card is ever inside this backdrop, cards can sample it via [couiViewBlur]
 * with zero risk of RenderNode recursion (SIGSEGV) and zero per-scroll re-recording cost.
 */
val LocalCustomBgBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/** Gentle luminance attenuation matrix applied to wallpapers in dark mode so bright photos stay comfortable. */
private val DarkModeWallpaperColorFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.78f, 0f, 0f, 0f, 0f,
            0f, 0.78f, 0f, 0f, 0f,
            0f, 0f, 0.78f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        )
    )
)

/**
 * Draws the custom wallpaper with exact center-crop math + dark-mode luminance adaptation + scrim.
 * Used consistently across the root blur backdrop, opaque route backgrounds, and top/bottom bar
 * `rememberLayerBackdrop` recordings so every layer stays pixel-aligned and 100% opaque.
 */
fun DrawScope.drawCustomBackground(
    state: CustomBackgroundState,
    dimOverride: Float? = null,
) {
    val bmp = state.bitmap ?: return
    val bw = bmp.width.toFloat()
    val bh = bmp.height.toFloat()
    if (bw <= 0f || bh <= 0f || size.width <= 0f || size.height <= 0f) return
    val scale = maxOf(size.width / bw, size.height / bh)
    val dstW = (bw * scale).roundToInt().coerceAtLeast(1)
    val dstH = (bh * scale).roundToInt().coerceAtLeast(1)
    val offX = ((size.width - dstW) / 2f).roundToInt()
    val offY = ((size.height - dstH) / 2f).roundToInt()

    val rawDim = (dimOverride ?: state.dimAlpha).coerceIn(0f, 0.75f)
    val scrimColor = if (state.isDark) {
        // Dark mode: raise minimum black veil floor so bright wallpapers stay legible and calm.
        val adaptedAlpha = (0.26f + rawDim * 0.72f).coerceIn(0.26f, 0.85f)
        Color.Black.copy(alpha = adaptedAlpha)
    } else {
        Color.White.copy(alpha = rawDim)
    }

    clipRect {
        drawImage(
            image = bmp,
            dstOffset = IntOffset(offX, offY),
            dstSize = IntSize(dstW, dstH),
            colorFilter = if (state.isDark) DarkModeWallpaperColorFilter else null,
        )
        if (scrimColor.alpha > 0.001f) {
            drawRect(scrimColor)
        }
    }
}

/**
 * Opaque full-size wallpaper surface placed inside each independent route (MainScreen and every
 * pushed PopupBlurEntry). Guarantees:
 * - Pushed sub-pages never let MainScreen bleed through behind them.
 * - MainScreen's COUI-Kit floating bottom bar backdrop captures opaque wallpaper + content (never black).
 */
@Composable
fun CustomBackgroundLayer(
    modifier: Modifier = Modifier,
    fallbackColor: Color = Color.Unspecified,
) {
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    if (bgState.active && bgState.bitmap != null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .drawBehind {
                    drawCustomBackground(bgState, dimOverride = livePreview?.dimOverride)
                },
        )
    } else if (fallbackColor != Color.Unspecified) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(fallbackColor),
        )
    }
}

/** Persistence helper for the user's custom wallpaper image in app-private storage. */
object CustomBackgroundStore {
    private const val FILE_NAME = "custom_background.jpg"
    private const val HERO_FILE_NAME = "hero_card_background.jpg"
    private const val MAX_EDGE_PX = 1600
    private const val HERO_MAX_EDGE_PX = 1200

    fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    fun heroFile(context: Context): File = File(context.filesDir, HERO_FILE_NAME)

    fun exists(context: Context): Boolean {
        val f = file(context)
        return f.isFile && f.length() > 0L
    }

    fun heroExists(context: Context): Boolean {
        val f = heroFile(context)
        return f.isFile && f.length() > 0L
    }

    suspend fun saveFromUri(context: Context, uri: Uri): Result<Long> =
        saveFileFromUri(context, uri, FILE_NAME, MAX_EDGE_PX)

    suspend fun saveHeroFromUri(context: Context, uri: Uri): Result<Long> =
        saveFileFromUri(context, uri, HERO_FILE_NAME, HERO_MAX_EDGE_PX)

    fun deleteHero(context: Context) {
        val f = heroFile(context)
        if (f.exists()) f.delete()
    }

    suspend fun loadHeroBitmap(context: Context): ImageBitmap? = withContext(Dispatchers.IO) {
        val f = heroFile(context)
        if (!f.isFile || f.length() == 0L) return@withContext null
        runCatching {
            BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    private suspend fun saveFileFromUri(
        context: Context,
        uri: Uri,
        fileName: String,
        maxEdgePx: Int,
    ): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val rawTmp = File(context.filesDir, "$fileName.raw")
            val outTmp = File(context.filesDir, "$fileName.tmp")
            val dest = File(context.filesDir, fileName)
            try {
                val inputStream = runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
                    ?: runCatching {
                        context.contentResolver.openAssetFileDescriptor(uri, "r")?.createInputStream()
                    }.getOrNull()
                    ?: runCatching {
                        context.contentResolver.openFileDescriptor(uri, "r")?.let { pfd ->
                            android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd)
                        }
                    }.getOrNull()
                    ?: error("cannot open selected image")

                inputStream.use { input ->
                    FileOutputStream(rawTmp).use { output ->
                        val buf = ByteArray(32 * 1024)
                        var copied = 0L
                        val maxRawBytes = 40L * 1024L * 1024L
                        while (true) {
                            val n = input.read(buf)
                            if (n == -1) break
                            copied += n
                            if (copied > maxRawBytes) error("image file is too large")
                            output.write(buf, 0, n)
                        }
                    }
                }

                if (!rawTmp.isFile || rawTmp.length() == 0L) {
                    error("selected image is empty")
                }

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(rawTmp.absolutePath, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    error("unsupported or corrupt image")
                }

                var sample = 1
                while (bounds.outWidth / sample > maxEdgePx * 2 || bounds.outHeight / sample > maxEdgePx * 2) {
                    sample *= 2
                }

                val decoded = BitmapFactory.decodeFile(
                    rawTmp.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample },
                ) ?: error("failed to decode image")

                val oriented = applyExifOrientation(decoded, rawTmp.absolutePath)
                val scaled = scaleDownIfNeeded(oriented, maxEdgePx)
                try {
                    FileOutputStream(outTmp).use { out ->
                        if (!scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)) {
                            error("failed to encode background image")
                        }
                    }
                    if (dest.exists()) dest.delete()
                    if (!outTmp.renameTo(dest)) {
                        outTmp.copyTo(dest, overwrite = true)
                        outTmp.delete()
                    }
                } finally {
                    if (scaled !== oriented) scaled.recycle()
                    if (oriented !== decoded) oriented.recycle()
                    decoded.recycle()
                }
            } finally {
                if (rawTmp.exists()) rawTmp.delete()
                if (outTmp.exists()) outTmp.delete()
            }
            System.currentTimeMillis()
        }
    }

    private fun applyExifOrientation(bitmap: Bitmap, path: String): Bitmap {
        val orientation = runCatching {
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return runCatching {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }.getOrDefault(bitmap)
    }

    suspend fun loadBitmap(context: Context): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val f = file(context)
            if (!f.isFile || f.length() == 0L) return@runCatching null
            BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxEdge: Int): Bitmap {
        val longest = maxOf(src.width, src.height)
        if (longest <= maxEdge) return src
        val ratio = maxEdge.toFloat() / longest.toFloat()
        val w = (src.width * ratio).toInt().coerceAtLeast(1)
        val h = (src.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, w, h, true)
    }
}

/**
 * Root host that loads and caches the custom wallpaper bitmap, provides [LocalCustomBgState],
 * and records a disjoint [LocalCustomBgBackdrop] so cards on any page can apply GPU Gaussian blur
 * with zero RenderNode recursion.
 */
@Composable
fun CustomBackgroundHost(
    enabled: Boolean,
    bitmapVersion: Long,
    dimAlpha: Float,
    cardOpacity: Float,
    cardBlurRadius: Float = 44f,
    cardBorderEnabled: Boolean = true,
    tabBarOpacity: Float = 0.72f,
    tabBarBlurRadius: Float = 36f,
    cardBlurEnabled: Boolean,
    heroBgEnabled: Boolean = false,
    heroBgDim: Float = 0.32f,
    heroBgVersion: Long = 0L,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val dark = isInDarkTheme()
    val livePreview = remember { CustomBgLivePreview() }
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var heroBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(enabled, bitmapVersion) {
        bitmap = if (enabled) CustomBackgroundStore.loadBitmap(context) else null
    }
    LaunchedEffect(heroBgEnabled, heroBgVersion) {
        heroBitmap = if (heroBgEnabled) CustomBackgroundStore.loadHeroBitmap(context) else null
    }

    val active = enabled && bitmap != null
    val effectiveCardBlur = active && cardBlurEnabled
    val heroState = remember(heroBgEnabled, heroBitmap, heroBgDim) {
        HeroBackgroundState(
            active = heroBgEnabled && heroBitmap != null,
            bitmap = heroBitmap,
            dimAlpha = heroBgDim.coerceIn(0f, 0.75f),
        )
    }

    val bgState = remember(
        active,
        bitmap,
        dimAlpha,
        cardOpacity,
        cardBlurRadius,
        cardBorderEnabled,
        tabBarOpacity,
        tabBarBlurRadius,
        dark,
        effectiveCardBlur,
    ) {
        CustomBackgroundState(
            active = active,
            bitmap = bitmap,
            dimAlpha = dimAlpha.coerceIn(0f, 0.75f),
            cardOpacity = cardOpacity.coerceIn(0.10f, 0.95f),
            cardBlurRadius = cardBlurRadius.coerceIn(10f, 90f),
            cardBorderEnabled = cardBorderEnabled,
            tabBarOpacity = tabBarOpacity.coerceIn(0.10f, 1.0f),
            tabBarBlurRadius = tabBarBlurRadius.coerceIn(0f, 80f),
            isDark = dark,
            cardBlurEnabled = effectiveCardBlur,
        )
    }

    val bgBackdrop = if (effectiveCardBlur && isRuntimeShaderSupported()) {
        rememberLayerBackdrop { drawContent() }
    } else {
        null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (active && bitmap != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(if (bgBackdrop != null) Modifier.layerBackdrop(bgBackdrop) else Modifier)
                    .drawBehind {
                        drawCustomBackground(bgState, dimOverride = livePreview.dimOverride)
                    },
            )
        }

        CompositionLocalProvider(
            LocalCustomBgLivePreview provides livePreview,
            LocalCustomBgState provides bgState,
            LocalHeroBgState provides heroState,
            LocalCustomBgActive provides active,
            LocalCustomBgCardBlur provides effectiveCardBlur,
            LocalCustomBgBackdrop provides bgBackdrop,
        ) {
            content()
        }
    }
}

/** Transparent Scaffold background whenever a custom wallpaper is active. */
@Composable
fun pageContainerColor(
    defaultColor: Color = COUITheme.colorScheme.backgroundWithCard,
): Color = if (LocalCustomBgActive.current) Color.Transparent else defaultColor

/**
 * Resolves COUI's card surface to an opaque RGB color before applying custom transparency.
 *
 * CRITICAL: In COUI dark mode, `cardBackground` is a translucent white (`0x1FFFFFFF`) intended to
 * sit over `#000000`. Calling `.copy(alpha = 0.65f)` directly on it turns dark cards bright white!
 * Compositing over `backgroundWithCard` first produces true dark charcoal (`#1F1F1F`) in dark mode
 * and crisp white (`#FFFFFF`) in light mode.
 */
@Composable
private fun resolvedOpaqueCardSurface(base: Color): Color =
    base.compositeOver(COUITheme.colorScheme.backgroundWithCard)

/**
 * Applies hardware Gaussian blur over the disjoint custom wallpaper backdrop using COUI's native
 * G2 continuous-curvature [SquircleShape] (matching COUI Card corners pixel-for-pixel).
 */
@Composable
fun Modifier.glassCardModifier(
    cornerRadius: Dp = CardDefaults.CornerRadius,
    tintOverride: Color? = null,
): Modifier {
    val active = LocalCustomBgActive.current
    val pluginOverride by XenonPluginStore.activeUiOverrideFlow.collectAsStateWithLifecycle()
    val effectiveCorner = pluginOverride.cardCornerRadiusDp?.dp ?: cornerRadius
    val squircleEnabled = LocalSquircleEnabled.current
    val shape = remember(effectiveCorner, squircleEnabled) {
        if (squircleEnabled) SquircleShape(effectiveCorner) else RoundedCornerShape(effectiveCorner)
    }

    val pluginBorderColor = remember(pluginOverride.cardBorderColorHex) {
        pluginOverride.cardBorderColorHex?.let { hex ->
            runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
        }
    }
    val pluginBorderWidth = (pluginOverride.cardBorderWidthDp ?: 0.75f).dp

    if (!active) {
        return if (pluginBorderColor != null) {
            this.border(width = pluginBorderWidth, color = pluginBorderColor, shape = shape)
        } else {
            this
        }
    }

    val dark = isInDarkTheme()
    val bgState = LocalCustomBgState.current
    val borderColor = pluginBorderColor
        ?: if (dark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.34f)
    val borderMod = if (bgState.cardBorderEnabled || pluginBorderColor != null) {
        Modifier.border(width = pluginBorderWidth, color = borderColor, shape = shape)
    } else {
        Modifier
    }

    val cardBlur = LocalCustomBgCardBlur.current
    val backdrop = LocalCustomBgBackdrop.current
    if (!cardBlur || backdrop == null || !isRuntimeShaderSupported()) {
        return this.then(borderMod)
    }

    val livePreview = LocalCustomBgLivePreview.current
    val opacity = (livePreview?.cardOpacityOverride ?: bgState.cardOpacity).coerceIn(0.10f, 0.95f)
    val blurRadius = (livePreview?.cardBlurRadiusOverride ?: bgState.cardBlurRadius).coerceIn(10f, 90f)
    val opaqueCard = resolvedOpaqueCardSurface(tintOverride ?: COUITheme.colorScheme.cardBackground)
    val style = remember(opaqueCard, dark, opacity, blurRadius) {
        ViewBlurStyle(
            blurRadiusPx = blurRadius,
            layer1 = opaqueCard.copy(alpha = opacity),
            mode1 = BlendMode.SrcOver,
            layer2 = if (dark) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.10f),
            mode2 = BlendMode.SrcOver,
        )
    }
    return this
        .couiViewBlur(backdrop = backdrop, style = style, shape = shape)
        .then(borderMod)
}

/** Card colors adapted for custom background (frosted blur vs dark/light translucent mask vs solid). */
@Composable
fun glassCardColors(
    defaultColor: Color = COUITheme.colorScheme.cardBackground,
): CardColors {
    val active = LocalCustomBgActive.current
    val cardBlur = LocalCustomBgCardBlur.current
    val backdrop = LocalCustomBgBackdrop.current
    val bgState = LocalCustomBgState.current
    val livePreview = LocalCustomBgLivePreview.current
    val pluginOverride by XenonPluginStore.activeUiOverrideFlow.collectAsStateWithLifecycle()
    val pluginTint = remember(pluginOverride.cardSurfaceTintHex) {
        pluginOverride.cardSurfaceTintHex?.let { hex ->
            runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
        }
    }
    val baseColor = if (pluginTint != null) pluginTint.compositeOver(defaultColor) else defaultColor
    val opacity = (livePreview?.cardOpacityOverride ?: bgState.cardOpacity).coerceIn(0.10f, 0.95f)
    val resolved = when {
        cardBlur && backdrop != null && isRuntimeShaderSupported() -> Color.Transparent
        active -> resolvedOpaqueCardSurface(baseColor).copy(alpha = opacity)
        else -> baseColor
    }
    return CardDefaults.defaultColors(color = resolved)
}

/** Accent-tinted hero card colors that still frost cleanly over custom wallpapers. */
@Composable
fun glassHeroCardColor(accent: Color): Color {
    val dark = isInDarkTheme()
    return if (dark) {
        accent.copy(alpha = 0.30f).compositeOver(COUITheme.colorScheme.backgroundWithCard)
    } else {
        accent.copy(alpha = 0.22f).compositeOver(COUITheme.colorScheme.cardBackground)
    }
}
