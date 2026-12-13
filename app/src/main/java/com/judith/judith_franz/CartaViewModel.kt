package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CartaViewModel(
    private val fuente: FuenteCartas = CartasRepositorio
) : ViewModel() {

    private var codigo: String? = null
    private val _carta = MutableLiveData<Carta?>()
    private val _cartaEliminada = MutableLiveData<CartaBorrada?>()

    val carta: LiveData<Carta?> = _carta

    val cartaEliminada: LiveData<CartaBorrada?> = _cartaEliminada

    fun cargar(codigoRecibido: String) {
        if (codigo == null) codigo = codigoRecibido
        refrescar()
    }

    fun cambiarCodigo(nuevo: String) {
        codigo = nuevo
        refrescar()
    }

    fun refrescar() {
        _carta.value = codigo?.let { fuente.buscar(it) }
    }

    fun sumar(): Boolean = actualizar { it.conCantidad(it.cantidad + 1) }

    fun restar(): Boolean = actualizar { it.conCantidad(it.cantidad - 1) }

    fun cambiarTengo(tengo: Boolean): Boolean = actualizar { it.conTengo(tengo) }

    fun eliminar() {
        val actual = codigo?.let { fuente.buscar(it) } ?: return
        val posicion = fuente.eliminar(actual.codigo)
        if (posicion == -1) return
        _cartaEliminada.value = CartaBorrada(actual, posicion)
    }

    fun borradoConsumido() {
        _cartaEliminada.value = null
    }

    private fun actualizar(cambio: (Carta) -> Carta): Boolean {
        val actual = codigo?.let { fuente.buscar(it) } ?: return false
        val guardado = fuente.modificar(actual.codigo, cambio(actual))
        refrescar()
        return guardado
    }
}
