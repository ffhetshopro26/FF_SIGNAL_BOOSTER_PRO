package com.musicplayer.`as`

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.Manifest
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.MediaItem
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import java.net.HttpURLConnection

data class Track(
    val title: String,
    val artist: String,
    val url: String,
    val license: String,
    val attribution: String
)

class MainActivity : Activity() {

    private val morado = Color.rgb(150, 70, 255)
    private val azul = Color.rgb(30, 180, 255)
    private val fondo = Color.rgb(12, 10, 24)

    private lateinit var lista: LinearLayout
    private lateinit var buscador: EditText
    private lateinit var estado: TextView
    private lateinit var player: ExoPlayer

    private var descargaPendiente: Track? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        player = ExoPlayer.Builder(this).build()

        val principal = LinearLayout(this)
        principal.orientation = LinearLayout.VERTICAL
        principal.setPadding(20, 25, 20, 20)
        principal.setBackgroundColor(fondo)

        val titulo = TextView(this)
        titulo.text = "MUSIC PLAYER A&S"
        titulo.textSize = 27f
        titulo.setTextColor(Color.WHITE)
        titulo.typeface = Typeface.DEFAULT_BOLD
        titulo.gravity = Gravity.CENTER
        principal.addView(titulo)

        val subtitulo = TextView(this)
        subtitulo.text = "BUSCA, ESCUCHA Y DESCARGA 🎧"
        subtitulo.textSize = 13f
        subtitulo.setTextColor(azul)
        subtitulo.gravity = Gravity.CENTER
        principal.addView(subtitulo)

        buscador = EditText(this)
        buscador.hint = "Escribe una canción o artista..."
        buscador.setSingleLine(true)
        buscador.setTextColor(Color.WHITE)
        buscador.setHintTextColor(Color.LTGRAY)
        buscador.setPadding(18, 10, 18, 10)
        buscador.background = fondoRedondeado(morado)

