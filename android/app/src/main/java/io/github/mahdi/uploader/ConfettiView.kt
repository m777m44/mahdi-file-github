package io.github.mahdi.uploader

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.sin

// 3.0.0: انفجار احتفالي بالجزيئات (Confetti) عند نجاح الرفع أو تحقيق إنجاز
// عرض يُضاف فوق نافذة النشاط ثم يُزال تلقائياً بعد انتهاء الحركة
class ConfettiView(context: Context) : View(context) {

    private class P(var x: Float, var y: Float, var vx: Float, var vy: Float,
                    val color: Int, val size: Float, val spin: Float) {
        var angle = 0f
    }

    private val parts = mutableListOf<P>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = intArrayOf(
        0xFF17B890.toInt(), 0xFF1B6EF3.toInt(), 0xFFFFD166.toInt(),
        0xFF8B5CF6.toInt(), 0xFFFF6B9D.toInt(), 0xFF00E5FF.toInt(),
    )

    fun burst(cx: Float, cy: Float, count: Int = 80) {
        repeat(count) {
            val a = Math.random() * 2 * Math.PI
            val speed = 8f + Math.random() * 16f
            parts.add(P(
                cx, cy,
                (speed * cos(a)).toFloat(), (speed * sin(a)).toFloat() - 6f,
                colors[(Math.random() * colors.size).toInt()],
                (6f + Math.random() * 8f).toFloat(),
                (Math.random() * 24 - 12).toFloat(),
            ))
        }
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1400L
            interpolator = DecelerateInterpolator(0.8f)
            addUpdateListener {
                for (p in parts) {
                    p.x += p.vx
                    p.y += p.vy
                    p.vy += 0.55f // جاذبية
                    p.vx *= 0.985f // مقاومة هواء
                    p.angle += p.spin
                }
                alpha = 1f - (it.animatedValue as Float) * 0.85f
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(a: Animator) {
                    (parent as? ViewGroup)?.removeView(this@ConfettiView)
                }
            })
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (p in parts) {
            paint.color = p.color
            canvas.save()
            canvas.rotate(p.angle, p.x, p.y)
            canvas.drawRect(p.x, p.y, p.x + p.size, p.y + p.size * 0.6f, paint)
            canvas.restore()
        }
    }

    companion object {
        // انفجار في منتصف نافذة النشاط — يستخدم عند نجاح الرفع/الإنجاز
        fun celebrate(activity: Activity, count: Int = 80) {
            try {
                val decor = activity.window.decorView as? ViewGroup ?: return
                val v = ConfettiView(activity)
                v.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                decor.addView(v)
                v.post { v.burst(decor.width / 2f, decor.height / 3f, count) }
            } catch (_: Exception) { }
        }
    }
}
