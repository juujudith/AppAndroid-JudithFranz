package com.judith.judith_franz

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private val viewModel = RegisterViewModel()

    @Test
    fun camposVacios_dan_error_obligatorio() {
        viewModel.registrar("", "", "", "")
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorNombre.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorEmail.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorPassword.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorConfirmar.value)
        assertFalse(viewModel.registroCorrecto.value!!)
    }

    @Test
    fun passwordCorta_da_error() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123", "123")
        assertEquals(R.string.error_password_corta, viewModel.errorPassword.value)
        assertFalse(viewModel.registroCorrecto.value!!)
    }

    @Test
    fun passwordsDistintas_dan_error() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123456", "654321")
        assertEquals(R.string.error_password_distinta, viewModel.errorConfirmar.value)
        assertFalse(viewModel.registroCorrecto.value!!)
    }

    @Test
    fun datosCorrectos_registro_correcto() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123456", "123456")
        assertNull(viewModel.errorNombre.value)
        assertNull(viewModel.errorEmail.value)
        assertNull(viewModel.errorPassword.value)
        assertNull(viewModel.errorConfirmar.value)
        assertTrue(viewModel.registroCorrecto.value!!)
    }

    @Test
    fun registroConsumido_vuelve_a_false() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123456", "123456")
        viewModel.registroConsumido()
        assertFalse(viewModel.registroCorrecto.value!!)
    }

    @Test
    fun borrarErrorNombre_solo_borra_nombre() {
        viewModel.registrar("", "", "", "")
        viewModel.borrarErrorNombre()
        assertNull(viewModel.errorNombre.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorEmail.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorPassword.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorConfirmar.value)
    }

    @Test
    fun borrarErrorEmail_solo_borra_email() {
        viewModel.registrar("", "", "", "")
        viewModel.borrarErrorEmail()
        assertNull(viewModel.errorEmail.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorNombre.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorPassword.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorConfirmar.value)
    }

    @Test
    fun borrarErrorPassword_solo_borra_password() {
        viewModel.registrar("", "", "", "")
        viewModel.borrarErrorPassword()
        assertNull(viewModel.errorPassword.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorNombre.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorEmail.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorConfirmar.value)
    }

    @Test
    fun borrarErrorConfirmar_solo_borra_confirmar() {
        viewModel.registrar("", "", "", "")
        viewModel.borrarErrorConfirmar()
        assertNull(viewModel.errorConfirmar.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorNombre.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorEmail.value)
        assertEquals(R.string.error_campo_obligatorio, viewModel.errorPassword.value)
    }

    @Test
    fun primerCampoConError_camposVacios_es_nombre() {
        viewModel.registrar("", "", "", "")
        assertEquals(CampoRegistro.NOMBRE, viewModel.primerCampoConError())
    }

    @Test
    fun primerCampoConError_emailInvalido_es_email() {
        viewModel.registrar("Franz", "franz.correo.com", "123456", "123456")
        assertEquals(CampoRegistro.EMAIL, viewModel.primerCampoConError())
    }

    @Test
    fun primerCampoConError_passwordCorta_es_password() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123", "123")
        assertEquals(CampoRegistro.PASSWORD, viewModel.primerCampoConError())
    }

    @Test
    fun primerCampoConError_passwordsDistintas_es_confirmar() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123456", "654321")
        assertEquals(CampoRegistro.CONFIRMAR, viewModel.primerCampoConError())
    }

    @Test
    fun primerCampoConError_sinErrores_es_null() {
        viewModel.registrar("Franz", "franz@iticbcn.cat", "123456", "123456")
        assertNull(viewModel.primerCampoConError())
    }
}
