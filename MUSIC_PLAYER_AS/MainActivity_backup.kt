package com.musicplayer.as

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import android.graphics.drawable.GradientDrawable

class MainActivity : Activity() {

    private val fondo = Color.rgb(12, 10, 24)
    private val morado = Color.rgb(150, 70, 255)
    private val azul = Color.rgb(30, 180, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER_HORIZONTAL
        layout.setPadding(24, 35, 24, 20)
        layout.setBackgroundColor(fondo)

        val titulo = TextView(this)
        titulo.text = "MUSIC PLAYER A&S"
        titulo.textSize = 27f
        titulo.setTextColor(Color.WHITE)
        titulo.typeface = Typeface.DEFAULT_BOLD
        titulo.gravity = Gravity.CENTER
        layout.addView(titulo)

        val subtitulo = TextView(this)
        subtitulo.text = "TU MÚSICA, TU ESTILO 🎧"
        subtitulo.textSize = 13f
        subtitulo.setTextColor(azul)
        subtitulo.gravity = Gravity.CENTER
        layout.addView(subtitulo)

        val buscador = EditText(this)
        buscador.hint = "Buscar canciones..."
        buscador.setHintTextColor(Color.LTGRAY)
        buscador.setTextColor(Color.WHITE)
        buscador.textSize = 16f
        buscador.setSingleLine(true)
        buscador.background = fondoRedondeado(morado)
        buscador.setPadding(20, 15, 20, 15)

        val margen = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 55
        )
        margen.setMargins(0, 35, 0, 20)
        layout.addView(buscador, margen)

        val portada = TextView(this)
        portada.text = "🎧\n\nMUSIC PLAYER\nA&S\n\n♫  ♬  ♫"
        portada.textSize = 28f
        portada.gravity = Gravity.CENTER
        portada.setTextColor(Color.WHITE)
        portada.typeface = Typeface.DEFAULT_BOLD
        portada.background = fondoRedondeado(azul)

        val portadaParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 230
        )
        layout.addView(portada, portadaParams)

        val estado = TextView(this)
        estado.text = "Bienvenido a tu reproductor"
        estado.textSize = 16f
        estado.setTextColor(Color.WHITE)
        estado.gravity = Gravity.CENTER
        estado.setPadding(0, 25, 0, 15)
        layout.addView(estado)

        val boton = Button(this)
        boton.text = "♫  MIS DESCARGAS"
        boton.setTextColor(Color.WHITE)
        boton.setBackgroundColor(morado)
        layout.addView(boton)

        val info = TextView(this)
        info.text = "Tu biblioteca musical te espera"
        info.setTextColor(Color.LTGRAY)
        info.gravity = Gravity.CENTER
        info.setPadding(0, 25, 0, 0)
        layout.addView(info)

        setContentView(layout)
    }

    private fun fondoRedondeado(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.rgb(27, 22, 48))
            setStroke(2, color)
            cornerRadius = 25f
        }
    }
}
