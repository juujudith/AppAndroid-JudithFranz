package com.judith.judith_franz

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CartaViewModelTest {

    // Hace que LiveData funcione en tests
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val rarity = cartaDePrueba("ME3-002", "Rarity", tengo = false)
    private val fuente = FuenteCartasFalsa(cartaDePrueba("ME3-001", "Twilight Sparkle"), rarity)
    // lazy: cargar() cambia LiveData y la regla aún no está activa al crear los campos
    private val viewModel by lazy { CartaViewModel(fuente).apply { cargar("ME3-002") } }

    @Test
    fun cargar_muestra_la_carta() {
        assertEquals(rarity, viewModel.carta.value)
    }

    @Test
    fun cargarOtraVez_no_cambia_el_codigo() {
        viewModel.cargar("ME3-001")
        assertEquals("ME3-002", viewModel.carta.value!!.codigo)
    }

    @Test
    fun sumar_y_restar_cambian_cantidad_y_tengo() {
        assertTrue(viewModel.sumar())
        assertEquals(1, viewModel.carta.value!!.cantidad)
        assertTrue(viewModel.carta.value!!.tengo)
        viewModel.restar()
        assertFalse(viewModel.carta.value!!.tengo)
    }

    @Test
    fun cambiarTengo_guarda_en_la_coleccion() {
        viewModel.cambiarTengo(true)
        assertTrue(fuente.buscar("ME3-002")!!.tengo)
    }

    @Test
    fun eliminar_avisa_con_la_posicion() {
        viewModel.eliminar()
        assertEquals(CartaBorrada(rarity, 1), viewModel.cartaEliminada.value)
        assertNull(fuente.buscar("ME3-002"))
        viewModel.borradoConsumido()
        assertNull(viewModel.cartaEliminada.value)
    }

    @Test
    fun cartaBorradaFuera_da_null() {
        fuente.eliminar("ME3-002")
        viewModel.refrescar()
        assertNull(viewModel.carta.value)
    }

    @Test
    fun cambiarCodigo_tras_editar() {
        fuente.modificar("ME3-002", rarity.copy(codigo = "ME3-020"))
        viewModel.cambiarCodigo("ME3-020")
        assertEquals("ME3-020", viewModel.carta.value!!.codigo)
    }
}
