package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class LoginViewModel : ViewModel() {

    // Las MutableLiveData solo las cambia el ViewModel
    private val _errorEmail = MutableLiveData<Int?>()
    private val _errorPassword = MutableLiveData<Int?>()
    private val _loginCorrecto = MutableLiveData(false)

    val errorEmail: LiveData<Int?> = _errorEmail
    val errorPassword: LiveData<Int?> = _errorPassword
    val loginCorrecto: LiveData<Boolean> = _loginCorrecto

    fun entrar(email: String, password: String) {
        _errorEmail.value = when {
            email.isEmpty() -> R.string.error_campo_obligatorio
            !esEmailValido(email) -> R.string.error_email_invalido
            else -> null
        }
        _errorPassword.value = if (password.isEmpty()) R.string.error_campo_obligatorio else null
        _loginCorrecto.value = _errorEmail.value == null && _errorPassword.value == null
    }

    fun borrarErrorEmail() {
        _errorEmail.value = null
    }

    fun borrarErrorPassword() {
        _errorPassword.value = null
    }

    fun loginConsumido() {
        _loginCorrecto.value = false
    }

    fun primerCampoConError(): CampoLogin? = when {
        _errorEmail.value != null -> CampoLogin.EMAIL
        _errorPassword.value != null -> CampoLogin.PASSWORD
        else -> null
    }
}

enum class CampoLogin { EMAIL, PASSWORD }
