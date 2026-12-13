package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class RepetidasViewModel(
    private val fuente: FuenteCartas = CartasRepositorio
) : ViewModel() {

    private val _repetidas = MutableLiveData<List<Carta>>()

    val repetidas: LiveData<List<Carta>> = _repetidas

    init {
        refrescar()
    }

    fun refrescar() {
        _repetidas.value = fuente.repetidas()
    }

    fun deshacer(borrada: CartaBorrada) {
        fuente.restaurar(borrada.carta, borrada.posicion)
        refrescar()
    }
}
