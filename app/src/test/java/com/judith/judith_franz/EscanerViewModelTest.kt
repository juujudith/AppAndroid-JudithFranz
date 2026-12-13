package com.judith.judith_franz

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EscanerViewModelTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val twilight = cartaDePrueba("MLPME03-SC-001", "Twilight Sparkle")
    private val rarity = cartaDePrueba("MLPME03-SC-002", "Rarity", tengo = false)
    private val pinkie = cartaDePrueba("MLPME03-R-010", "Pinkie Pie", tengo = false)

    private val fuente = FuenteCartasFalsa(twilight, rarity, pinkie)
    private val viewModel by lazy { EscanerViewModel(fuente) }

    @Test
    fun alEmpezar_no_hay_error_ni_carta() {
        assertNull(viewModel.error.value)
        assertNull(viewModel.cartaEncontrada.value)
    }

    @Test
    fun campoVacio_da_error() {
        viewModel.buscar("   ", guardarAutomaticamente = false)
        assertEquals(ErrorEscaner.CampoVacio, viewModel.error.value)
        assertNull(viewModel.cartaEncontrada.value)
    }

    @Test
    fun codigoQueNoExiste_da_error_con_el_codigo() {
        viewModel.buscar(" xyz ", guardarAutomaticamente = false)
        assertEquals(ErrorEscaner.NoExiste("xyz"), viewModel.error.value)
        assertNull(viewModel.cartaEncontrada.value)
    }

    @Test
    fun codigoExacto_sin_mayusculas_encuentra_la_carta() {
        viewModel.buscar("mlpme03-sc-001", guardarAutomaticamente = false)
        assertNull(viewModel.error.value)
        assertEquals(CartaEscaneada(twilight, false), viewModel.cartaEncontrada.value)
    }

    @Test
    fun trozoDeCodigo_unico_encuentra_la_carta() {
        viewModel.buscar("R-010", guardarAutomaticamente = false)
        assertEquals("MLPME03-R-010", viewModel.cartaEncontrada.value!!.carta.codigo)
    }

    @Test
    fun trozoDeCodigo_de_varias_cartas_no_encuentra_nada() {
        viewModel.buscar("SC-00", guardarAutomaticamente = false)
        assertEquals(ErrorEscaner.NoExiste("SC-00"), viewModel.error.value)
    }

    @Test
    fun encontrarla_quita_el_error_anterior() {
        viewModel.buscar("", guardarAutomaticamente = false)
        viewModel.buscar("MLPME03-SC-001", guardarAutomaticamente = false)
        assertNull(viewModel.error.value)
    }

    @Test
    fun sinGuardarAutomatico_no_cambia_la_coleccion() {
        viewModel.buscar("MLPME03-SC-002", guardarAutomaticamente = false)
        assertFalse(viewModel.cartaEncontrada.value!!.marcadaAhora)
        assertFalse(fuente.buscar("MLPME03-SC-002")!!.tengo)
    }

    @Test
    fun guardarAutomatico_marca_la_carta_que_falta() {
        viewModel.buscar("MLPME03-SC-002", guardarAutomaticamente = true)
        val encontrada = viewModel.cartaEncontrada.value!!
        assertTrue(encontrada.marcadaAhora)
        assertTrue(encontrada.carta.tengo)
        assertTrue(fuente.buscar("MLPME03-SC-002")!!.tengo)
        assertEquals(1, fuente.buscar("MLPME03-SC-002")!!.cantidad)
    }

    @Test
    fun guardarAutomatico_no_toca_la_que_ya_tengo() {
        viewModel.buscar("MLPME03-SC-001", guardarAutomaticamente = true)
        assertFalse(viewModel.cartaEncontrada.value!!.marcadaAhora)
        assertEquals(twilight, fuente.buscar("MLPME03-SC-001"))
    }

    @Test
    fun cartaAbierta_vuelve_a_null() {
        viewModel.buscar("MLPME03-SC-001", guardarAutomaticamente = false)
        viewModel.cartaAbierta()
        assertNull(viewModel.cartaEncontrada.value)
    }

    @Test
    fun pegarVacio_da_error_y_no_devuelve_texto() {
        assertNull(viewModel.pegar(null))
        assertEquals(ErrorEscaner.PortapapelesVacio, viewModel.error.value)
        assertNull(viewModel.pegar("   "))
    }

    @Test
    fun pegar_devuelve_el_texto_sin_espacios() {
        assertEquals("MLPME03-SC-001", viewModel.pegar("  MLPME03-SC-001\n"))
        assertNull(viewModel.error.value)
    }

    @Test
    fun limpiarError_quita_el_error() {
        viewModel.buscar("", guardarAutomaticamente = false)
        viewModel.limpiarError()
        assertNull(viewModel.error.value)
    }

    @Test
    fun deshacer_devuelve_la_carta_a_su_sitio() {
        val posicion = fuente.eliminar("MLPME03-SC-002")
        viewModel.deshacer(CartaBorrada(rarity, posicion))
        assertEquals(
            listOf("MLPME03-SC-001", "MLPME03-SC-002", "MLPME03-R-010"),
            fuente.todas().map { it.codigo }
        )
    }
}
