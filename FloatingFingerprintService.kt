package com.glassfp.ultra

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

class FloatingFingerprintService : Service() {
    private var window: WindowManager? = null
    private var overlay: LinearLayout? = null
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlay != null) return START_NOT_STICKY
        window = getSystemService(WINDOW_SERVICE) as WindowManager
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(8, 8, 8, 8); background = GradientDrawable().apply { setColor(Color.argb(30, 20, 20, 30)); cornerRadius = 28f; setStroke(2, Color.argb(100, 184, 199, 255)) } }
        val close = TextView(this).apply { text = "×  Close"; textSize = 12f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; setPadding(12, 6, 12, 6); setOnClickListener { stopSelf() } }
        val fp = FingerprintView(this).apply { effect = "Hologram"; layoutParams = LinearLayout.LayoutParams(220, 220) }
        box.addView(close); box.addView(fp)
        val type = if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(260, 280, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, android.graphics.PixelFormat.TRANSLUCENT).apply { gravity = Gravity.CENTER; x = 0; y = 0 }
        try { window?.addView(box, params); overlay = box } catch (_: Exception) { stopSelf() }
        return START_NOT_STICKY
    }
    override fun onDestroy() { try { overlay?.let { window?.removeView(it) } } catch (_: Exception) {}; overlay = null; super.onDestroy() }
}
