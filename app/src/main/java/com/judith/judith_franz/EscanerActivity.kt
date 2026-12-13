package com.judith.judith_franz

import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

// Escaner de codigos
class EscanerActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "EscanerActivity"
    }

    private val viewModel: EscanerViewModel by viewModels()

    private lateinit var tilCodigo: TextInputLayout
    private lateinit var etCodigo: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_escaner)
        findViewById<View>(R.id.main).ajustarABarrasYTeclado(
            ocultarConTeclado = findViewById(R.id.bottomBar),
            mostrarConTeclado = findViewById(R.id.filaBotonesEscaner)
        )

        BarraSuperior.configurar(this, conAtras = false)
        BarraInferior.configurar(this, R.id.nav_scan)

        tilCodigo = findViewById(R.id.tilCodigoEscaner)
        etCodigo = findViewById(R.id.etCodigoEscaner)

        tilCodigo.limpiarErrorAlEscribir()
        etCodigo.doAfterTextChanged { viewModel.limpiarError() }
        etCodigo.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscar()
                true
            } else {
                false
            }
        }

        findViewById<Button>(R.id.btnPegarCodigo).setOnClickListener { pegar() }
        findViewById<Button>(R.id.btnBuscarCodigo).setOnClickListener { buscar() }

        observarViewModel()
    }

    override fun onResume() {
        super.onResume()
        BorradoCarta.tomarPendiente()?.let { borrada ->
            BorradoCarta.mostrarAviso(this, findViewById(R.id.main), borrada) {
                viewModel.deshacer(borrada)
            }
        }
    }

    private fun observarViewModel() {
        viewModel.error.observe(this) { error ->
            if (error != null) {
                tilCodigo.error = textoError(error)
            } else if (tilCodigo.error != null) {
                tilCodigo.error = null
            }
        }
        viewModel.cartaEncontrada.observe(this) { encontrada ->
            if (encontrada != null) {
                viewModel.cartaAbierta()
                abrirCarta(encontrada)
            }
        }
    }

    private fun textoError(error: ErrorEscaner): String = when (error) {
        ErrorEscaner.CampoVacio -> getString(R.string.error_campo_obligatorio)
        ErrorEscaner.PortapapelesVacio -> getString(R.string.portapapeles_vacio)
        is ErrorEscaner.NoExiste -> getString(R.string.error_carta_no_existe, error.codigo.uppercase())
    }

    private fun mostrarBotones() {
        findViewById<View>(R.id.filaBotonesEscaner).mostrarEnPantalla()
    }

    // Pega el codigo
    private fun pegar() {
        val portapapeles = getSystemService(ClipboardManager::class.java)
        val clip = portapapeles?.primaryClip
        val copiado = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(this)?.toString()
        } else {
            null
        }
        val texto = viewModel.pegar(copiado)
        if (texto == null) {
            mostrarBotones()
            return
        }
        etCodigo.setText(texto)
        etCodigo.setSelection(texto.length)
    }

    // Busca la carta
    private fun buscar() {
        val texto = etCodigo.text?.toString().orEmpty()
        viewModel.buscar(texto, PreferenciasApp.guardarAutomaticamente(this))
        if (viewModel.error.value is ErrorEscaner.NoExiste) {
            Log.d(TAG, "Código no encontrado: ${texto.trim()}")
            mostrarBotones()
        }
    }

    private fun abrirCarta(encontrada: CartaEscaneada) {
        val carta = encontrada.carta
        Log.d(TAG, "Carta encontrada: ${carta.codigo} (${carta.nombre})")
        if (PreferenciasApp.vibrar(this)) {
            etCodigo.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        if (encontrada.marcadaAhora) {
            Log.d(TAG, "Carta marcada como conseguida desde el escáner: ${carta.codigo}")
            Toast.makeText(this, R.string.carta_anadida, Toast.LENGTH_SHORT).show()
        }
        val intent = Intent(this, CardActivity::class.java)
            .putExtra(CardActivity.EXTRA_CODIGO, carta.codigo)
        startActivity(intent)
    }
}
