package com.judith.judith_franz


import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class EditarCartaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MODO_ANADIR = "EXTRA_MODO_ANADIR"
        private const val TAG = "EditarCartaActivity"
    }

    private val viewModel: EditarCartaViewModel by viewModels()
    private var sincronizando = false

    private lateinit var etNombre: EditText
    private lateinit var etCodigo: EditText
    private lateinit var actvRareza: MaterialAutoCompleteTextView
    private lateinit var etCantidad: EditText
    private lateinit var etEdicion: EditText
    private lateinit var swTengo: MaterialSwitch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_carta)
        findViewById<View>(R.id.main).ajustarABarrasYTeclado(
            mostrarConTeclado = findViewById(R.id.btnGuardarCarta)
        )

        val barra = BarraSuperior.configurar(this, conAtras = true)

        etNombre = findViewById(R.id.etNombreCarta)
        etCodigo = findViewById(R.id.etCodigoCarta)
        actvRareza = findViewById(R.id.actvRarezaCarta)
        etCantidad = findViewById(R.id.etCantidadCarta)
        etEdicion = findViewById(R.id.etEdicionCarta)
        swTengo = findViewById(R.id.swTengoEditar)

        viewModel.iniciar(
            codigo = intent.getStringExtra(CardActivity.EXTRA_CODIGO),
            modoAnadir = intent.getBooleanExtra(EXTRA_MODO_ANADIR, false)
        )
        val original = viewModel.cartaOriginal.value
        if (original == null) {
            barra.setTitle(R.string.anadir_titulo)
        } else {
            findViewById<ImageView>(R.id.ivEditarCarta).cargarCarta(original)
        }

        if (savedInstanceState == null) {
            if (original == null) {
                etNombre.setText("")
                etCodigo.setText("")
                etCantidad.setText(String.format(Locale.US, "%d", 1))
                etEdicion.setText(CartasRepositorio.EDICION)
                actvRareza.setText(resources.getStringArray(R.array.rarezas_carta).first(), false)
                swTengo.isChecked = true
            } else {
                etNombre.setText(original.nombre)
                etCodigo.setText(original.codigo)
                actvRareza.setText(original.rareza, false)
                etCantidad.setText(String.format(Locale.US, "%d", original.cantidad))
                etEdicion.setText(original.edicion)
                swTengo.isChecked = original.tengo
            }
        }

        sincronizarCantidadYTengo()
        observarViewModel()

        findViewById<Button>(R.id.btnCancelarEditar).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnGuardarCarta).setOnClickListener { guardar() }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        CampoCarta.entries.forEach { campo ->
            campoDe(campo).editText?.doAfterTextChanged { viewModel.borrarError(campo) }
        }
    }

    private fun campoDe(campo: CampoCarta): TextInputLayout = findViewById(
        when (campo) {
            CampoCarta.NOMBRE -> R.id.tilNombreCarta
            CampoCarta.CODIGO -> R.id.tilCodigoCarta
            CampoCarta.RAREZA -> R.id.tilRarezaCarta
            CampoCarta.CANTIDAD -> R.id.tilCantidadCarta
        }
    )

    private fun observarViewModel() {
        val errores = mapOf(
            CampoCarta.NOMBRE to viewModel.errorNombre,
            CampoCarta.CODIGO to viewModel.errorCodigo,
            CampoCarta.RAREZA to viewModel.errorRareza,
            CampoCarta.CANTIDAD to viewModel.errorCantidad
        )
        errores.forEach { (campo, error) ->
            error.observe(this) { id -> campoDe(campo).mostrarError(id?.let { getString(it) }) }
        }
        viewModel.cartaGuardada.observe(this) { guardada ->
            if (guardada != null) {
                viewModel.guardadoConsumido()
                terminar(guardada)
            }
        }
    }

    private fun sincronizarCantidadYTengo() {
        etCantidad.doAfterTextChanged { texto ->
            val numero = texto?.toString()?.toIntOrNull() ?: return@doAfterTextChanged
            if (sincronizando) return@doAfterTextChanged
            sincronizando = true
            swTengo.isChecked = numero > 0
            sincronizando = false
        }
        swTengo.setOnCheckedChangeListener { _, marcado ->
            if (sincronizando) return@setOnCheckedChangeListener
            sincronizando = true
            val numero = etCantidad.text.toString().toIntOrNull() ?: 0
            if (marcado && numero == 0) {
                etCantidad.setText(String.format(Locale.US, "%d", 1))
            } else if (!marcado && numero > 0) {
                etCantidad.setText(String.format(Locale.US, "%d", 0))
            }
            sincronizando = false
        }
    }

    private fun guardar() {
        viewModel.guardar(
            nombre = etNombre.text.toString(),
            codigo = etCodigo.text.toString(),
            rareza = actvRareza.text.toString(),
            cantidadTexto = etCantidad.text.toString(),
            edicion = etEdicion.text.toString(),
            tengo = swTengo.isChecked
        )
        viewModel.primerCampoConError()?.let { campoDe(it).mostrarEnPantalla() }
    }

    private fun terminar(guardada: CartaGuardada) {
        val carta = guardada.carta
        if (guardada.esNueva) {
            Log.d(TAG, "Carta añadida: ${carta.codigo} (${carta.nombre})")
            Toast.makeText(this, R.string.carta_anadida, Toast.LENGTH_SHORT).show()
        } else {
            Log.d(TAG, "Carta modificada: ${guardada.codigoOriginal} -> ${carta.codigo} (${carta.nombre})")
            Toast.makeText(this, R.string.carta_modificada, Toast.LENGTH_SHORT).show()
        }
        setResult(Activity.RESULT_OK, Intent().putExtra(CardActivity.EXTRA_CODIGO, carta.codigo))
        finish()
    }
}
