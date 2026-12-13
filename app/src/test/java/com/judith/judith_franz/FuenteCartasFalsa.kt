package com.judith.judith_franz

// Colección en memoria para probar los ViewModel sin SharedPreferences ni emulador
class FuenteCartasFalsa(vararg iniciales: Carta) : FuenteCartas {

    val cartas = iniciales.toMutableList()

    override fun todas(): List<Carta> = cartas.toList()

    override fun buscar(codigo: String): Carta? = cartas.find { it.codigo == codigo }

    override fun anadir(carta: Carta): Boolean {
        if (buscar(carta.codigo) != null) return false
        cartas.add(carta)
        return true
    }

    override fun modificar(codigoOriginal: String, carta: Carta): Boolean {
        val posicion = cartas.indexOfFirst { it.codigo == codigoOriginal }
        if (posicion == -1) return false
        if (cartas.any { it.codigo == carta.codigo && it.codigo != codigoOriginal }) return false
        cartas[posicion] = carta
        return true
    }

    override fun eliminar(codigo: String): Int {
        val posicion = cartas.indexOfFirst { it.codigo == codigo }
        if (posicion != -1) cartas.removeAt(posicion)
        return posicion
    }

    override fun restaurar(carta: Carta, posicion: Int) {
        if (buscar(carta.codigo) != null) return
        cartas.add(posicion.coerceIn(0, cartas.size), carta)
    }
}

fun cartaDePrueba(codigo: String, nombre: String, rareza: String = "R", tengo: Boolean = true) =
    Carta(codigo, nombre, rareza, "Moon Edition Series 3", tengo, if (tengo) 1 else 0)
