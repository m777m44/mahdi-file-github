package io.github.mahdi.uploader

import android.app.Activity
import android.graphics.PixelFormat
import android.view.Choreographer
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

// 5.0.0: عدّاد إطارات مخفي — مراقبة حيّة لسلاسة الحركات دون لمس الواجهة (يُفتح من لوحة الأوامر)
object FpsMeter {

    private var overlay: TextView? = null
    private var frames = 0
    private var lastTick = 0L
    private var active = false

    private var frameCallback: Choreographer.FrameCallback? = null

    private fun ensureCallback() {
        if (frameCallback != null) return
        frameCallback = Choreographer.FrameCallback { _ ->
            frames++
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    fun isActive(): Boolean = active

    fun toggle(activity: Activity): Boolean =
        if (active) hide(activity) else show(activity)

    private fun show(activity: Activity): Boolean {
        return try {
            val wm = activity.getSystemService(WindowManager::class.java) ?: return false
            val tv = TextView(activity).apply {
                text = "⚡ FPS …"
                textSize = 12f
                setTextColor(0xFF17B890.toInt())
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 24f
                    setColor(0xE616203A.toInt())
                }
                setPadding(24, 10, 24, 10)
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 120
            }
            wm.addView(tv, params)
            overlay = tv
            frames = 0
            lastTick = System.currentTimeMillis()
            active = true
            ensureCallback()
            Choreographer.getInstance().postFrameCallback(frameCallback)

            val tick = object : Runnable {
                override fun run() {
                    if (!active) return
                    val now = System.currentTimeMillis()
                    val fps = (frames * 1000L) / (now - lastTick).coerceAtLeast(1)
                    frames = 0
                    lastTick = now
                    tv.text = "⚡ $fps FPS"
                    tv.postDelayed(this, 1000)
                }
            }
            tv.postDelayed(tick, 1000)
            true
        } catch (_: Exception) {
            active = false
            false
        }
    }

    private fun hide(activity: Activity): Boolean {
        return try {
            Choreographer.getInstance().removeFrameCallback(frameCallback)
            frameCallback = null
            overlay?.let {
                activity.getSystemService(WindowManager::class.java)?.removeView(it)
            }
            true
        } finally {
            overlay = null
            active = false
        }
    }
}
