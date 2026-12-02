package com.example.clap

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.clap.model.Categoria
import com.example.clap.model.Negocio
import com.example.clap.network.RetrofitClient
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

    private val categoriasSeleccionadas = mutableListOf<Categoria>()

    private fun mostrarCategorias() {

        val cgCategorias = findViewById<ChipGroup>(R.id.cgCategorias)

        cgCategorias.removeAllViews()

        categoriasSeleccionadas.forEach { categoria ->

            val chip = Chip(this)

            chip.text = categoria.nombreCategoria
            chip.isCloseIconVisible = true
            chip.isCheckable = false

            chip.setOnCloseIconClickListener {
                categoriasSeleccionadas.remove(categoria)
                cgCategorias.removeView(chip)
            }

            cgCategorias.addView(chip)
        }
    }

    private fun obtenerCategoriasDisponibles() {

        lifecycleScope.launch {
            try {
                val todasCategorias = RetrofitClient.categoriaApi.obtenerCategorias()

                val categoriasDisponibles = todasCategorias.filter { categoria ->
                    categoriasSeleccionadas.none {
                        it.idCategoria == categoria.idCategoria
                    }
                }

                mostrarDialogoCategorias(categoriasDisponibles)

            } catch (e: Exception) {
                Log.e("CLAP_API", "Error al recuperar las categorías", e)
            }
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

                    categoriasSeleccionadas.add(categoria)
                }
            }

            mostrarCategorias()

            dialogo.dismiss()
        }

        dialogo.show()
    }

    private fun crearNegocio() {

        val nuevoNegocio = Negocio(
            idNegocio = null,
            nombreNegocio = findViewById<TextInputEditText>(R.id.etNombreNegocio).text.toString()
                .trim(),
            descripcion = findViewById<TextInputEditText>(R.id.etDescripcion).text.toString()
                .trim(),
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

        val idsCategorias = categoriasSeleccionadas
            .mapNotNull { it.idCategoria }
            .toSet()

        val tilNombreNegocio = findViewById<TextInputLayout>(
            R.id.tilNombreNegocio
        )

        if (nuevoNegocio.nombreNegocio.isBlank()) {
            tilNombreNegocio.error = "El nombre del negocio es obligatorio"
            return
        }

        tilNombreNegocio.error = null

        val btnCreateBusiness = findViewById<MaterialButton>(
            R.id.btnCreateBusiness
        )

        btnCreateBusiness.isEnabled = false

        var negocioCreadoCorrectamente = false


        lifecycleScope.launch {
            try {
                val respuestaNegocio = RetrofitClient.negocioApi
                    .crearNegocio(nuevoNegocio)

                if (respuestaNegocio.isSuccessful) {

                    negocioCreadoCorrectamente = true

                    val negocioCreado = respuestaNegocio.body()

                    Log.d("CLAP_API", "Negocio creado correctamente")
                    Log.d("CLAP_API", "ID generado: ${negocioCreado?.idNegocio}")

                    val idNegocio = negocioCreado?.idNegocio

                    if (idNegocio == null) {
                        Toast.makeText(
                            this@CrearNegocioActivity,
                            "Negocio creado, pero no se ha recuperado su ID",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                        return@launch
                    }

                    val respuestaCategorias = RetrofitClient.negocioApi
                        .actualizarCategoriasDeNegocio(idNegocio, idsCategorias)

                    if (respuestaCategorias.isSuccessful) {

                        Log.d("CLAP_API", "Categorías asociadas correctamente")

                        Toast.makeText(
                            this@CrearNegocioActivity,
                            "Negocio creado correctamente",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        Log.e(
                            "CLAP_API",
                            "Error al asociar categorías: ${respuestaCategorias.code()}"
                        )

                        Toast.makeText(
                            this@CrearNegocioActivity,
                            "Negocio creado, pero error al asociar categorías",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    finish()

                } else {

                    Log.e("CLAP_API", "Error al crear: ${respuestaNegocio.code()}")

                    Toast.makeText(
                        this@CrearNegocioActivity,
                        "Error al crear el negocio",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Log.e("CLAP_API", "Error durante la creación del negocio", e)

                if (negocioCreadoCorrectamente) {

                    Toast.makeText(
                        this@CrearNegocioActivity,
                        "Negocio creado, pero error al asociar categorías",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()

                } else {

                    Toast.makeText(
                        this@CrearNegocioActivity,
                        "No se ha podido confirmar la creación del negocio",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } finally {
                btnCreateBusiness.isEnabled = true
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crear_negocio)

        val ivVolver = findViewById<ImageView>(R.id.ivVolver)

        ivVolver.setOnClickListener {
            finish()
        }

        val btnAddCategoria = findViewById<MaterialButton>(R.id.btnAddCategoria)

        btnAddCategoria.setOnClickListener {
            obtenerCategoriasDisponibles()
        }

        val btnCreateBusiness = findViewById<MaterialButton>(
            R.id.btnCreateBusiness
        )

        btnCreateBusiness.setOnClickListener {
            crearNegocio()
        }

    }
}