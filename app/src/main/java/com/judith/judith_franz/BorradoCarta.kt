package com.judith.judith_franz

import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

// Carta borrada y la posición donde estaba, para poder deshacer
data class CartaBorrada(val carta: Carta, val posicion: Int)

object BorradoCarta {

    private const val TAG = "BorradoCarta"

    private var pendiente: CartaBorrada? = null

    fun confirmar(
        activity: AppCompatActivity,
        carta: Carta,
        alConfirmar: () -> Unit,
        alCancelar: () -> Unit = {}
    ) {
        var confirmado = false
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.dialogo_eliminar_titulo)
            .setMessage(activity.getString(R.string.dialogo_eliminar_mensaje, carta.nombre, carta.codigo))
            .setNegativeButton(R.string.btn_cancelar, null)
            .setPositiveButton(R.string.btn_eliminar) { _, _ ->
                confirmado = true
                alConfirmar()
            }
            .setOnDismissListener {
                if (!confirmado) alCancelar()
            }
            .show()
    }

    fun dejarAviso(borrada: CartaBorrada) {
        pendiente = borrada
    }

    fun tomarPendiente(): CartaBorrada? {
        val aviso = pendiente
        pendiente = null
        return aviso
    }

    fun mostrarAvisoPendiente(activity: AppCompatActivity, vista: View, alCambiar: () -> Unit) {
        val borrada = tomarPendiente() ?: return
        mostrarAviso(activity, vista, borrada) {
            CartasRepositorio.restaurar(borrada.carta, borrada.posicion)
            alCambiar()
        }
    }

    fun mostrarAviso(
        activity: AppCompatActivity,
        vista: View,
        borrada: CartaBorrada,
        alDeshacer: () -> Unit
    ) {
        val aviso = Snackbar.make(vista, R.string.carta_eliminada, Snackbar.LENGTH_LONG)
            .setAction(R.string.btn_deshacer) {
                Log.d(TAG, "Carta restaurada: ${borrada.carta.codigo} (${borrada.carta.nombre})")
                alDeshacer()
            }
        val barra = activity.findViewById<View>(R.id.bottomNav)
        if (barra is BottomNavigationView && barra.isShown) {
            aviso.anchorView = barra
        }
        aviso.show()
    }
}
