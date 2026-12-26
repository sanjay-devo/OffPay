// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Flowpay (original work); modified 2026 OffPay

package com.offpay.icc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.offpay.icc.ui.home.HomeAppearance
import com.offpay.icc.ui.home.rememberHomeAppearance

data class OffPayAccentTheme(
    val primary: Color,
    val primaryDark: Color,
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val accent: Color,
    val accentLight: Color,
    val onAccent: Color = Color.White,
    val settingsControl: Color = primaryDark,
    val onSettingsControl: Color = Color.White,
    val onPrimaryDark: Color = onAccent
)

/** DESIGN.md: leaf green actions on a brand-yellow header. */
val BlueAccentTheme = OffPayAccentTheme(
    primary = Color(0xFF318616),
    primaryDark = Color(0xFF0C831F),
    headerGradientStart = Color(0xFFF8CB46),
    headerGradientEnd = Color(0xFFF6C033),
    accent = Color(0xFF318616),
    accentLight = Color(0xFF3FA21E)
)

val LocalOffPayAccentTheme = compositionLocalOf { BlueAccentTheme }

val MonochromeAccentTheme = OffPayAccentTheme(
    primary = Color(0xFFF0F0EE),
    primaryDark = Color(0xFFD8D8D5),
    headerGradientStart = Color(0xFFFBFBFA),
    headerGradientEnd = Color(0xFFE8E8E5),
    accent = Color(0xFFF0F0EE),
    accentLight = Color.White,
    onAccent = Color(0xFF202023),
    settingsControl = Color.Black
)

fun accentThemeFor(monochrome: Boolean) = if (monochrome) MonochromeAccentTheme else BlueAccentTheme

fun accentThemeFor(appearance: HomeAppearance) = accentThemeFor(appearance.monochrome)

/** One saved colour selection, observed live by every Compose Activity. */
@Composable
fun OffPayAccentProvider(content: @Composable () -> Unit) {
    val appearance by rememberHomeAppearance()
    CompositionLocalProvider(LocalOffPayAccentTheme provides accentThemeFor(appearance), content = content)
}