        val margen = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 55
        )
        margen.setMargins(0, 25, 0, 10)
        principal.addView(buscador, margen)

        val botonBuscar = Button(this)
        botonBuscar.text = "🔎 BUSCAR MÚSICA"
        botonBuscar.setTextColor(Color.WHITE)
        botonBuscar.setBackgroundColor(morado)
        principal.addView(botonBuscar)

        val botonDescargas = Button(this)
        botonDescargas.text = "♫ MIS DESCARGAS"
        botonDescargas.setTextColor(Color.WHITE)
        botonDescargas.setBackgroundColor(azul)
        principal.addView(botonDescargas)

        estado = TextView(this)
        estado.text = "Busca música gratuita en Internet"
        estado.setTextColor(Color.WHITE)
        estado.gravity = Gravity.CENTER
        estado.setPadding(0, 15, 0, 15)
        principal.addView(estado)

        val scroll = ScrollView(this)
        lista = LinearLayout(this)
        lista.orientation = LinearLayout.VERTICAL
        scroll.addView(lista)

        principal.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )

        setContentView(principal)

        botonBuscar.setOnClickListener {
            val texto = buscador.text.toString().trim()
            if (texto.isNotEmpty()) buscarMusica(texto)
            else Toast.makeText(this, "Escribe una canción", Toast.LENGTH_SHORT).show()
        }

        botonDescargas.setOnClickListener {
            try {
                startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
            } catch (e: Exception) {
                Toast.makeText(this, "Abre la carpeta Música del teléfono", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun buscarMusica(query: String) {
        estado.text = "Buscando canciones..."
        lista.removeAllViews()

        Thread {
            try {
                val consulta = URLEncoder.encode(query, "UTF-8")
                val direccion =
                    "https://api.openverse.org/v1/audio/?q=$consulta&license_type=all-cc&extension=mp3&page_size=20"

                val conexion = URL(direccion).openConnection() as HttpURLConnection
                conexion.connectTimeout = 15000
                conexion.readTimeout = 15000
                conexion.setRequestProperty("User-Agent", "MusicPlayerAS/1.0")

                val respuesta = conexion.inputStream.bufferedReader().use { it.readText() }
                conexion.disconnect()

                val resultados = JSONObject(respuesta).getJSONArray("results")
                val canciones = mutableListOf<Track>()

                for (i in 0 until resultados.length()) {
                    val item = resultados.getJSONObject(i)
                    val audio = item.optString("url")
                    val tipo = item.optString("filetype")

                    if (audio.startsWith("https://") && tipo == "mp3") {
                        canciones.add(
                            Track(
                                item.optString("title", "Sin título"),
                                item.optString("creator", "Artista desconocido"),
                                audio,
                                item.optString("license", "Consultar licencia"),
                                item.optString("attribution", "")
                            )
                        )
                    }
                }

                runOnUiThread {
                    estado.text = "${canciones.size} resultados encontrados"

                    if (canciones.isEmpty()) {
                        estado.text = "No encontramos canciones. Prueba otra búsqueda."
                    }

                    canciones.forEach { agregarCancion(it) }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    estado.text = "Error de conexión. Intenta nuevamente."
                }
            }
        }.start()
    }

    private fun agregarCancion(track: Track) {
        val tarjeta = LinearLayout(this)
        tarjeta.orientation = LinearLayout.VERTICAL
        tarjeta.setPadding(15, 15, 15, 15)
        tarjeta.background = fondoRedondeado(azul)

        val nombre = TextView(this)
        nombre.text = "🎵 ${track.title}"
        nombre.textSize = 17f
        nombre.typeface = Typeface.DEFAULT_BOLD
        nombre.setTextColor(Color.WHITE)
        tarjeta.addView(nombre)

        val artista = TextView(this)
        artista.text = "Artista: ${track.artist}"
        artista.setTextColor(azul)
        tarjeta.addView(artista)

        val licencia = TextView(this)
        licencia.text = "Licencia: ${track.license.uppercase()}"
        licencia.textSize = 12f
        licencia.setTextColor(Color.LTGRAY)
        tarjeta.addView(licencia)

        val botones = LinearLayout(this)
        botones.orientation = LinearLayout.HORIZONTAL

        val reproducir = Button(this)
        reproducir.text = "▶ ESCUCHAR"
        reproducir.setTextColor(Color.WHITE)
        reproducir.setBackgroundColor(morado)
        botones.addView(
            reproducir,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val descargar = Button(this)
        descargar.text = "⬇ DESCARGAR"
        descargar.setTextColor(Color.WHITE)
        descargar.setBackgroundColor(azul)
        botones.addView(
            descargar,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        tarjeta.addView(botones)

        reproducir.setOnClickListener {
            try {
                player.setMediaItem(MediaItem.fromUri(track.url))
                player.prepare()
                player.play()
                estado.text = "Reproduciendo: ${track.title}"
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo reproducir", Toast.LENGTH_SHORT).show()
            }
        }

        descargar.setOnClickListener {
            if (Build.VERSION.SDK_INT <= 28 &&
                checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                descargaPendiente = track
                requestPermissions(
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 101
                )
            } else {
                descargarCancion(track)
            }
        }

        tarjeta.setOnLongClickListener {
            if (track.attribution.isNotEmpty()) {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Información de licencia")
                    .setMessage(track.attribution)
                    .setPositiveButton("Cerrar", null)
                    .show()
            }
            true
        }

        val parametros = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        parametros.setMargins(0, 0, 0, 15)
        lista.addView(tarjeta, parametros)
    }

    private fun descargarCancion(track: Track) {
        try {
            val nombre = track.title
                .replace(Regex("[^a-zA-Z0-9 _-]"), "")
                .take(60)
                .ifBlank { "cancion" } + ".mp3"

            val solicitud = DownloadManager.Request(Uri.parse(track.url))
                .setTitle(track.title)
                .setDescription("Descargando música - ${track.artist}")
                .setMimeType("audio/mpeg")
                .setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                )
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_MUSIC, nombre
                )

            val gestor = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            gestor.enqueue(solicitud)

            Toast.makeText(
                this, "Descarga iniciada: $nombre", Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            Toast.makeText(this, "No se pudo iniciar la descarga", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            descargaPendiente?.let { descargarCancion(it) }
        } else if (requestCode == 101) {
            Toast.makeText(this, "Permiso necesario para guardar música", Toast.LENGTH_LONG).show()
        }

        descargaPendiente = null
    }

    private fun fondoRedondeado(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.rgb(27, 22, 48))
            setStroke(2, color)
            cornerRadius = 22f
        }
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}
