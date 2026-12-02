package io.github.mahdi.uploader

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

// 2.0.0: شريط تدرج متحرك بلا توقف — ألوان الهوية تتحرك بسلاسة عبر الشاشة
// (أزرق داكن ← أزرق ← زمردي) مع إيقاف تلقائي عند الفصل لتوفير البطارية
class AnimatedGradientView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    private var colors = intArrayOf(
        0xFF0E4FBF.toInt(), 0xFF1B6EF3.toInt(), 0xFF17B890.toInt(), 0xFF0E4FBF.toInt(),
    )
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 4200L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            phase = it.animatedValue as Float
            try { invalidate() } catch (_: Exception) { }
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildShader(w)
    }

    private fun rebuildShader(w: Int) {
        if (w > 0) {
            // تدرج بعرض ضعف الشاشة يتكرر بإحكام (أول لون = آخر لون) ليتحرك بسلاسة
            paint.shader = LinearGradient(
                0f, 0f, w * 2f, 0f, colors, null, Shader.TileMode.REPEAT,
            )
        }
    }

    // 3.0.0: تكيّف الشريط مع لون التمييز المختار — يمزج لون التمييز مع هوية التطبيق
    fun setAccent(accent: Int) {
        val dark = blend(accent, 0xFF0E1729.toInt(), 0.55f)
        val bright = blend(accent, 0xFFFFFFFF.toInt(), 0.25f)
        colors = intArrayOf(dark, accent, bright, dark)
        rebuildShader(width)
        invalidate()
    }

    private fun blend(c1: Int, c2: Int, ratio: Float): Int {
        val r = (ratio * 256).toInt().coerceIn(0, 256)
        val a1 = (c1 shr 24) and 0xFF; val r1 = (c1 shr 16) and 0xFF
        val g1 = (c1 shr 8) and 0xFF; val b1 = c1 and 0xFF
        val a2 = (c2 shr 24) and 0xFF; val r2 = (c2 shr 16) and 0xFF
        val g2 = (c2 shr 8) and 0xFF; val b2 = c2 and 0xFF
        val mix = { x: Int, y: Int -> (x + (y - x) * r / 256) }
        return ((mix(a1, a2) shl 24) or (mix(r1, r2) shl 16) or
            (mix(g1, g2) shl 8) or mix(b1, b2))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        if (w <= 0f) return
        canvas.save()
        canvas.translate(-phase * width, 0f)
        canvas.drawRect(0f, 0f, w * 3f, height.toFloat(), paint)
        canvas.restore()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        try { animator.start() } catch (_: Exception) { }
    }

    override fun onDetachedFromWindow() {
        try { animator.cancel() } catch (_: Exception) { }
        super.onDetachedFromWindow()
    }
}
