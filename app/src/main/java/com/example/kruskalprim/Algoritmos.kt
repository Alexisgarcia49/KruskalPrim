package com.example.kruskalprim

import java.util.PriorityQueue

/** Arista no dirigida entre los vértices u y v (índices desde 0) con un peso. */
data class Arista(val u: Int, val v: Int, val peso: Int) {
    override fun toString(): String = "(${u + 1}, ${v + 1}) peso $peso"
}

/**
 * Resultado de buscar el árbol de expansión mínima.
 *
 * @param aristas aristas elegidas para el árbol (o bosque, si la gráfica no es conexa).
 * @param pesoTotal suma de los pesos de las aristas elegidas.
 * @param pasos descripción paso a paso del algoritmo.
 * @param esArbol true si se logró un árbol (n-1 aristas); false si la gráfica
 *                no es conexa y solo se obtuvo un bosque de expansión mínima.
 */
data class ResultadoMST(
    val aristas: List<Arista>,
    val pesoTotal: Int,
    val pasos: List<String>,
    val esArbol: Boolean
)

/**
 * Estructura Union-Find (conjuntos disjuntos) con compresión de caminos y
 * unión por rango. Kruskal la usa para saber si una arista forma un ciclo.
 */
class UnionFind(n: Int) {
    private val padre = IntArray(n) { it }
    private val rango = IntArray(n)

    fun encontrar(x: Int): Int {
        if (padre[x] != x) {
            padre[x] = encontrar(padre[x]) // compresión de caminos
        }
        return padre[x]
    }

    /**
     * Une los conjuntos de a y b.
     * Devuelve false si ya estaban en el mismo conjunto (se formaría un ciclo).
     */
    fun unir(a: Int, b: Int): Boolean {
        val ra = encontrar(a)
        val rb = encontrar(b)
        if (ra == rb) return false
        when {
            rango[ra] < rango[rb] -> padre[ra] = rb
            rango[ra] > rango[rb] -> padre[rb] = ra
            else -> {
                padre[rb] = ra
                rango[ra]++
            }
        }
        return true
    }
}

/**
 * Algoritmo de Kruskal: ordena las aristas por peso de menor a mayor y va
 * aceptando cada arista que no forme un ciclo, hasta tener n-1 aristas.
 */
fun kruskal(n: Int, aristas: List<Arista>): ResultadoMST {
    val ordenadas = aristas.sortedBy { it.peso }
    val uf = UnionFind(n)
    val elegidas = mutableListOf<Arista>()
    val pasos = mutableListOf<String>()
    pasos.add("Se ordenan las aristas por peso de menor a mayor y se revisan una por una:")

    for (a in ordenadas) {
        if (elegidas.size == n - 1) break
        if (uf.unir(a.u, a.v)) {
            elegidas.add(a)
            pasos.add("Se acepta la arista $a: une dos componentes distintas.")
        } else {
            pasos.add("Se rechaza la arista $a: formaría un ciclo.")
        }
    }

    return ResultadoMST(
        aristas = elegidas,
        pesoTotal = elegidas.sumOf { it.peso },
        pasos = pasos,
        esArbol = elegidas.size == n - 1
    )
}

/**
 * Algoritmo de Prim: se empieza en un vértice y en cada paso se agrega el
 * vértice de fuera del árbol que se conecta con la arista de menor peso.
 * Se usa una cola de prioridad para encontrar esa arista.
 */
fun prim(n: Int, aristas: List<Arista>, inicio: Int): ResultadoMST {
    // Lista de adyacencia: para cada vértice, las aristas que salen de él.
    val adyacentes = Array(n) { mutableListOf<Arista>() }
    for (a in aristas) {
        adyacentes[a.u].add(a)
        adyacentes[a.v].add(Arista(a.v, a.u, a.peso))
    }

    val enArbol = BooleanArray(n)
    val elegidas = mutableListOf<Arista>()
    val pasos = mutableListOf<String>()
    val cola = PriorityQueue<Arista>(compareBy { it.peso })

    enArbol[inicio] = true
    pasos.add("Se empieza en el vértice ${inicio + 1}.")
    cola.addAll(adyacentes[inicio])

    while (cola.isNotEmpty() && elegidas.size < n - 1) {
        val a = cola.poll() ?: break
        if (enArbol[a.v]) {
            pasos.add("Se descarta la arista $a: el vértice ${a.v + 1} ya está en el árbol.")
            continue
        }
        enArbol[a.v] = true
        elegidas.add(a)
        pasos.add(
            "Se agrega el vértice ${a.v + 1} con la arista $a, " +
                "la de menor peso que sale del árbol."
        )
        for (siguiente in adyacentes[a.v]) {
            if (!enArbol[siguiente.v]) {
                cola.add(siguiente)
            }
        }
    }

    return ResultadoMST(
        aristas = elegidas,
        pesoTotal = elegidas.sumOf { it.peso },
        pasos = pasos,
        esArbol = elegidas.size == n - 1
    )
}
