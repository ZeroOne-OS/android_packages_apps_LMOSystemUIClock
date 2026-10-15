/*
 * SPDX-FileCopyrightText: 2025 The Android Open Source Project
 * SPDX-FileCopyrightText: 2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import com.android.systemui.customization.clocks.ClockContext
import com.android.systemui.customization.clocks.ClockContextImpl
import com.android.systemui.customization.clocks.TypefaceCache
import com.android.systemui.log.core.MessageBuffer

class FlexClockContext(
    val typefaceCache: TypefaceCache<Unit>,
    private val innerCtx: ClockContextImpl,
) : ClockContext by innerCtx {
    fun copy(messageBuffer: MessageBuffer): FlexClockContext {
        return FlexClockContext(typefaceCache, innerCtx.copy(messageBuffer = messageBuffer))
    }
}
