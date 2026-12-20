package com.glassfp.ultra

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.min

class FingerprintView(context: Context) : View(context) {
    var effect: String = "Neon Scan"
    var tint: Int = Color.rgb(184, 199, 255)
    var speed: Float = 1f
    var rippleScale: Float = 1f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val base = min(width, height) * 0.34f * rippleScale
        phase = (phase + 0.035f * speed).let { if (it > 1f) it - 1f else it }
        val color = when (effect) {
            "Electric Gold" -> Color.rgb(255, 205, 110)
            "Galaxy" -> Color.rgb(194, 151, 255)
            "Fire" -> Color.rgb(255, 126, 105)
            "Water Ripple" -> Color.rgb(100, 220, 235)
            "Frost" -> Color.rgb(160, 225, 255)
            else -> tint
        }
        // Soft pulsing halo
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = color
        paint.alpha = 65
        val radius = base * (0.72f + phase * 0.48f)
        canvas.drawCircle(cx, cy, radius, paint)
        paint.alpha = 180
        paint.strokeWidth = 3f
        canvas.drawCircle(cx, cy, base * 0.68f, paint)

        // Stylised fingerprint ridges built from nested arcs.
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = min(width, height) * 0.012f
        paint.alpha = 220
        val fp = Path()
        val r = base * 0.58f
        for (i in 0..7) {
            val inset = i * base * 0.075f
            val rect = RectF(cx - r + inset, cy - r + inset, cx + r - inset, cy + r - inset)
            fp.reset()
            fp.addArc(rect, 205f + i * 4f, 250f - i * 12f)
            canvas.drawPath(fp, paint)
        }
        // Center fingerprint loop
        paint.strokeWidth = min(width, height) * 0.014f
        val center = Path().apply {
            moveTo(cx, cy + base * 0.34f)
            cubicTo(cx - base * .25f, cy + base * .08f, cx - base * .22f, cy - base * .32f, cx, cy - base * .28f)
            cubicTo(cx + base * .22f, cy - base * .24f, cx + base * .22f, cy + base * .12f, cx, cy + base * .18f)
        }
        canvas.drawPath(center, paint)
        // Ripple rings
        paint.strokeWidth = 2f
        paint.alpha = 130
        val ripple = base * (0.85f + phase * 0.9f)
        canvas.drawCircle(cx, cy, ripple, paint)
        postInvalidateDelayed(32)
    }
}
