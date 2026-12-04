package com.example.clap

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.clap.model.Categoria
import com.example.clap.model.Negocio
import com.example.clap.ui.EditarNegocioViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class EditarNegocioActivity : AppCompatActivity() {

    private val viewModel: EditarNegocioViewModel by viewModels()

    private var negocio: Negocio? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar_negocio)

        //flecha para volver a la anterior actividad
        val ivVolver = findViewById<ImageView>(R.id.ivVolver)

        ivVolver.setOnClickListener {
            finish()
        }

        //Recuperamos el id del negocio seleccionado a editar
        val idNegocio = intent.getIntExtra("idNegocio", -1)

        //Comprobar que hemos recibido un id válido
        if (idNegocio == -1) {
            finish()
            return
        }

        //Añadimos un log para verificarlo
        Log.d("CLAP_API", "ID del negocio a editar: $idNegocio")


        observarNegocio()
        observarCategorias()
        observarCategoriasDisponibles()
        observarMensajes()
        observarGuardado()

        viewModel.cargarNegocio(idNegocio)

        val buttonAddCategoria = findViewById<MaterialButton>(R.id.btnAddCategoria)

        buttonAddCategoria.setOnClickListener {
            viewModel.obtenerCategoriasDisponibles()
        }

        val buttonSaveChanges = findViewById<MaterialButton>(R.id.btnSaveChanges)

        buttonSaveChanges.setOnClickListener {
            guardarCambios()
        }


    }

    private fun rellenarFormulario(negocio: Negocio) {

        findViewById<TextView>(R.id.tvNombreNegocio).text = negocio.nombreNegocio

        findViewById<TextInputEditText>(R.id.etNombreNegocio).setText(negocio.nombreNegocio)

        findViewById<TextInputEditText>(R.id.etDescripcion).setText(negocio.descripcion)

        findViewById<TextInputEditText>(R.id.etDireccion).setText(negocio.direccion)

        findViewById<TextInputEditText>(R.id.etTelefono).setText(negocio.telefono)

        findViewById<TextInputEditText>(R.id.etWeb).setText(negocio.web)

        findViewById<TextInputEditText>(R.id.etHorario).setText(negocio.horario)

        findViewById<SwitchMaterial>(R.id.swParking).isChecked = negocio.parking == true

        findViewById<SwitchMaterial>(R.id.swAccesoPmr).isChecked = negocio.accesoPmr == true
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

        val vistaDialogo = layoutInflater.inflate(
            R.layout.dialog_seleccionar_categorias, null
        )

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

    private fun guardarCambios() {

        val negocioOriginal = negocio ?: return

        val negocioActualizado = negocioOriginal.copy(

            nombreNegocio = findViewById<TextInputEditText>(
                R.id.etNombreNegocio
            ).text.toString().trim(),

            descripcion = findViewById<TextInputEditText>(
                R.id.etDescripcion
            ).text.toString().trim(),

            direccion = findViewById<TextInputEditText>(
                R.id.etDireccion
            ).text.toString().trim(),

            telefono = findViewById<TextInputEditText>(
                R.id.etTelefono
            ).text.toString().trim(),

            web = findViewById<TextInputEditText>(
                R.id.etWeb
            ).text.toString().trim(),

            horario = findViewById<TextInputEditText>(
                R.id.etHorario
            ).text.toString().trim(),

            parking = findViewById<SwitchMaterial>(
                R.id.swParking
            ).isChecked,

            accesoPmr = findViewById<SwitchMaterial>(
                R.id.swAccesoPmr
            ).isChecked
        )

        if (negocioActualizado.nombreNegocio.isBlank()) {

            findViewById<TextInputLayout>(R.id.tilNombreNegocio).error =
                "El nombre del negocio es obligatorio"

            return
        }

        findViewById<TextInputLayout>(R.id.tilNombreNegocio).error = null

        viewModel.guardarCambios(negocioActualizado)

    }

    //Observadores del ViewModel
    private fun observarNegocio() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.negocio.collect { negocioRecuperado ->

                    negocioRecuperado?.let {

                        if (negocio == null) {

                            negocio = it

                            rellenarFormulario(it)

                        }
                    }
                }
            }
        }
    }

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
                            this@EditarNegocioActivity,
                            mensaje,
                            Toast.LENGTH_SHORT
                        ).show()

                        viewModel.limpiarMensaje()
                    }
                }
            }
        }
    }

    private fun observarGuardado() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.guardadoCorrectamente.collect { guardado ->

                    if (guardado) {

                        Toast.makeText(
                            this@EditarNegocioActivity,
                            "Cambios guardados correctamente",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()
                    }
                }
            }
        }
    }
}