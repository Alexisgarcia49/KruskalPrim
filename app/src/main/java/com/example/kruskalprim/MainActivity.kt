package com.example.kruskalprim

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Interfaz de la app: se escriben las aristas de una gráfica ponderada
 * (una por línea, con el formato "u v peso", vértices numerados desde 1)
 * y se calcula el árbol de expansión mínima con Kruskal o con Prim,
 * mostrando cada paso.
 */
class MainActivity : Activity() {

    private lateinit var entradaAristas: EditText
    private lateinit var entradaInicio: EditText
    private lateinit var vista: VistaGrafo
    private lateinit var resultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val raiz = LinearLayout(this)
        raiz.orientation = LinearLayout.VERTICAL
        val pad = dp(16)
        raiz.setPadding(pad, pad, pad, pad)

        raiz.addView(titulo("Árbol de expansión mínima"))
        raiz.addView(
            texto(
                "Escribe las aristas de la gráfica ponderada, una por línea, " +
                    "con el formato: u v peso (vértices numerados desde 1)."
            )
        )

        entradaAristas = areaTexto(
            "1 2 4\n" +
                "1 3 2\n" +
                "2 3 1\n" +
                "2 4 5\n" +
                "3 4 8\n" +
                "3 5 10\n" +
                "4 5 2\n" +
                "4 6 6\n" +
                "5 6 3"
        )
        raiz.addView(entradaAristas)

        val botonKruskal = Button(this)
        botonKruskal.text = "Ejecutar Kruskal"
        botonKruskal.setOnClickListener { ejecutarKruskal() }
        raiz.addView(botonKruskal)

        raiz.addView(texto("Vértice inicial para Prim:"))
        entradaInicio = EditText(this)
        entradaInicio.inputType = InputType.TYPE_CLASS_NUMBER
        entradaInicio.setText("1")
        raiz.addView(entradaInicio)

        val botonPrim = Button(this)
        botonPrim.text = "Ejecutar Prim"
        botonPrim.setOnClickListener { ejecutarPrim() }
        raiz.addView(botonPrim)

        vista = VistaGrafo(this)
        vista.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(380)
        )
        raiz.addView(vista)

        resultado = texto("")
        raiz.addView(resultado)

        val scroll = ScrollView(this)
        scroll.addView(raiz)
        setContentView(scroll)

        dibujarInicial()
    }

    /** Dibuja la gráfica del ejemplo al abrir la app, sin resaltar aristas. */
    private fun dibujarInicial() {
        val datos = leerAristas() ?: return
        vista.mostrar(datos.first, datos.second, emptyList())
    }

    private fun ejecutarKruskal() {
        val datos = leerAristas() ?: return
        val (n, aristas) = datos
        mostrar("Kruskal", n, aristas, kruskal(n, aristas))
    }

    private fun ejecutarPrim() {
        val datos = leerAristas() ?: return
        val (n, aristas) = datos
        val inicio = entradaInicio.text.toString().toIntOrNull()
        if (inicio == null || inicio < 1 || inicio > n) {
            Toast.makeText(
                this,
                "El vértice inicial debe estar entre 1 y $n.",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        mostrar("Prim", n, aristas, prim(n, aristas, inicio - 1))
    }

    private fun mostrar(nombre: String, n: Int, aristas: List<Arista>, res: ResultadoMST) {
        vista.mostrar(n, aristas, res.aristas)
        val sb = StringBuilder()
        sb.append("Algoritmo de $nombre\n\n")
        for (paso in res.pasos) {
            sb.append("• ").append(paso).append("\n")
        }
        sb.append("\nAristas elegidas:\n")
        for (a in res.aristas) {
            sb.append("• ").append(a).append("\n")
        }
        sb.append("\nPeso total: ${res.pesoTotal}\n")
        if (!res.esArbol) {
            sb.append(
                "\nNota: la gráfica no es conexa, así que no existe un árbol " +
                    "que abarque los $n vértices; lo obtenido es un bosque de " +
                    "expansión mínima.\n"
            )
        }
        resultado.text = sb.toString()
    }

    /**
     * Lee las aristas escritas y devuelve el número de vértices junto con la
     * lista de aristas (con índices desde 0). Devuelve null si hay un error.
     */
    private fun leerAristas(): Pair<Int, List<Arista>>? {
        val lineas = entradaAristas.text.toString().lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (lineas.isEmpty()) {
            Toast.makeText(this, "Escribe al menos una arista.", Toast.LENGTH_LONG).show()
            return null
        }
        val aristas = mutableListOf<Arista>()
        var n = 0
        for (linea in lineas) {
            val partes = linea.split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
            val numeros = partes.map { it.toIntOrNull() }
            if (partes.size != 3 || numeros.any { it == null }) {
                Toast.makeText(
                    this,
                    "Cada línea debe tener el formato: u v peso. Revisa: \"$linea\"",
                    Toast.LENGTH_LONG
                ).show()
                return null
            }
            val u = numeros[0]!!
            val v = numeros[1]!!
            val peso = numeros[2]!!
            if (u < 1 || v < 1 || u == v) {
                Toast.makeText(
                    this,
                    "Los vértices deben ser números desde 1 y u debe ser distinto de v. Revisa: \"$linea\"",
                    Toast.LENGTH_LONG
                ).show()
                return null
            }
            aristas.add(Arista(u - 1, v - 1, peso))
            n = maxOf(n, u, v)
        }
        return Pair(n, aristas)
    }

    // ---------- Ayudantes para construir la interfaz ----------

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    private fun titulo(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 22f
        tv.setPadding(0, 0, 0, dp(8))
        return tv
    }

    private fun texto(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 16f
        tv.setPadding(0, dp(8), 0, dp(4))
        return tv
    }

    private fun areaTexto(contenido: String): EditText {
        val et = EditText(this)
        et.setText(contenido)
        et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        et.minLines = 6
        et.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return et
    }
}
