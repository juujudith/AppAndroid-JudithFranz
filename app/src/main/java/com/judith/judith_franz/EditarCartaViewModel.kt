package com.judith.judith_franz

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class EditarCartaViewModel(
    private val fuente: FuenteCartas = CartasRepositorio
) : ViewModel() {

    private var iniciado = false
    private val _cartaOriginal = MutableLiveData<Carta?>()
    private val _errorNombre = MutableLiveData<Int?>()
    private val _errorCodigo = MutableLiveData<Int?>()
    private val _errorRareza = MutableLiveData<Int?>()
    private val _errorCantidad = MutableLiveData<Int?>()
    private val _cartaGuardada = MutableLiveData<CartaGuardada?>()

    val cartaOriginal: LiveData<Carta?> = _cartaOriginal

    val errorNombre: LiveData<Int?> = _errorNombre
    val errorCodigo: LiveData<Int?> = _errorCodigo
    val errorRareza: LiveData<Int?> = _errorRareza
    val errorCantidad: LiveData<Int?> = _errorCantidad

    val cartaGuardada: LiveData<CartaGuardada?> = _cartaGuardada

    fun iniciar(codigo: String?, modoAnadir: Boolean) {
        if (iniciado) return
        iniciado = true
        _cartaOriginal.value = if (modoAnadir) null else codigo?.let { fuente.buscar(it) }
    }

    fun guardar(
        nombre: String,
        codigo: String,
        rareza: String,
        cantidadTexto: String,
        edicion: String,
        tengo: Boolean
    ) {
        val nombreLimpio = nombre.trim()
        val codigoLimpio = codigo.trim().uppercase()
        val rarezaLimpia = rareza.trim()
        val cantidad = cantidadTexto.trim().toIntOrNull()

        _errorNombre.value = if (nombreLimpio.isEmpty()) R.string.error_campo_obligatorio else null
        _errorCodigo.value = if (codigoLimpio.isEmpty()) R.string.error_campo_obligatorio else null
        _errorRareza.value = if (rarezaLimpia.isEmpty()) R.string.error_campo_obligatorio else null
        _errorCantidad.value = if (cantidad == null || cantidad < 0) R.string.error_cantidad_invalida else null
        if (primerCampoConError() != null || cantidad == null) return

        val original = _cartaOriginal.value
        val base = Carta(
            codigo = codigoLimpio,
            nombre = nombreLimpio,
            rareza = rarezaLimpia,
            edicion = edicion.trim(),
            tengo = tengo,
            cantidad = cantidad,
            imagenUrl = original?.imagenUrl ?: "",
            horizontal = original?.horizontal ?: false
        )
        val carta = base.conCantidad(if (tengo) maxOf(1, cantidad) else cantidad)

        val guardada = if (original == null) {
            fuente.anadir(carta)
        } else {
            fuente.modificar(original.codigo, carta)
        }
        if (!guardada) {
            _errorCodigo.value = R.string.error_codigo_repetido
            return
        }
        _cartaGuardada.value = CartaGuardada(carta, original?.codigo)
    }

    fun borrarError(campo: CampoCarta) {
        when (campo) {
            CampoCarta.NOMBRE -> _errorNombre.value = null
            CampoCarta.CODIGO -> _errorCodigo.value = null
            CampoCarta.RAREZA -> _errorRareza.value = null
            CampoCarta.CANTIDAD -> _errorCantidad.value = null
        }
    }

    fun guardadoConsumido() {
        _cartaGuardada.value = null
    }

    fun primerCampoConError(): CampoCarta? = when {
        _errorNombre.value != null -> CampoCarta.NOMBRE
        _errorCodigo.value != null -> CampoCarta.CODIGO
        _errorRareza.value != null -> CampoCarta.RAREZA
        _errorCantidad.value != null -> CampoCarta.CANTIDAD
        else -> null
    }
}

enum class CampoCarta { NOMBRE, CODIGO, RAREZA, CANTIDAD }

data class CartaGuardada(val carta: Carta, val codigoOriginal: String?) {
    val esNueva: Boolean get() = codigoOriginal == null
}
