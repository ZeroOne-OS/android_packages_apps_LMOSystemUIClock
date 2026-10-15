/*
 * SPDX-FileCopyrightText: 2026 The LibreMobileOS Foundation
 * SPDX-License-Identifier: Apache-2.0
 */

package com.libremobileos.clock

import android.content.res.ColorStateList
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Clock picker thumbnail: the digits of AOSP's default clock thumbnail ("09" over "30"), drawn in
 * the font of the clock. Drawn white like AOSP's; the picker colors it with a color filter.
 */
class ClockThumbnailDrawable(typeface: Typeface, density: Float) : Drawable() {
    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.typeface = typeface
            textSize = REFERENCE_TEXT_SIZE
        }
    private val intrinsicWidth = (WIDTH_DP * density).roundToInt()
    private val intrinsicHeight = (HEIGHT_DP * density).roundToInt()
    private val topBounds = Rect().also { paint.getTextBounds(TOP_LINE, 0, TOP_LINE.length, it) }
    private val bottomBounds =
        Rect().also { paint.getTextBounds(BOTTOM_LINE, 0, BOTTOM_LINE.length, it) }

    private var colorFilter: ColorFilter? = null
    private var tintList: ColorStateList? = null
    private var tintBlendMode: BlendMode = BlendMode.SRC_IN

    override fun draw(canvas: Canvas) {
        val gap = REFERENCE_TEXT_SIZE * LINE_GAP
        val contentWidth = maxOf(topBounds.width(), bottomBounds.width()).toFloat()
        val contentHeight = topBounds.height() + gap + bottomBounds.height()
        if (contentWidth <= 0f || contentHeight <= 0f) return

        val scale = min(bounds.width() / contentWidth, bounds.height() / contentHeight)
        paint.colorFilter = colorFilter ?: tintFilter()

        val saveCount = canvas.save()
        canvas.translate(bounds.exactCenterX(), bounds.exactCenterY())
        canvas.scale(scale, scale)
        val top = -contentHeight / 2f
        canvas.drawText(TOP_LINE, -topBounds.exactCenterX(), top - topBounds.top, paint)
        canvas.drawText(
            BOTTOM_LINE,
            -bottomBounds.exactCenterX(),
            top + topBounds.height() + gap - bottomBounds.top,
            paint,
        )
        canvas.restoreToCount(saveCount)
    }

    private fun tintFilter(): ColorFilter? {
        val color = tintList?.getColorForState(state, Color.WHITE) ?: return null
        return BlendModeColorFilter(color, tintBlendMode)
    }

    override fun getIntrinsicWidth() = intrinsicWidth

    override fun getIntrinsicHeight() = intrinsicHeight

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        invalidateSelf()
    }

    override fun getAlpha() = paint.alpha

    override fun setColorFilter(colorFilter: ColorFilter?) {
        this.colorFilter = colorFilter
        invalidateSelf()
    }

    override fun getColorFilter() = colorFilter

    override fun setTintList(tint: ColorStateList?) {
        tintList = tint
        invalidateSelf()
    }

    override fun setTintBlendMode(blendMode: BlendMode?) {
        tintBlendMode = blendMode ?: BlendMode.SRC_IN
        invalidateSelf()
    }

    override fun isStateful() = tintList?.isStateful == true

    override fun onStateChange(state: IntArray): Boolean = isStateful

    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {
        private const val TOP_LINE = "09"
        private const val BOTTOM_LINE = "30"

        // Size of AOSP's clock_default_thumbnail
        private const val WIDTH_DP = 36
        private const val HEIGHT_DP = 50

        private const val REFERENCE_TEXT_SIZE = 100f
        private const val LINE_GAP = 0.08f
    }
}
