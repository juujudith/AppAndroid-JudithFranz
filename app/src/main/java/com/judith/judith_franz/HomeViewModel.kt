package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HomeViewModel(
    private val fuente: FuenteCartas = CartasRepositorio
) : ViewModel() {

    private val _filtro = MutableLiveData(FiltroHome())
    private val _cartas = MutableLiveData<List<Carta>>()
    private val _cartaEliminada = MutableLiveData<CartaBorrada?>()

    val filtro: LiveData<FiltroHome> = _filtro
    val cartas: LiveData<List<Carta>> = _cartas
    val cartaEliminada: LiveData<CartaBorrada?> = _cartaEliminada

    init {
        refrescar()
    }

    fun cambiarTexto(texto: String) = cambiarFiltro { it.copy(texto = texto) }

    fun cambiarRareza(rareza: String?) = cambiarFiltro { it.copy(rareza = rareza) }

    fun cambiarPosesion(posesion: Int) = cambiarFiltro { it.copy(posesion = posesion) }

    fun refrescar() {
        val f = _filtro.value ?: FiltroHome()
        _cartas.value = FiltroCartas.filtrar(fuente.todas(), f.texto, f.rareza, f.posesion)
    }

    fun eliminar(carta: Carta): Boolean {
        val posicion = fuente.eliminar(carta.codigo)
        refrescar()
        if (posicion == -1) return false
        _cartaEliminada.value = CartaBorrada(carta, posicion)
        return true
    }

    fun avisarBorrado(borrada: CartaBorrada) {
        _cartaEliminada.value = borrada
    }

    fun avisoMostrado() {
        _cartaEliminada.value = null
    }

    fun deshacer(borrada: CartaBorrada) {
        fuente.restaurar(borrada.carta, borrada.posicion)
        refrescar()
    }

    private fun cambiarFiltro(cambio: (FiltroHome) -> FiltroHome) {
        val actual = _filtro.value ?: FiltroHome()
        val nuevo = cambio(actual)
        if (nuevo != actual) _filtro.value = nuevo
        refrescar()
    }
}

data class FiltroHome(
    val texto: String = "",
    val rareza: String? = null,
    val posesion: Int = FiltroCartas.POSESION_TODAS
)
