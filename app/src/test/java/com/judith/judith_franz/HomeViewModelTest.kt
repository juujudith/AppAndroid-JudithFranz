package com.judith.judith_franz

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    // Hace que LiveData funcione en tests
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val twilight = cartaDePrueba("ME3-001", "Twilight Sparkle", rareza = "SSR")
    private val rarity = cartaDePrueba("ME3-002", "Rarity", rareza = "R", tengo = false)
    private val pinkie = cartaDePrueba("ME3-003", "Pinkie Pie", rareza = "SSR", tengo = false)

    private val fuente = FuenteCartasFalsa(twilight, rarity, pinkie)
    // lazy: el init del ViewModel ya cambia LiveData y la regla aún no está activa al crear los campos
    private val viewModel by lazy { HomeViewModel(fuente) }

    private fun codigos() = viewModel.cartas.value!!.map { it.codigo }

    @Test
    fun alEmpezar_salen_todas() {
        assertEquals(listOf("ME3-001", "ME3-002", "ME3-003"), codigos())
        assertEquals(FiltroHome(), viewModel.filtro.value)
    }

    @Test
    fun filtroTexto_busca_por_nombre() {
        viewModel.cambiarTexto("rari")
        assertEquals(listOf("ME3-002"), codigos())
        assertEquals("rari", viewModel.filtro.value!!.texto)
    }

    @Test
    fun filtroRareza_y_posesion_se_combinan() {
        viewModel.cambiarRareza("SSR")
        assertEquals(listOf("ME3-001", "ME3-003"), codigos())
        viewModel.cambiarPosesion(FiltroCartas.POSESION_FALTAN)
        assertEquals(listOf("ME3-003"), codigos())
    }

    @Test
    fun rarezaNull_quita_el_filtro() {
        viewModel.cambiarRareza("SSR")
        viewModel.cambiarRareza(null)
        assertEquals(3, codigos().size)
    }

    @Test
    fun filtroSinResultados_da_lista_vacia() {
        viewModel.cambiarTexto("Applejack")
        assertTrue(viewModel.cartas.value!!.isEmpty())
    }

    @Test
    fun eliminar_quita_la_carta_y_avisa() {
        assertTrue(viewModel.eliminar(rarity))
        assertEquals(listOf("ME3-001", "ME3-003"), codigos())
        assertEquals(CartaBorrada(rarity, 1), viewModel.cartaEliminada.value)
    }

    @Test
    fun eliminar_respeta_el_filtro() {
        viewModel.cambiarRareza("SSR")
        viewModel.eliminar(twilight)
        assertEquals(listOf("ME3-003"), codigos())
    }

    @Test
    fun eliminarCartaQueNoExiste_no_avisa() {
        assertFalse(viewModel.eliminar(cartaDePrueba("X-999", "Nadie")))
        assertNull(viewModel.cartaEliminada.value)
        assertEquals(3, codigos().size)
    }

    @Test
    fun avisoMostrado_vuelve_a_null() {
        viewModel.eliminar(rarity)
        viewModel.avisoMostrado()
        assertNull(viewModel.cartaEliminada.value)
    }

    @Test
    fun deshacer_devuelve_la_carta_a_su_sitio() {
        viewModel.eliminar(rarity)
        val borrada = viewModel.cartaEliminada.value!!
        viewModel.deshacer(borrada)
        assertEquals(listOf("ME3-001", "ME3-002", "ME3-003"), codigos())
    }

    @Test
    fun avisarBorrado_de_otra_pantalla() {
        val borrada = CartaBorrada(pinkie, 2)
        fuente.eliminar(pinkie.codigo)
        viewModel.refrescar()
        viewModel.avisarBorrado(borrada)
        assertEquals(borrada, viewModel.cartaEliminada.value)
        assertEquals(listOf("ME3-001", "ME3-002"), codigos())
    }

    @Test
    fun refrescar_lee_cambios_de_otras_pantallas() {
        fuente.anadir(cartaDePrueba("ME3-004", "Fluttershy"))
        viewModel.refrescar()
        assertEquals(4, codigos().size)
    }
}
