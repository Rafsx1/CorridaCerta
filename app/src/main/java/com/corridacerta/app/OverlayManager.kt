package com.corridacerta.app

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import java.util.Locale

class OverlayManager(private val context: Context) {

    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var view: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable { hide() }

    fun show(r: RideResult) {
        hide()
        val v = LayoutInflater.from(context).inflate(R.layout.overlay_ride, null)

        val color = when (r.verdict) {
            Verdict.GOOD -> Color.parseColor("#2E7D32")
            Verdict.MEDIUM -> Color.parseColor("#F9A825")
            Verdict.BAD -> Color.parseColor("#C62828")
        }
        val title = when (r.verdict) {
            Verdict.GOOD -> "VALE A PENA"
            Verdict.MEDIUM -> "ATENÇÃO"
            Verdict.BAD -> "NÃO COMPENSA"
        }

        v.findViewById<View>(R.id.card).setBackgroundColor(color)
        v.findViewById<TextView>(R.id.tvVerdict).text = title
        v.findViewById<TextView>(R.id.tvPerKm).text =
            String.format(Locale("pt", "BR"), "R$ %.2f por km", r.perKm)
        v.findViewById<TextView>(R.id.tvPerHour).text =
            String.format(Locale("pt", "BR"), "R$ %.2f por hora", r.perHour)
        v.findViewById<TextView>(R.id.tvRating).text =
            if (r.rating != null) String.format(Locale("pt", "BR"), "Nota %.2f", r.rating) else "Nota não encontrada"

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        params.y = 120

        wm.addView(v, params)
        view = v
        handler.postDelayed(hideRunnable, 12000)
    }

    fun hide() {
        handler.removeCallbacks(hideRunnable)
        view?.let {
            try { wm.removeView(it) } catch (_: Exception) {}
        }
        view = null
    }
}
