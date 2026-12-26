// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Flowpay (original work); modified 2026 OffPay

package com.offpay.icc.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.offpay.icc.utils.findComponentActivity

/**
 * OffPay is deliberately dark-only: the payment overlay, dialogs and home
 * screen are all designed against a black surface. Dynamic (Material You)
 * color is intentionally NOT used — on Android 12+ it silently replaced the
 * brand palette with wallpaper-derived colors. The old "light" scheme was
 * fake (black background with light accents) and has been removed.
 */
@Composable
fun OffPayTheme(
    content: @Composable () -> Unit
) {
    val accent = LocalOffPayAccentTheme.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findComponentActivity()?.window ?: return@SideEffect
            // Set status bar to black to match the dark UI theme
            window.statusBarColor = android.graphics.Color.rgb(0xF5, 0xF8, 0xFA)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = accent.primary, onPrimary = accent.onAccent,
            secondary = accent.accent, onSecondary = accent.onAccent,
            tertiary = accent.accentLight, onTertiary = accent.onAccent,
            background = OffPayBlack, surface = OffPayDarkGray,
            onBackground = OffPayTextWhite, onSurface = OffPayTextWhite
        ),
        typography = Typography,
        content = content
    )
}
