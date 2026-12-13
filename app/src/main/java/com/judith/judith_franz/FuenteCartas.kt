package com.judith.judith_franz

interface FuenteCartas {
    fun todas(): List<Carta>
    fun buscar(codigo: String): Carta?
    fun anadir(carta: Carta): Boolean
    fun modificar(codigoOriginal: String, carta: Carta): Boolean
    fun eliminar(codigo: String): Int
    fun restaurar(carta: Carta, posicion: Int)
}
