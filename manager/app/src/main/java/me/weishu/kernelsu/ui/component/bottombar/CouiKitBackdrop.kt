package me.weishu.kernelsu.ui.component.bottombar

import androidx.compose.runtime.staticCompositionLocalOf
import com.itos.coui.backdrop.CouiBackdrop

/**
 * The backdrop COUI-Kit's floating surfaces sample.
 *
 * A floating surface refracts the pixels behind it, so it needs a recording of the page to
 * read. [CouiBackdrop] is that recording, and it has to be attached to the page content with
 * `couiBackdrop(backdrop)` - creating one and drawing with it without attaching is what makes
 * the capsule render an empty sample, which reads as a solid black slab under the bar.
 *
 * Provided around the page content and read by the bottom bar, so the bar sits outside the
 * recording it samples and cannot capture itself.
 */
val LocalCouiKitBackdrop = staticCompositionLocalOf<CouiBackdrop?> { null }
