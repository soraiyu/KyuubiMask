/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Fox orange palette shared with the sister app FoxAppMemo.
 *
 * The base orange is the launcher icon background (#F6882D). It is used as
 * `primary` on dark surfaces (7.56:1 on #121212, with dark text on top at
 * 6.87:1); on light surfaces / under white text it is too light (2.48:1),
 * so the deep derivative is used there instead (white on it: 4.88:1).
 *
 * Mirrors the XML tokens in res/values/colors.xml (fox_orange,
 * fox_orange_deep, fox_orange_light) — keep the two in sync.
 */
val FoxOrange = Color(0xFFF6882D)
val FoxOrangeDeep = Color(0xFFB5560A)
val FoxOrangeLight = Color(0xFFFFA94D)
