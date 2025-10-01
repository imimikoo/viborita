package com.example.viborita

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.viboritaa.R
import java.util.Random
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {
    var gameMode = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val pantalla = findViewById<RelativeLayout>(R.id.board)
        val borde = findViewById<RelativeLayout>(R.id.borde)
        val controles = findViewById<LinearLayout>(R.id.controles)
        val arriba = findViewById<Button>(R.id.arriba)
        val abajo = findViewById<Button>(R.id.abajo)
        val izquierda = findViewById<Button>(R.id.izquierda)
        val derecha = findViewById<Button>(R.id.derecha)
        val facil = findViewById<Button>(R.id.facil)
        val dificil = findViewById<Button>(R.id.dificil)
        val jugarOtravez = findViewById<Button>(R.id.jugar_again)
        val score = findViewById<Button>(R.id.score)
        val score2 = findViewById<Button>(R.id.score2)

        val comida = ImageView(this)
        val viborita = ImageView(this)
        val snakeParts = mutableListOf(viborita)

        val handler = Handler(Looper.getMainLooper())
        var delay = 70L
        var direccion = "derecha"
        var scorex = 0

        var viboritaX: Float = 0f
        var viboritaY: Float = 0f

        fun iniciarJuego() {
            pantalla.visibility = View.VISIBLE
            dificil.visibility = View.INVISIBLE
            facil.visibility = View.INVISIBLE
            jugarOtravez.visibility = View.GONE
            score.visibility = View.GONE
            score2.visibility = View.VISIBLE
            controles.visibility = View.VISIBLE

            score2.text = "Score: 0"
            delay = 50L
            scorex = 0
            direccion = "derecha"

            pantalla.removeAllViews()

            viborita.setImageResource(R.drawable.viborita)
            viborita.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            pantalla.addView(viborita)

            comida.setImageResource(R.drawable.comida)
            comida.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            pantalla.addView(comida)


            snakeParts.clear()
            snakeParts.add(viborita)

            val random = Random()

            pantalla.post {
                viboritaX = ((pantalla.width - viborita.width) / 2f)
                viboritaY = ((pantalla.height - viborita.height) / 2f)
                viborita.x = viboritaX
                viborita.y = viboritaY

                fun lugarComida() {
                    val maxX = (pantalla.width - comida.width).coerceAtLeast(1)
                    val maxY = (pantalla.height - comida.height).coerceAtLeast(1)
                    comida.x = random.nextInt(maxX).toFloat()
                    comida.y = random.nextInt(maxY).toFloat()
                }
                lugarComida()

                fun gameOver() {
                    borde.setBackgroundColor(ContextCompat.getColor(this, R.color.dark_pink))
                    jugarOtravez.visibility = View.VISIBLE
                    score.text = "Tu score es $scorex"
                    score.visibility = View.VISIBLE
                    score2.visibility = View.GONE
                    controles.visibility = View.GONE
                    direccion = "pausa"
                }

                fun recogerComida() {
                    val distanciaComida = (viborita.width / 2 + comida.width / 2).toFloat()
                    val dx = viborita.x - comida.x
                    val dy = viborita.y - comida.y
                    val distancia = sqrt(dx * dx + dy * dy)

                    if (distancia < distanciaComida) {
                        val nuevaViborita = ImageView(this).apply {
                            setImageResource(R.drawable.viborita)
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                        }

                        val cola = snakeParts.last()
                        nuevaViborita.x = cola.x
                        nuevaViborita.y = cola.y

                        pantalla.addView(nuevaViborita)
                        snakeParts.add(nuevaViborita)

                        lugarComida()
                        if (delay > 10L) delay -= 1L
                        scorex++
                        score2.text = "Score: $scorex"
                    }
                }

                fun chocarConCuerpo() {
                    val cabeza = snakeParts.first()
                    for (i in 1 until snakeParts.size) {
                        val parte = snakeParts[i]
                        val dx = cabeza.x - parte.x
                        val dy = cabeza.y - parte.y
                        val distancia = sqrt(dx * dx + dy * dy)
                        if (distancia < 5f) {
                            gameOver()
                            break
                        }
                    }
                }

                val runnable = object : Runnable {
                    override fun run() {
                        for (i in snakeParts.size - 1 downTo 1) {
                            val prev = snakeParts[i - 1]
                            snakeParts[i].x = prev.x
                            snakeParts[i].y = prev.y
                        }

                        when (direccion) {
                            "arriba" -> {
                                viboritaY -= 10f
                                if (viboritaY < 0f) {
                                    if (gameMode == "hard") {
                                        viboritaY = 0f
                                        gameOver()
                                    } else {
                                        viboritaY = (pantalla.height - viborita.height).toFloat()
                                    }
                                }
                                viborita.y = viboritaY
                            }
                            "abajo" -> {
                                val maxYpantalla = (pantalla.height - viborita.height).toFloat()
                                viboritaY += 10f
                                if (viboritaY > maxYpantalla) {
                                    if (gameMode == "hard") {
                                        viboritaY = maxYpantalla
                                        gameOver()
                                    } else {
                                        viboritaY = 0f
                                    }
                                }
                                viborita.y = viboritaY
                            }
                            "izquierda" -> {
                                viboritaX -= 10f
                                if (viboritaX < 0f) {
                                    if (gameMode == "hard") {
                                        viboritaX = 0f
                                        gameOver()
                                    } else {
                                        viboritaX = (pantalla.width - viborita.width).toFloat()
                                    }
                                }
                                viborita.x = viboritaX
                            }
                            "derecha" -> {
                                val maxXpantalla = (pantalla.width - viborita.width).toFloat()
                                viboritaX += 10f
                                if (viboritaX > maxXpantalla) {
                                    if (gameMode == "hard") {
                                        viboritaX = maxXpantalla
                                        gameOver()
                                    } else {
                                        viboritaX = 0f
                                    }
                                }
                                viborita.x = viboritaX
                            }
                            "pausa" -> {}
                        }
                        chocarConCuerpo()
                        recogerComida()
                        handler.postDelayed(this, delay)
                    }
                }
                handler.removeCallbacksAndMessages(null)
                handler.postDelayed(runnable, delay)

                arriba.setOnClickListener { if (direccion != "abajo") direccion = "arriba" }
                abajo.setOnClickListener { if (direccion != "arriba") direccion = "abajo" }
                izquierda.setOnClickListener { if (direccion != "derecha") direccion = "izquierda" }
                derecha.setOnClickListener { if (direccion != "izquierda") direccion = "derecha" }
                jugarOtravez.setOnClickListener { iniciarJuego() }
            }
        }

        facil.setOnClickListener {
            gameMode = "easy"
            iniciarJuego()
        }

        dificil.setOnClickListener {
            gameMode = "hard"
            iniciarJuego()
        }
    }
}
