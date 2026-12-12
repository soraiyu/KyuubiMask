/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Material 3 color scheme for KyuubiMask Compose UI.
 *
 * Key semantic mappings used by [MainToggleScreen]:
 * - Masking ON background  → primaryContainer  (#1A237E dark blue)
 * - Masking ON text        → onPrimaryContainer (#FFFFFF)
 * - Masking OFF background → background         (#121212, semantically the "default/idle" state)
 * - Masking OFF text       → onSurface          (#D0D0D0)
 * - Masking OFF hint       → onSurfaceVariant   (#909090)
 */
private val KyuubiDarkColorScheme = darkColorScheme(
    // Shared fox palette (see Color.kt): base orange on dark surfaces,
    // with dark text on top instead of white for contrast.
    primary = FoxOrange,
    onPrimary = Color(0xFF1C1C1E),
    secondary = FoxOrangeLight,
    onSecondary = Color(0xFF1C1C1E),
    primaryContainer = Color(0xFF1A237E),   // Masking-on full-screen background
    onPrimaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFF121212),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFD0D0D0),          // Masking-off text
    onSurfaceVariant = Color(0xFF909090),   // Masking-off hint
)

/**
 * KyuubiMask Compose theme wrapper.
 * Wraps content with the app's Material 3 [darkColorScheme].
 */
@Composable
fun KyuubiMaskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KyuubiDarkColorScheme,
        content = content,
    )
}
