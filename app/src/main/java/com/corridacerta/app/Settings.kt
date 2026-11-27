package com.corridacerta.app

import android.content.Context

class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("corrida_certa", Context.MODE_PRIVATE)

    var minPerKm: Float
        get() = prefs.getFloat("minPerKm", 1.5f)
        set(v) = prefs.edit().putFloat("minPerKm", v).apply()

    var minPerHour: Float
        get() = prefs.getFloat("minPerHour", 25f)
        set(v) = prefs.edit().putFloat("minPerHour", v).apply()

    var minRating: Float
        get() = prefs.getFloat("minRating", 4.7f)
        set(v) = prefs.edit().putFloat("minRating", v).apply()
}
