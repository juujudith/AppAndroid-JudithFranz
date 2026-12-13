package com.judith.judith_franz

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditarCartaViewModelTest {

    // Hace que LiveData funcione en tests
    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val twilight = cartaDePrueba("ME3-001", "Twilight Sparkle")
    private val fuente = FuenteCartasFalsa(twilight, cartaDePrueba("ME3-002", "Rarity"))
    private val viewModel = EditarCartaViewModel(fuente)

    @Test
    fun camposVacios_dan_errores() {
        viewModel.iniciar(null, modoAnadir = true)
        viewModel.guardar("", " ", "", "abc", "", true)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorNombre.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorCodigo.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorRareza.value)
        assertEquals(R.string.error_cantidad_invalida, viewModel.errorCantidad.value)
        assertEquals(CampoCarta.NOMBRE, viewModel.primerCampoConError())
        assertNull(viewModel.cartaGuardada.value)
    }

    @Test
    fun anadir_guarda_con_codigo_en_mayusculas() {
        viewModel.iniciar(null, modoAnadir = true)
        viewModel.guardar(" Fluttershy ", "me3-004", "SR", "0", "Moon", true)
        val guardada = viewModel.cartaGuardada.value!!
        assertTrue(guardada.esNueva)
        assertEquals("ME3-004", guardada.carta.codigo)
        assertEquals(1, guardada.carta.cantidad)
        assertEquals(3, fuente.todas().size)
    }

    @Test
    fun anadirCodigoRepetido_da_error_en_codigo() {
        viewModel.iniciar(null, modoAnadir = true)
        viewModel.guardar("Otra", "ME3-001", "R", "1", "", true)
        assertEquals(R.string.error_codigo_repetido, viewModel.errorCodigo.value)
        assertEquals(CampoCarta.CODIGO, viewModel.primerCampoConError())
        assertNull(viewModel.cartaGuardada.value)
    }

    @Test
    fun modificar_cambia_la_carta_original() {
        viewModel.iniciar("ME3-001", modoAnadir = false)
        assertEquals(twilight, viewModel.cartaOriginal.value)
        viewModel.guardar("Twilight", "ME3-001", "SSR", "3", "Moon", true)
        assertEquals("ME3-001", viewModel.cartaGuardada.value!!.codigoOriginal)
        assertEquals(3, fuente.buscar("ME3-001")!!.cantidad)
    }

    @Test
    fun modificarAlCodigoDeOtra_da_error() {
        viewModel.iniciar("ME3-001", modoAnadir = false)
        viewModel.guardar("Twilight", "ME3-002", "SSR", "1", "", true)
        assertEquals(R.string.error_codigo_repetido, viewModel.errorCodigo.value)
    }

    @Test
    fun iniciarOtraVez_no_cambia_la_original() {
        viewModel.iniciar("ME3-001", modoAnadir = false)
        viewModel.iniciar(null, modoAnadir = true)
        assertEquals(twilight, viewModel.cartaOriginal.value)
    }

    @Test
    fun borrarError_solo_borra_su_campo() {
        viewModel.iniciar(null, modoAnadir = true)
        viewModel.guardar("", "", "R", "1", "", true)
        viewModel.borrarError(CampoCarta.NOMBRE)
        assertNull(viewModel.errorNombre.value)
        assertEquals(CampoCarta.CODIGO, viewModel.primerCampoConError())
    }

    @Test
    fun guardadoConsumido_vuelve_a_null() {
        viewModel.iniciar(null, modoAnadir = true)
        viewModel.guardar("Fluttershy", "ME3-004", "SR", "1", "", true)
        viewModel.guardadoConsumido()
        assertNull(viewModel.cartaGuardada.value)
    }
}
