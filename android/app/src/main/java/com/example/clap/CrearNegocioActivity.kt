package com.example.clap

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.clap.model.Categoria
import com.example.clap.model.Negocio
import com.example.clap.ui.CrearNegocioViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class CrearNegocioActivity : AppCompatActivity() {

    private val viewModel: CrearNegocioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crear_negocio)

        observarCategorias()
        observarCategoriasDisponibles()
        observarMensajes()
        observarEstadoCreacion()
        observarResultadoCreacion()

        val ivVolver = findViewById<ImageView>(R.id.ivVolver)

        ivVolver.setOnClickListener {
            finish()
        }

        val btnAddCategoria = findViewById<MaterialButton>(R.id.btnAddCategoria)

        btnAddCategoria.setOnClickListener {
            viewModel.obtenerCategoriasDisponibles()
        }

        val btnCreateBusiness = findViewById<MaterialButton>(
            R.id.btnCreateBusiness
        )

        btnCreateBusiness.setOnClickListener {
            crearNegocio()
        }
    }

    private fun mostrarCategorias(categorias: List<Categoria>) {

        val cgCategorias = findViewById<ChipGroup>(R.id.cgCategorias)

        cgCategorias.removeAllViews()

        categorias.forEach { categoria ->

            val chip = Chip(this)

            chip.text = categoria.nombreCategoria
            chip.isCloseIconVisible = true
            chip.isCheckable = false

            chip.setOnCloseIconClickListener {
                viewModel.eliminarCategoria(categoria)
            }

            cgCategorias.addView(chip)
        }
    }

    private fun mostrarDialogoCategorias(categoriasDisponibles: List<Categoria>) {

        val vistaDialogo = layoutInflater.inflate(R.layout.dialog_seleccionar_categorias, null)

        val dialogo = MaterialAlertDialogBuilder(this)
            .setView(vistaDialogo)
            .create()

        val llCategorias = vistaDialogo.findViewById<LinearLayout>(R.id.llCategorias)

        categoriasDisponibles.forEach { categoria ->

            val checkBox = MaterialCheckBox(this)

            checkBox.text = categoria.nombreCategoria
            checkBox.isChecked = false
            checkBox.tag = categoria

            llCategorias.addView(checkBox)
        }

        val btnCancelar = vistaDialogo.findViewById<MaterialButton>(R.id.btnCancelar)

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        val btnAnadir = vistaDialogo.findViewById<MaterialButton>(R.id.btnAnadir)

        btnAnadir.setOnClickListener {

            for (i in 0 until llCategorias.childCount) {

                val checkBox = llCategorias.getChildAt(i) as MaterialCheckBox

                if (checkBox.isChecked) {

                    val categoria = checkBox.tag as Categoria

                    viewModel.addCategoria(categoria)
                }
            }

            dialogo.dismiss()
        }

        dialogo.show()
    }

    private fun crearNegocio() {

        val nuevoNegocio = Negocio(
            idNegocio = null,
            nombreNegocio = findViewById<TextInputEditText>(R.id.etNombreNegocio).text.toString().trim(),
            descripcion = findViewById<TextInputEditText>(R.id.etDescripcion).text.toString().trim(),
            direccion = findViewById<TextInputEditText>(R.id.etDireccion).text.toString().trim(),
            telefono = findViewById<TextInputEditText>(R.id.etTelefono).text.toString().trim(),
            web = findViewById<TextInputEditText>(R.id.etWeb).text.toString().trim(),
            horario = findViewById<TextInputEditText>(R.id.etHorario).text.toString().trim(),
            parking = findViewById<SwitchMaterial>(R.id.swParking).isChecked,
            accesoPmr = findViewById<SwitchMaterial>(R.id.swAccesoPmr).isChecked,
            imagenPortada = null,
            longitud = null,
            latitud = null
        )

        val tilNombreNegocio = findViewById<TextInputLayout>(
            R.id.tilNombreNegocio
        )

        if (nuevoNegocio.nombreNegocio.isBlank()) {

            tilNombreNegocio.error = "El nombre del negocio es obligatorio"
            return
        }

        tilNombreNegocio.error = null

        viewModel.crearNegocio(nuevoNegocio)
    }

    //Observadores del ViewModel
    private fun observarCategorias() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.categoriasSeleccionadas.collect { categorias ->

                    mostrarCategorias(categorias)
                }
            }
        }
    }

    private fun observarCategoriasDisponibles() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.categoriasDisponibles.collect { categorias ->

                    if (categorias != null) {

                        mostrarDialogoCategorias(categorias)

                        viewModel.limpiarCategoriasDisponibles()
                    }
                }
            }
        }
    }

    private fun observarMensajes() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.mensaje.collect { mensaje ->

                    if (mensaje != null) {

                        Toast.makeText(
                            this@CrearNegocioActivity,
                            mensaje,
                            Toast.LENGTH_SHORT
                        ).show()

                        viewModel.limpiarMensaje()
                    }
                }
            }
        }
    }

    private fun observarEstadoCreacion() {

        val btnCreateBusiness = findViewById<MaterialButton>(
            R.id.btnCreateBusiness
        )

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.creandoNegocio.collect { creando ->

                    btnCreateBusiness.isEnabled = !creando
                }
            }
        }
    }

    private fun observarResultadoCreacion() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.resultadoCreacion.collect { resultado ->

                    if (resultado != null) {

                        Toast.makeText(
                            this@CrearNegocioActivity,
                            resultado,
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                    }
                }
            }
        }
    }
}