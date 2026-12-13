package com.judith.judith_franz

interface FuenteCartas {
    fun todas(): List<Carta>
    fun buscar(codigo: String): Carta?
    fun anadir(carta: Carta): Boolean
    fun modificar(codigoOriginal: String, carta: Carta): Boolean
    fun eliminar(codigo: String): Int
    fun restaurar(carta: Carta, posicion: Int)

    fun repetidas(): List<Carta> = todas().filter { it.cantidad > 1 }

    fun buscarPorCodigo(texto: String): Carta? {
        val limpio = texto.trim()
        if (limpio.isEmpty()) return null
        val cartas = todas()
        cartas.find { it.codigo.equals(limpio, ignoreCase = true) }?.let { return it }
        return cartas.filter { it.codigo.contains(limpio, ignoreCase = true) }.singleOrNull()
    }
}
