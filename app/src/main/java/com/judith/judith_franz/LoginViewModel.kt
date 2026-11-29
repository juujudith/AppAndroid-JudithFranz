package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel del login. Valida el email y la contraseña y avisa a la pantalla con LiveData.
 * Sobrevive a los giros de pantalla, así que los errores no se pierden.
 */
class LoginViewModel : ViewModel() {

    // Las MutableLiveData solo las cambia el ViewModel
    private val _errorEmail = MutableLiveData<Int?>()
    private val _errorPassword = MutableLiveData<Int?>()
    private val _loginCorrecto = MutableLiveData(false)

    // Versiones públicas de solo lectura: la pantalla las observa pero no las cambia

    /** Id del texto de error (en strings.xml) del email, o null si está bien. */
    val errorEmail: LiveData<Int?> = _errorEmail

    /** Id del texto de error de la contraseña, o null si está bien. */
    val errorPassword: LiveData<Int?> = _errorPassword

    /** true cuando el login es correcto. La pantalla navega y llama a [loginConsumido]. */
    val loginCorrecto: LiveData<Boolean> = _loginCorrecto

    /** Comprueba email y contraseña y guarda el resultado en los LiveData. */
    fun entrar(email: String, password: String) {
        _errorEmail.value = when {
            email.isEmpty() -> R.string.error_campo_obligatorio
            !esEmailValido(email) -> R.string.error_email_invalido
            else -> null
        }
        _errorPassword.value = if (password.isEmpty()) R.string.error_campo_obligatorio else null
        _loginCorrecto.value = _errorEmail.value == null && _errorPassword.value == null
    }

    /** Quitan el error de un campo cuando el usuario escribe en él. */
    fun borrarErrorEmail() {
        _errorEmail.value = null
    }

    fun borrarErrorPassword() {
        _errorPassword.value = null
    }

    /** Vuelve [loginCorrecto] a false para que no se navegue otra vez al girar la pantalla. */
    fun loginConsumido() {
        _loginCorrecto.value = false
    }

    /** Primer campo con error, para que la pantalla haga scroll hasta él. */
    fun primerCampoConError(): CampoLogin? = when {
        _errorEmail.value != null -> CampoLogin.EMAIL
        _errorPassword.value != null -> CampoLogin.PASSWORD
        else -> null
    }
}

/** Campos del login, de arriba abajo. */
enum class CampoLogin { EMAIL, PASSWORD }
