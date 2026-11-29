package com.example.clap

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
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

class EditarNegocioActivity : AppCompatActivity() {

    private var negocio: Negocio? = null
    private val categoriasSeleccionadas = mutableListOf<Categoria>()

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

        val idsCategorias = categoriasSeleccionadas.mapNotNull {
            it.idCategoria
        }.toSet()

        if (negocioActualizado.nombreNegocio.isBlank()) {

            findViewById<TextInputLayout>(R.id.tilNombreNegocio).error =
                "El nombre del negocio es obligatorio"

            return
        }

        findViewById<TextInputLayout>(R.id.tilNombreNegocio).error = null

        Log.d("CLAP_API", "Negocio actualizado: $negocioActualizado")
        Log.d("CLAP_API", "Categorías seleccionadas: $idsCategorias")

        lifecycleScope.launch {
            try {
                val idNegocio = negocioOriginal.idNegocio ?: return@launch

                val respuestaNegocio = RetrofitClient.negocioApi
                    .actualizarNegocio(idNegocio, negocioActualizado)

                if (respuestaNegocio.isSuccessful) {

                    Log.d("CLAP_API", "Negocio actualizado correctamente")

                    val respuestaCategorias = RetrofitClient.negocioApi
                        .actualizarCategoriasDeNegocio(idNegocio, idsCategorias)

                    if (respuestaCategorias.isSuccessful) {

                        Log.d("CLAP_API", "Categorías actualizadas correctamente")

                        Toast.makeText(
                            this@EditarNegocioActivity,
                            "Cambios guardados correctamente",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {
                        Log.e("CLAP_API", "Error al actualizar categorías")

                        Toast.makeText(
                            this@EditarNegocioActivity,
                            "Negocio actualizado, pero error al guardar categorías",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } else {
                    Log.e("CLAP_API", "Error al actualizar el negocio")

                    Toast.makeText(
                        this@EditarNegocioActivity,
                        "Error al actualizar el negocio",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Log.e("CLAP_API", "Error al guardar los cambios", e)

                Toast.makeText(
                    this@EditarNegocioActivity,
                    "No se ha podido completar el guardado",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    }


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


        lifecycleScope.launch {
            try {
                negocio = RetrofitClient.negocioApi.obtenerNegocioPorId(idNegocio)

                Log.d("CLAP_API", "Negocio a editar: ${negocio?.nombreNegocio}")

                negocio?.let {
                    rellenarFormulario(it)

                    categoriasSeleccionadas.clear()
                    categoriasSeleccionadas.addAll(it.categorias.orEmpty())

                    mostrarCategorias()
                }

            } catch (e: Exception) {
                Log.e("CLAP_API", "Error al recuperar el negocio", e)
            }
        }

        val buttonAddCategoria = findViewById<MaterialButton>(R.id.btnAddCategoria)

        buttonAddCategoria.setOnClickListener {
            obtenerCategoriasDisponibles()
        }

        val buttonSaveChanges = findViewById<MaterialButton>(R.id.btnSaveChanges)

        buttonSaveChanges.setOnClickListener {
            guardarCambios()
        }


    }
}