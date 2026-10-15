/*
 * SPDX-FileCopyrightText: 2025 The Android Open Source Project
 * SPDX-FileCopyrightText: 2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock.view

import android.annotation.SuppressLint
import com.android.systemui.customization.clocks.view.DigitalClockTextView
import com.android.systemui.plugins.keyguard.ui.clocks.ClockAxisStyle
import com.libremobileos.clock.FlexClockContext

/**
 * The text view of the default flex clock, drawn with one of our fonts. Our fonts have no
 * adjustable axes, so the clock offers no axis presets and ignores axis settings. The weights below
 * match the previous default clock (lockscreen 400, doze 200) and only apply to fonts with a 'wght'
 * axis; unsupported axes are dropped when the typeface variant is created.
 */
@SuppressLint("ViewConstructor")
class FlexClockTextView(clockCtx: FlexClockContext, isLargeClock: Boolean) :
    DigitalClockTextView(clockCtx) {
    override val typefaceCache = clockCtx.typefaceCache.getVariantCache(Unit)
    override var fontVariations: FontVariations = FONT_VARIATIONS

    override fun updateFontVariations(lsAxes: ClockAxisStyle): FontVariations = FONT_VARIATIONS

    companion object {
        private val FONT_VARIATIONS = FontVariations(lockscreen = "'wght' 400", doze = "'wght' 200")
    }
}
