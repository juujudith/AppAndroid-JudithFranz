package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class EscanerViewModel(
    private val fuente: FuenteCartas = CartasRepositorio
) : ViewModel() {

    private val _error = MutableLiveData<ErrorEscaner?>(null)
    private val _cartaEncontrada = MutableLiveData<CartaEscaneada?>()

    val error: LiveData<ErrorEscaner?> = _error

    val cartaEncontrada: LiveData<CartaEscaneada?> = _cartaEncontrada

    fun pegar(texto: String?): String? {
        val limpio = texto?.trim().orEmpty()
        if (limpio.isEmpty()) {
            _error.value = ErrorEscaner.PortapapelesVacio
            return null
        }
        return limpio
    }

    fun buscar(texto: String, guardarAutomaticamente: Boolean) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) {
            _error.value = ErrorEscaner.CampoVacio
            return
        }
        val carta = fuente.buscarPorCodigo(limpio)
        if (carta == null) {
            _error.value = ErrorEscaner.NoExiste(limpio)
            return
        }
        _error.value = null
        val marcar = guardarAutomaticamente && !carta.tengo
        val resultado = if (marcar) carta.conTengo(true) else carta
        if (marcar) fuente.modificar(carta.codigo, resultado)
        _cartaEncontrada.value = CartaEscaneada(resultado, marcar)
    }

    fun limpiarError() {
        if (_error.value != null) _error.value = null
    }

    fun cartaAbierta() {
        _cartaEncontrada.value = null
    }

    fun deshacer(borrada: CartaBorrada) {
        fuente.restaurar(borrada.carta, borrada.posicion)
    }
}

sealed class ErrorEscaner {
    object CampoVacio : ErrorEscaner()
    object PortapapelesVacio : ErrorEscaner()
    data class NoExiste(val codigo: String) : ErrorEscaner()
}

data class CartaEscaneada(val carta: Carta, val marcadaAhora: Boolean)
