package me.weishu.kernelsu.ui

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The UI style of the manager app.
 *
 * [Coui] is the ColorOS 17 (COUI 17) design language and replaces the former MiuiX style;
 * [Material] is the Material 3 / Material You (Monet) style. The stored preference value for
 * [Coui] stays "miuix" so a device that picked MiuiX before the switch keeps its choice.
 */
enum class UiMode(val value: String) {
    Coui("miuix"),
    Material("material");

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Material.value -> Material
            else -> Coui
        }

        val DEFAULT_VALUE = Coui.value
    }
}

val LocalUiMode = staticCompositionLocalOf { UiMode.Coui }
