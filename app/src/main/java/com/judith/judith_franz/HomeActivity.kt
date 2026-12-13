package com.judith.judith_franz

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HomeActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "HomeActivity"
    }

    private lateinit var rvCartas: RecyclerView
    private lateinit var tvVacio: TextView
    private lateinit var etFiltro: EditText
    private lateinit var spinnerRareza: Spinner
    private lateinit var spinnerTengo: Spinner

    private val viewModel: HomeViewModel by viewModels()

    private val adapter = CartaAdapter(
        alPulsar = { carta -> abrirDetalle(carta) },
        alMantener = { carta -> mostrarAcciones(carta) }
    )

    // Carga la lista
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        findViewById<View>(R.id.main).ajustarABarrasYTeclado(
            ocultarConTeclado = findViewById(R.id.bottomBar)
        )

        BarraSuperior.configurar(this, conAtras = false) { id ->
            when (id) {
                R.id.accion_anadir -> {
                    abrirAnadir()
                    true
                }
                R.id.accion_repetidas -> {
                    startActivity(Intent(this, RepetidasActivity::class.java))
                    true
                }
                R.id.accion_ayuda -> {
                    startActivity(Intent(this, AyudaActivity::class.java))
                    true
                }
                else -> false
            }
        }
        BarraInferior.configurar(this, R.id.nav_home)

        rvCartas = findViewById(R.id.rvCartas)
        tvVacio = findViewById(R.id.tvHomeVacio)
        rvCartas.adapter = adapter
        ItemTouchHelper(DeslizarParaEliminar()).attachToRecyclerView(rvCartas)

        configurarFiltros()
        observarViewModel()
    }

    override fun onResume() {
        super.onResume()
        etFiltro.clearFocus()
        ocultarTeclado()
        viewModel.refrescar()
        BorradoCarta.tomarPendiente()?.let { viewModel.avisarBorrado(it) }
    }

    // Escucha lo que dice el ViewModel
    private fun observarViewModel() {
        viewModel.cartas.observe(this) { lista ->
            adapter.submitList(lista)
            val vacia = lista.isEmpty()
            tvVacio.visibility = if (vacia) View.VISIBLE else View.GONE
            rvCartas.visibility = if (vacia) View.GONE else View.VISIBLE
        }
        viewModel.cartaEliminada.observe(this) { borrada ->
            if (borrada != null) {
                viewModel.avisoMostrado()
                BorradoCarta.mostrarAviso(this, findViewById(R.id.main), borrada) {
                    viewModel.deshacer(borrada)
                }
            }
        }
    }

    // Filtros de la lista
    private fun configurarFiltros() {
        etFiltro = findViewById(R.id.etFiltroCodigo)
        spinnerRareza = findViewById(R.id.spinnerFiltroRareza)
        spinnerTengo = findViewById(R.id.spinnerFiltroTengo)

        etFiltro.doAfterTextChanged { viewModel.cambiarTexto(it?.toString().orEmpty()) }
        etFiltro.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscarYCerrarTeclado()
                true
            } else {
                false
            }
        }
        findViewById<ImageButton>(R.id.btnBuscarFiltro).setOnClickListener { buscarYCerrarTeclado() }

        // La posición 0 de rareza es "todas"
        spinnerRareza.onItemSelectedListener = alElegir { posicion ->
            val rareza = if (posicion <= 0) null else spinnerRareza.selectedItem?.toString()
            viewModel.cambiarRareza(rareza)
        }
        spinnerTengo.onItemSelectedListener = alElegir { posicion ->
            viewModel.cambiarPosesion(posicion)
        }
    }

    private fun alElegir(accion: (Int) -> Unit) = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            accion(position)
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {}
    }

    private fun buscarYCerrarTeclado() {
        etFiltro.clearFocus()
        ocultarTeclado()
        viewModel.cambiarTexto(etFiltro.text?.toString().orEmpty())
    }

    private fun ocultarTeclado() {
        WindowCompat.getInsetsController(window, window.decorView)
            .hide(WindowInsetsCompat.Type.ime())
    }

    private fun abrirDetalle(carta: Carta) {
        val intent = Intent(this, CardActivity::class.java)
            .putExtra(CardActivity.EXTRA_CODIGO, carta.codigo)
        startActivity(intent)
    }

    private fun abrirAnadir() {
        val intent = Intent(this, EditarCartaActivity::class.java)
            .putExtra(EditarCartaActivity.EXTRA_MODO_ANADIR, true)
        startActivity(intent)
    }

    private fun abrirModificar(carta: Carta) {
        val intent = Intent(this, EditarCartaActivity::class.java)
            .putExtra(CardActivity.EXTRA_CODIGO, carta.codigo)
        startActivity(intent)
    }

    private fun mostrarAcciones(carta: Carta) {
        MaterialAlertDialogBuilder(this)
            .setTitle(carta.nombre)
            .setItems(R.array.acciones_carta) { _, opcion ->
                when (opcion) {
                    0 -> abrirDetalle(carta)
                    1 -> abrirModificar(carta)
                    2 -> BorradoCarta.confirmar(this, carta, alConfirmar = { eliminar(carta) })
                }
            }
            .show()
    }

    // Pide al ViewModel que borre; la Snackbar sale al observar cartaEliminada
    private fun eliminar(carta: Carta) {
        if (viewModel.eliminar(carta)) {
            Log.d(TAG, "Carta eliminada: ${carta.codigo} (${carta.nombre})")
        }
    }

    private inner class DeslizarParaEliminar :
        ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

        override fun onMove(
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder,
            target: RecyclerView.ViewHolder
        ): Boolean = false

        private val pintura = Paint().apply {
            color = ContextCompat.getColor(this@HomeActivity, R.color.md_error_container)
        }
        private val icono = ContextCompat.getDrawable(this@HomeActivity, R.drawable.ic_papelera)
            ?.mutate()
            ?.apply { setTint(ContextCompat.getColor(this@HomeActivity, R.color.md_on_error)) }
        private val margenIcono = resources.getDimensionPixelSize(R.dimen.espacio_xl)

        override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            val posicion = viewHolder.bindingAdapterPosition
            if (posicion == RecyclerView.NO_POSITION) return
            val carta = adapter.currentList[posicion]
            BorradoCarta.confirmar(
                this@HomeActivity,
                carta,
                alConfirmar = { eliminar(carta) },
                alCancelar = { adapter.notifyItemChanged(posicion) }
            )
        }

        override fun onChildDraw(
            c: Canvas,
            recyclerView: RecyclerView,
            viewHolder: RecyclerView.ViewHolder,
            dX: Float,
            dY: Float,
            actionState: Int,
            isCurrentlyActive: Boolean
        ) {
            if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX != 0f) {
                val fila = viewHolder.itemView
                val desplazamiento = dX.toInt()
                val fondo = if (dX > 0) {
                    Rect(fila.left, fila.top, fila.left + desplazamiento, fila.bottom)
                } else {
                    Rect(fila.right + desplazamiento, fila.top, fila.right, fila.bottom)
                }
                c.drawRect(fondo, pintura)

                icono?.let { dibujo ->
                    val ancho = dibujo.intrinsicWidth
                    val alto = dibujo.intrinsicHeight
                    if (fondo.width() > ancho + margenIcono * 2) {
                        val arriba = fila.top + (fila.height - alto) / 2
                        val izquierda = if (dX > 0) fila.left + margenIcono else fila.right - margenIcono - ancho
                        dibujo.setBounds(izquierda, arriba, izquierda + ancho, arriba + alto)
                        dibujo.draw(c)
                    }
                }
            }
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
        }
    }
}
