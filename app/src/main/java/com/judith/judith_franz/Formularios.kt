package com.judith.judith_franz

import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputLayout

fun TextInputLayout.limpiarErrorAlEscribir() {
    editText?.doAfterTextChanged {
        if (error != null) {
            error = null
            isErrorEnabled = false
        }
    }
}

// Pone o quita el error; al quitarlo cierra el hueco como antes
fun TextInputLayout.mostrarError(texto: String?) {
    if (texto != null) {
        error = texto
    } else if (error != null) {
        error = null
        isErrorEnabled = false
    }
}

fun TextInputLayout.texto(): String = editText?.text?.toString().orEmpty()
