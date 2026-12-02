package com.ffsignal.booster

import android.app.Activity
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.content.Context
import android.telephony.TelephonyManager
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.view.WindowManager
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.res.ColorStateList

class MainActivity : Activity() {

    private lateinit var signalText: TextView
    private lateinit var statusText: TextView
    private lateinit var modeButton: Button
    private lateinit var telephony: TelephonyManager
    private var gaming = false
    private var signalListener: PhoneStateListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        telephony = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(28, 25, 28, 25)
        layout.setBackgroundColor(Color.rgb(8, 11, 18))

        fun addText(text: String, size: Float, color: Int): TextView {
            val view = TextView(this)
            view.text = text
            view.textSize = size
            view.setTextColor(color)
            view.gravity = Gravity.CENTER
            view.setPadding(8, 14, 8, 14)
            layout.addView(view)
            return view
        }

        addText("FF SIGNAL BOOSTER", 25f, Color.WHITE)
        addText("PRO • CLARO GUATEMALA", 14f, Color.GREEN)

        val panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.gravity = Gravity.CENTER
        panel.setPadding(15, 25, 15, 25)
        panel.setBackgroundColor(Color.rgb(21, 29, 43))
        layout.addView(panel)

        signalText = TextView(this)
        signalText.text = "-- dBm"
        signalText.textSize = 36f
        signalText.setTextColor(Color.GREEN)
        signalText.gravity = Gravity.CENTER
        panel.addView(signalText)

        statusText = TextView(this)
        statusText.text = "Esperando permiso para medir..."
        statusText.textSize = 15f
        statusText.setTextColor(Color.WHITE)
        statusText.gravity = Gravity.CENTER
        panel.addView(statusText)

        modeButton = Button(this)
        modeButton.text = "🔥 MODO FREE FIRE"
        modeButton.textSize = 18f
        modeButton.setTextColor(Color.WHITE)
        modeButton.backgroundTintList =
            ColorStateList.valueOf(Color.rgb(210, 35, 50))

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            75
        )
        params.setMargins(0, 30, 0, 15)
        layout.addView(modeButton, params)

        modeButton.setOnClickListener {
            gaming = !gaming
            if (gaming) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                modeButton.text = "🎮 MODO GAMING ACTIVADO"
                statusText.text =
                    "Modo gaming activo. La señal sigue dependiendo de Claro."
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                modeButton.text = "🔥 MODO FREE FIRE"
                statusText.text = "Modo gaming desactivado"
            }
        }

        addText("DIAGNÓSTICO DE COBERTURA", 17f, Color.WHITE)
        addText(
            "Mide tu señal en distintos puntos para encontrar dónde tienes mejor cobertura.",
            14f, Color.LTGRAY
        )

        setContentView(layout)

        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE)
            == PackageManager.PERMISSION_GRANTED) {
            startSignalMonitor()
        } else {
            requestPermissions(
                arrayOf(Manifest.permission.READ_PHONE_STATE), 100
            )
        }
    }

    private fun startSignalMonitor() {
        try {
            signalListener = object : PhoneStateListener() {
                override fun onSignalStrengthsChanged(
                    signalStrength: SignalStrength
                ) {
                    super.onSignalStrengthsChanged(signalStrength)

                    val dbm = signalStrength.cellSignalStrengths
                        .map { it.dbm }
                        .filter { it < 0 }
                        .minOrNull()

                    runOnUiThread {
                        if (dbm != null) {
                            signalText.text = "$dbm dBm"
                            statusText.text = when {
                                dbm >= -85 -> "Excelente cobertura"
                                dbm >= -100 -> "Buena cobertura"
                                dbm >= -110 -> "Señal débil"
                                else -> "Señal muy débil"
                            }
                        } else {
                            signalText.text = "Midiendo..."
                            statusText.text = "Esperando datos de señal"
                        }
                    }
                }
            }

            telephony.listen(
                signalListener!!,
                PhoneStateListener.LISTEN_SIGNAL_STRENGTHS
            )
        } catch (e: SecurityException) {
            statusText.text = "Permiso de teléfono necesario"
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startSignalMonitor()
        } else {
            statusText.text = "Permite el acceso al teléfono para medir señal"
        }
    }
}
