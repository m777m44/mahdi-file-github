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
    private val colors = intArrayOf(
        0xFF0E4FBF.toInt(), 0xFF1B6EF3.toInt(), 0xFF17B890.toInt(), 0xFF0E4FBF.toInt(),
    )
    private var phase = 0f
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
        if (w > 0) {
            // تدرج بعرض ضعف الشاشة يتكرر بإحكام (أول لون = آخر لون) ليتحرك بسلاسة
            paint.shader = LinearGradient(
                0f, 0f, w * 2f, 0f, colors, null, Shader.TileMode.REPEAT,
            )
        }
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
