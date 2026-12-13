package com.judith.judith_franz

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RepetidasViewModelTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val twilight = cartaDePrueba("ME3-001", "Twilight Sparkle").conCantidad(3)
    private val rarity = cartaDePrueba("ME3-002", "Rarity")
    private val pinkie = cartaDePrueba("ME3-003", "Pinkie Pie").conCantidad(2)

    private val fuente = FuenteCartasFalsa(twilight, rarity, pinkie)
    private val viewModel by lazy { RepetidasViewModel(fuente) }

    private fun codigos() = viewModel.repetidas.value!!.map { it.codigo }

    @Test
    fun alEmpezar_salen_solo_las_de_mas_de_una_copia() {
        assertEquals(listOf("ME3-001", "ME3-003"), codigos())
    }

    @Test
    fun sinRepetidas_da_lista_vacia() {
        val vacia = RepetidasViewModel(FuenteCartasFalsa(rarity))
        assertTrue(vacia.repetidas.value!!.isEmpty())
    }

    @Test
    fun refrescar_lee_cambios_de_otras_pantallas() {
        fuente.modificar("ME3-002", rarity.conCantidad(2))
        fuente.modificar("ME3-001", twilight.conCantidad(1))
        viewModel.refrescar()
        assertEquals(listOf("ME3-002", "ME3-003"), codigos())
    }

    @Test
    fun deshacer_devuelve_la_carta_a_su_sitio() {
        val posicion = fuente.eliminar("ME3-001")
        viewModel.refrescar()
        assertEquals(listOf("ME3-003"), codigos())
        viewModel.deshacer(CartaBorrada(twilight, posicion))
        assertEquals(listOf("ME3-001", "ME3-003"), codigos())
        assertEquals(listOf("ME3-001", "ME3-002", "ME3-003"), fuente.todas().map { it.codigo })
    }
}
