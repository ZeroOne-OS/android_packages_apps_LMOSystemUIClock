/*
 * SPDX-FileCopyrightText: 2022 The Android Open Source Project
 * SPDX-FileCopyrightText: 2024-2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import android.content.Context
import androidx.annotation.FontRes
import androidx.annotation.StringRes
import com.android.systemui.customization.clocks.ClockContextImpl
import com.android.systemui.customization.clocks.ClockLogger
import com.android.systemui.customization.clocks.TimeKeeperImpl
import com.android.systemui.customization.clocks.TypefaceCache
import com.android.systemui.plugins.annotations.Requires
import com.android.systemui.plugins.keyguard.ui.clocks.ClockController
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMessageBuffers
import com.android.systemui.plugins.keyguard.ui.clocks.ClockMetadata
import com.android.systemui.plugins.keyguard.ui.clocks.ClockPickerConfig
import com.android.systemui.plugins.keyguard.ui.clocks.ClockProviderPlugin
import com.android.systemui.plugins.keyguard.ui.clocks.ClockSettings
import com.libremobileos.clock.controller.FlexClockController

private val TAG = LMOClockProvider::class.simpleName

/** Our clocks: the default AOSP clock, each with its own font */
enum class LMOClock(
    val id: String,
    @FontRes val fontRes: Int,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
) {
    ALBERT_SANS(
        "AlbertSansClock",
        R.font.albertsans,
        R.string.clock_albert_sans_name,
        R.string.clock_albert_sans_description,
    ),
    BLAKA("BlakaClock", R.font.blaka, R.string.clock_blaka_name, R.string.clock_blaka_description),
    CREEPSTER(
        "CreepsterClock",
        R.font.creepster,
        R.string.clock_creepster_name,
        R.string.clock_creepster_description,
    ),
    KABLAMMO(
        "KablammoClock",
        R.font.kablammo,
        R.string.clock_kablammo_name,
        R.string.clock_kablammo_description,
    ),
    MODAK("ModakClock", R.font.modak, R.string.clock_modak_name, R.string.clock_modak_description),
    MYSTERY_QUEST(
        "MysteryQuestClock",
        R.font.mysteryquest,
        R.string.clock_mystery_quest_name,
        R.string.clock_mystery_quest_description,
    ),
    RUBIK_DIRT(
        "RubikDirtClock",
        R.font.rubikdirt,
        R.string.clock_rubik_dirt_name,
        R.string.clock_rubik_dirt_description,
    ),
    RUBIK_DISTRESSED(
        "RubikDistressedClock",
        R.font.rubikdistressed,
        R.string.clock_rubik_distressed_name,
        R.string.clock_rubik_distressed_description,
    ),
    RUBIK_GEMSTONES(
        "RubikGemstonesClock",
        R.font.rubikgemstones,
        R.string.clock_rubik_gemstones_name,
        R.string.clock_rubik_gemstones_description,
    ),
    RUBIK_MARKER_HATCH(
        "RubikMarkerHatchClock",
        R.font.rubikmarkerhatch,
        R.string.clock_rubik_market_hatch_name,
        R.string.clock_rubik_market_hatch_description,
    );

    companion object {
        fun fromId(id: String?): LMOClock? = entries.firstOrNull { it.id == id }
    }
}

/** Provides our clocks, built like the default system clock (AOSP's DefaultClockProvider) */
@Requires(target = ClockProviderPlugin::class, version = ClockProviderPlugin.VERSION)
class LMOClockProvider : ClockProviderPlugin {

    private var messageBuffers: ClockMessageBuffers? = null

    private lateinit var pluginContext: Context

    override fun onCreate(sysuiCtx: Context, pluginCtx: Context) {
        pluginContext = pluginCtx
    }

    override fun initialize(buffers: ClockMessageBuffers?) {
        messageBuffers = buffers
    }

    override fun getClocks(): List<ClockMetadata> = LMOClock.entries.map { ClockMetadata(it.id) }

    override fun createClock(ctx: Context, settings: ClockSettings): ClockController {
        val clock =
            LMOClock.fromId(settings.clockId)
                ?: throw IllegalArgumentException("${settings.clockId} is unsupported by $TAG")

        val buffers = messageBuffers ?: ClockMessageBuffers(ClockLogger.DEFAULT_MESSAGE_BUFFER)
        val typefaceCache =
            TypefaceCache<Unit>(buffers.infraMessageBuffer, NUM_CLOCK_FONT_ANIMATION_STEPS) {
                pluginContext.resources.getFont(clock.fontRes)
            }
        // The clock views use the resources of SystemUIClocks-CommonLib, which are built into
        // this plugin, so they are created with the plugin context.
        return FlexClockController(
            clock,
            FlexClockContext(
                typefaceCache,
                ClockContextImpl(
                    context = pluginContext,
                    resources = pluginContext.resources,
                    settings = settings,
                    messageBuffer = buffers.infraMessageBuffer,
                    // Our fonts have no axes to animate on a fidget tap, so no haptics for it
                    vibrator = null,
                    timeKeeper = TimeKeeperImpl(),
                    isAnimationEnabled = true,
                ),
            ),
            buffers,
        )
    }

    override fun getClockPickerConfig(settings: ClockSettings): ClockPickerConfig {
        if (LMOClock.fromId(settings.clockId) == null || !this::pluginContext.isInitialized) {
            throw IllegalArgumentException("${settings.clockId} is unsupported by $TAG")
        }

        val thumbnail = pluginContext.resources.getDrawable(R.drawable.clock_default_thumbnail, null)

        // TODO: Check where it's used and fix it correctly
        //       with proper clock names and description.
        //       right now, plugin is broken when using plugin resources.
        return ClockPickerConfig(
            settings.clockId.toString(),
            "Default clock",
            "Default clock description",
            // TODO(b/352049256): Update placeholder to actual resource
            thumbnail,
            isReactiveToTone = true,
            axes = emptyList(),
            presetConfig = null,
        )
    }

    companion object {
        // 750ms @ 120hz -> 90 frames of animation
        // In practice, 30 looks good enough and limits our memory usage
        const val NUM_CLOCK_FONT_ANIMATION_STEPS = 30
    }
}
