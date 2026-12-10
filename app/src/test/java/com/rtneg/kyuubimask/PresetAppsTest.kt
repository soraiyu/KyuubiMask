/*
 * Copyright (c) 2026 soraiyu
 *
 * SPDX-License-Identifier: MIT
 */
package com.rtneg.kyuubimask

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PresetAppsTest {

    @Test
    fun `catalog contains the nine presets with unique packages`() {
        assertEquals(9, PresetApps.all.size)
        assertEquals(PresetApps.all.size, PresetApps.packages.size)
        assertTrue("org.telegram.messenger" in PresetApps.packages)
        assertTrue("com.facebook.orca" in PresetApps.packages)
        assertTrue("com.kakao.talk" in PresetApps.packages)
        assertTrue("org.thoughtcrime.securesms" in PresetApps.packages)
        assertTrue("com.tencent.mm" in PresetApps.packages)
    }

    @Test
    fun `shouldShow shows installed or explicitly enabled presets only`() {
        assertTrue(PresetApps.shouldShow(isInstalled = true, isExplicitlyEnabled = false))
        assertTrue(PresetApps.shouldShow(isInstalled = true, isExplicitlyEnabled = true))
        assertTrue(PresetApps.shouldShow(isInstalled = false, isExplicitlyEnabled = true))
        assertFalse(PresetApps.shouldShow(isInstalled = false, isExplicitlyEnabled = false))
    }
}
