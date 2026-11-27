package com.corridacerta.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var settings: Settings
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        settings = Settings(this)
        tvStatus = findViewById(R.id.tvStatus)

        val etKm = findViewById<EditText>(R.id.etKm)
        val etHour = findViewById<EditText>(R.id.etHour)
        val etRating = findViewById<EditText>(R.id.etRating)

        etKm.setText(settings.minPerKm.toString())
        etHour.setText(settings.minPerHour.toString())
        etRating.setText(settings.minRating.toString())

        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            startActivity(
                Intent(
                    AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        }

        findViewById<Button>(R.id.btnAccess).setOnClickListener {
            startActivity(Intent(AndroidSettings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            settings.minPerKm = etKm.text.toString().replace(",", ".").toFloatOrNull() ?: 1.5f
            settings.minPerHour = etHour.text.toString().replace(",", ".").toFloatOrNull() ?: 25f
            settings.minRating = etRating.text.toString().replace(",", ".").toFloatOrNull() ?: 4.7f
            Toast.makeText(this, "Metas salvas", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        val overlayOk = AndroidSettings.canDrawOverlays(this)
        tvStatus.text = if (overlayOk)
            "Sobreposição: ativa. Agora ative a leitura da tela em Acessibilidade."
        else
            "Sobreposição: desativada. Toque no primeiro botão."
    }
}
