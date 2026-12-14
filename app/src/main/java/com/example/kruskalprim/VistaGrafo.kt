package com.example.kruskalprim

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Dibuja la gráfica ponderada con los vértices colocados en círculo.
 * Las aristas del árbol de expansión mínima se resaltan en azul y gruesas;
 * el resto se dibuja en gris. Cada arista lleva su peso en el punto medio.
 */
class VistaGrafo(context: Context) : View(context) {

    private var n: Int = 0
    private var aristas: List<Arista> = emptyList()
    private var elegidas: Set<Pair<Int, Int>> = emptySet()

    fun mostrar(n: Int, aristas: List<Arista>, elegidas: List<Arista>) {
        this.n = n
        this.aristas = aristas
        // Se guardan sin importar el orden de los extremos, porque Prim
        // puede devolver una arista como (v, u) en vez de (u, v).
        this.elegidas = elegidas
            .map { Pair(minOf(it.u, it.v), maxOf(it.u, it.v)) }
            .toSet()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (n == 0) return
        val densidad = resources.displayMetrics.density
        val radioNodo = 20f * densidad
        val centroX = width / 2f
        val centroY = height / 2f
        val radioCirculo = min(width, height) / 2f - radioNodo - 12f * densidad

        fun posicion(v: Int): Pair<Float, Float> {
            if (n == 1) return Pair(centroX, centroY)
            val angulo = 2.0 * Math.PI * v / n - Math.PI / 2.0
            return Pair(
                centroX + (radioCirculo * cos(angulo)).toFloat(),
                centroY + (radioCirculo * sin(angulo)).toFloat()
            )
        }

        val pinturaArista = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(189, 189, 189)
            strokeWidth = 2f * densidad
        }
        val pinturaElegida = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 136, 229)
            strokeWidth = 5f * densidad
        }
        val pinturaPeso = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 14f * densidad
            textAlign = Paint.Align.CENTER
        }
        val pinturaFondoPeso = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        val pinturaNodo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        val pinturaBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(66, 66, 66)
            style = Paint.Style.STROKE
            strokeWidth = 2f * densidad
        }
        val pinturaNumero = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 16f * densidad
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        // Primero las aristas no elegidas y encima las del árbol.
        for (soloElegidas in listOf(false, true)) {
            for (a in aristas) {
                val esElegida = Pair(minOf(a.u, a.v), maxOf(a.u, a.v)) in elegidas
                if (esElegida != soloElegidas) continue
                val (x1, y1) = posicion(a.u)
                val (x2, y2) = posicion(a.v)
                canvas.drawLine(
                    x1, y1, x2, y2,
                    if (esElegida) pinturaElegida else pinturaArista
                )
                // Peso en el punto medio, con fondo blanco para que se lea.
                val mx = (x1 + x2) / 2f
                val my = (y1 + y2) / 2f
                val textoPeso = a.peso.toString()
                val anchoTexto = pinturaPeso.measureText(textoPeso)
                canvas.drawRect(
                    mx - anchoTexto / 2f - 3f * densidad,
                    my - 11f * densidad,
                    mx + anchoTexto / 2f + 3f * densidad,
                    my + 4f * densidad,
                    pinturaFondoPeso
                )
                canvas.drawText(textoPeso, mx, my + 4f * densidad, pinturaPeso)
            }
        }

        for (v in 0 until n) {
            val (x, y) = posicion(v)
            canvas.drawCircle(x, y, radioNodo, pinturaNodo)
            canvas.drawCircle(x, y, radioNodo, pinturaBorde)
            canvas.drawText("${v + 1}", x, y + 6f * densidad, pinturaNumero)
        }
    }
}
