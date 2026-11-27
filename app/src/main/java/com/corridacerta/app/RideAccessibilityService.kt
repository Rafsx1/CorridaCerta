package com.corridacerta.app

import android.accessibilityservice.AccessibilityService
import android.provider.Settings as AndroidSettings
import android.view.accessibility.AccessibilityEvent

class RideAccessibilityService : AccessibilityService() {

    private lateinit var overlay: OverlayManager
    private lateinit var settings: Settings
    private var lastSignature = ""
    private var lastTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        overlay = OverlayManager(this)
        settings = Settings(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!AndroidSettings.canDrawOverlays(this)) return

        val root = rootInActiveWindow ?: return
        val texts = mutableListOf<String>()
        RideParser.collectText(root, texts)

        val offer = RideParser.parse(texts)
        if (offer == null) return

        val signature = "${offer.price}-${offer.totalKm}-${offer.totalMinutes}"
        val now = System.currentTimeMillis()
        if (signature == lastSignature && now - lastTime < 3000) return
        lastSignature = signature
        lastTime = now

        val result = RideEvaluator.evaluate(offer, settings)
        overlay.show(result)
    }

    override fun onInterrupt() {
        overlay.hide()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::overlay.isInitialized) overlay.hide()
    }
}
