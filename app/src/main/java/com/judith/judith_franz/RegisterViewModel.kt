package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel del registro. Valida nombre, email, contraseña y confirmación y avisa a la
 * pantalla con LiveData. Sobrevive a los giros de pantalla, así que los errores no se pierden.
 */
class RegisterViewModel : ViewModel() {

    private val _errorNombre = MutableLiveData<Int?>()
    private val _errorEmail = MutableLiveData<Int?>()
    private val _errorPassword = MutableLiveData<Int?>()
    private val _errorConfirmar = MutableLiveData<Int?>()
    private val _registroCorrecto = MutableLiveData(false)

    // Versiones públicas de solo lectura: la pantalla las observa pero no las cambia

    /** Id del texto de error (en strings.xml) del nombre, o null si está bien. */
    val errorNombre: LiveData<Int?> = _errorNombre

    /** Id del texto de error del email, o null si está bien. */
    val errorEmail: LiveData<Int?> = _errorEmail

    /** Id del texto de error de la contraseña, o null si está bien. */
    val errorPassword: LiveData<Int?> = _errorPassword

    /** Id del texto de error de la confirmación, o null si está bien. */
    val errorConfirmar: LiveData<Int?> = _errorConfirmar

    /** true cuando todos los campos están bien. La pantalla termina y llama a [registroConsumido]. */
    val registroCorrecto: LiveData<Boolean> = _registroCorrecto

    /** Comprueba los 4 campos y guarda el resultado en los LiveData. */
    fun registrar(nombre: String, email: String, password: String, confirmar: String) {
        _errorNombre.value = if (nombre.isEmpty()) R.string.error_campo_obligatorio else null
        _errorEmail.value = when {
            email.isEmpty() -> R.string.error_campo_obligatorio
            !esEmailValido(email) -> R.string.error_email_invalido
            else -> null
        }
        _errorPassword.value = when {
            password.isEmpty() -> R.string.error_campo_obligatorio
            password.length < 6 -> R.string.error_password_corta
            else -> null
        }
        _errorConfirmar.value = when {
            confirmar.isEmpty() -> R.string.error_campo_obligatorio
            confirmar != password -> R.string.error_password_distinta
            else -> null
        }
        _registroCorrecto.value = listOf(
            _errorNombre.value, _errorEmail.value, _errorPassword.value, _errorConfirmar.value
        ).all { it == null }
    }

    /** Quitan el error de un campo cuando el usuario escribe en él. */
    fun borrarErrorNombre() { _errorNombre.value = null }
    fun borrarErrorEmail() { _errorEmail.value = null }
    fun borrarErrorPassword() { _errorPassword.value = null }
    fun borrarErrorConfirmar() { _errorConfirmar.value = null }

    /** Vuelve [registroCorrecto] a false para que no se repita la acción al girar la pantalla. */
    fun registroConsumido() {
        _registroCorrecto.value = false
    }

    /** Primer campo con error, para que la pantalla haga scroll hasta él. */
    fun primerCampoConError(): CampoRegistro? = when {
        _errorNombre.value != null -> CampoRegistro.NOMBRE
        _errorEmail.value != null -> CampoRegistro.EMAIL
        _errorPassword.value != null -> CampoRegistro.PASSWORD
        _errorConfirmar.value != null -> CampoRegistro.CONFIRMAR
        else -> null
    }
}

/** Campos del registro, de arriba abajo. */
enum class CampoRegistro { NOMBRE, EMAIL, PASSWORD, CONFIRMAR }
