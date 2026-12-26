// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Flowpay (original work); modified 2026 OffPay

package com.offpay.icc.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────
// OffPay design tokens — light Blinkit-style theme (see DESIGN.md).
//
// Every Compose screen draws from these; inline Color(0x…) literals outside
// this package are a CI failure (see the palette-gate step in build.yml).
// The ramp consolidates the near-duplicate greys that had accreted across
// screens (0x1E1E1E vs 0x1A1A1A, 0x8A8A8A vs 0x888888, …) into one value
// per visual role, so "card grey" or "secondary text" can be changed in
// exactly one place.
// ─────────────────────────────────────────────────────────────────────────

// Surfaces (darkest → lightest)
val OffPayBlack = Color(0xFFF5F8FA)

/** Screen background behind cards/lists. */
val OffPaySurfaceDim = Color(0xFFF5F8FA)

/** Card / dialog surface. */
val OffPayDarkGray = Color(0xFFFFFFFF)

/** Elevated surface: input fields, chips, avatars. */
val OffPayMediumGray = Color(0xFFF8F8F8)

/** Borders, dividers, inactive track. */
val OffPayLightGray = Color(0xFFE8E8E8)

/** Stronger outline / disabled container. */
val OffPayOutlineGray = Color(0xFFCCCCCC)

/** Disabled content / faint hint. */
val OffPayDisabledGray = Color(0xFF999999)

// Text (dimmest → brightest)
/** Placeholder / hint text. */
val OffPayTextGray = Color(0xFF828282)

/** Secondary text: captions, labels, timestamps. */
val OffPayTextLightGray = Color(0xFF666666)

/** Long-form body text on dark dialogs. */
val OffPayTextPale = Color(0xFF666666)

val OffPayTextWhite = Color(0xFF1F1F1F)

/** Soft white used by the welcome headline. */
val OffPayWelcomeText = Color(0xFF1F1F1F)

// Card Colors (light card variant)
val OffPayCardBackground = Color(0xFFE8E8E8)
val OffPayCardText = Color(0xFF000000)
val OffPayCardSubtext = Color(0xFF4A4A4A)

// Accents
val OffPayAccentBlue = Color(0xFF256FEF)
val OffPayAccentGreen = Color(0xFF318616)

/** Bright green used as the light end of success gradients. */
val OffPayAccentGreenBright = Color(0xFF0C831F)

// ─────────────────────────────────────────────────────────────────────────
// Transaction status palette. One color per outcome, used identically in
// the history list, detail dialog and result screen so a status never
// changes meaning between screens.
// ─────────────────────────────────────────────────────────────────────────

/** SUCCESS — bank confirmed. */
val OffPayStatusSuccess = OffPayAccentGreen

/** FAILED / declined, and destructive actions (delete, clear). */
val OffPayStatusError = Color(0xFFE03546)

/** NEEDS_REVIEW / PENDING — user attention required. */
val OffPayStatusWarning = Color(0xFFFF9800)

/** UNVERIFIED / CANCELLED — outcome unknown or nothing happened. Neutral:
 *  deliberately neither success-green nor failure-red. */
val OffPayStatusNeutral = Color(0xFF9E9E9E)

/**
 * The single mapping from a [com.offpay.icc.data.TransactionStatus] string
 * to its display color. Replaces the byte-identical getStatusColor()
 * functions that had been copy-pasted into multiple screens.
 */
fun statusColor(status: String): Color = when (status.uppercase()) {
    "SUCCESS", "SUCCESSFUL", "COMPLETED" -> OffPayStatusSuccess
    "FAILED", "DECLINED" -> OffPayStatusError
    "PENDING", "NEEDS_REVIEW" -> OffPayStatusWarning
    else -> OffPayStatusNeutral // UNVERIFIED, CANCELLED, unknown
}

// ─────────────────────────────────────────────────────────────────────────
// DESIGN.md (Blinkit-style) named palette.
// ─────────────────────────────────────────────────────────────────────────
/** Primary text on light surfaces. */
val OffPayInk = Color(0xFF1F1F1F)

/** App canvas behind every screen. */
val OffPayCanvas = Color(0xFFF5F8FA)

/** Leaf green: primary actions, ADD-style buttons, amounts. */
val OffPayLeafGreen = Color(0xFF318616)

/** Pale green fill for outlined actions. */
val OffPayGreenWash = Color(0xFFF7FFF9)

/** Brand yellow: banners and headers (never used for text). */
val OffPayYellow = Color(0xFFF8CB46)

/** Soft tile tints. */
val OffPayTileTeal = Color(0xFFE5F3F3)
val OffPayTileBlue = Color(0xFFF4F6FC)
