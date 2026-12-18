package com.example.ffsens

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.IBinder
import android.view.*

class CrosshairView(c: Context, var color: Int = Color.RED, var size: Float = 25f) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 3f
    }
    override fun onDraw(cv: Canvas) {
        p.color = color
        val x = width / 2f; val y = height / 2f
        cv.drawCircle(x, y, 5f, p)
        cv.drawLine(x - size, y, x - 10, y, p)
        cv.drawLine(x + 10, y, x + size, y, p)
        cv.drawLine(x, y - size, x, y - 10, p)
        cv.drawLine(x, y + 10, x, y + size, p)
    }
}

class CrosshairService : Service() {
    private var view: View? = null
    private val wm get() = getSystemService(WINDOW_SERVICE) as WindowManager

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val ch = "xhair"
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel(ch, "Crosshair", NotificationManager.IMPORTANCE_LOW))
        startForeground(1, Notification.Builder(this, ch)
            .setContentTitle("Crosshair กำลังทำงาน")
            .setSmallIcon(android.R.drawable.ic_menu_compass).build())
        if (view == null) {
            val lp = WindowManager.LayoutParams(
                200, 200,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.CENTER }
            view = CrosshairView(this).also { wm.addView(it, lp) }
        }
        running = true
        return START_STICKY
    }

    override fun onDestroy() {
        view?.let { wm.removeView(it) }
        view = null
        running = false
        super.onDestroy()
    }

    companion object { @Volatile var running = false }
}
