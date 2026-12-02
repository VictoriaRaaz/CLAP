package com.example.clap

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.example.clap.adapter.NegocioAdapter
import com.example.clap.model.Negocio
import com.example.clap.network.RetrofitClient
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val rvNegocios = findViewById<RecyclerView>(R.id.rvNegocios)

        //Dibuja una línea debajo de cada elemento del listado de negocios
        rvNegocios.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )

        val btnNuevoNegocio = findViewById<MaterialButton>(R.id.btnAddNegocio)

        btnNuevoNegocio.setOnClickListener {
            val intent = Intent(
                this@MainActivity,
                CrearNegocioActivity::class.java
            )

            startActivity(intent)
        }

    }

    override fun onResume() {
        super.onResume()

        cargarNegocios()
    }

    private fun cargarNegocios() {

        val rvNegocios = findViewById<RecyclerView>(R.id.rvNegocios)
        val tvTotalNegocios = findViewById<TextView>(R.id.tvTotalNegocios)

        Log.d("CLAP_API", "Entrando en cargarNegocios")

        //inicia una corrutina asociada a nuestra actividad, sin bloquear la interfaz
        lifecycleScope.launch {
            try {
                val negocios =
                    RetrofitClient.negocioApi.obtenerNegocios()//realiza el GET a /api/negocios mediante retrofit

                tvTotalNegocios.text = "(${negocios.size})"

                val adaptador = NegocioAdapter(
                    negocios = negocios,

                    onDetalleClick = { negocio ->

                        val intent = Intent(
                            this@MainActivity,
                            DetalleNegocioActivity::class.java
                        )

                        intent.putExtra("idNegocio", negocio.idNegocio ?: -1)

                        startActivity(intent)
                    },

                    onEditarClick = { negocio ->

                        val intent = Intent(
                            this@MainActivity,
                            EditarNegocioActivity::class.java
                        )

                        intent.putExtra("idNegocio", negocio.idNegocio ?: -1)

                        startActivity(intent)
                    },

                    onEliminarClick = { negocio ->
                        mostrarDialogoEliminar(negocio)
                    }

                )

                rvNegocios.adapter = adaptador

                Log.d("CLAP_API", "Negocios recibidos: ${negocios.size}")

                for (negocio in negocios) {
                    Log.d("CLAP_API", "Negocio: ${negocio.nombreNegocio}")
                }

            } catch (e: Exception) {
                Log.e("CLAP_API", "Error al obtener negocios", e)

                Toast.makeText(
                    this@MainActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    }

    private fun mostrarDialogoEliminar(negocio: Negocio) {

        val vistaDialogo = layoutInflater.inflate(
            R.layout.dialog_eliminar_negocio,
            null
        )

        val dialogo = MaterialAlertDialogBuilder(this)
            .setView(vistaDialogo)
            .create()

        val tvMensajeEliminar = vistaDialogo.findViewById<TextView>(
            R.id.tvMensajeEliminar
        )

        tvMensajeEliminar.text = getString(
            R.string.dialog_delete_message,
            negocio.nombreNegocio
        )

        val btnCancelar = vistaDialogo.findViewById<MaterialButton>(
            R.id.btnCancelar
        )

        val btnEliminar = vistaDialogo.findViewById<MaterialButton>(
            R.id.btnEliminar
        )

        btnCancelar.setOnClickListener {
            dialogo.dismiss()
        }

        btnEliminar.setOnClickListener {
            dialogo.dismiss()
            eliminarNegocio(negocio)
        }

        dialogo.show()
    }

    private fun eliminarNegocio(negocio: Negocio) {

        val idNegocio = negocio.idNegocio ?: return

        lifecycleScope.launch {
            try {
                val respuesta = RetrofitClient.negocioApi
                    .eliminarNegocio(idNegocio)

                if (respuesta.isSuccessful) {

                    Log.d("CLAP_API", "Negocio eliminado correctamente")

                    Toast.makeText(
                        this@MainActivity,
                        "Negocio eliminado correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    cargarNegocios()

                } else {

                    Log.e("CLAP_API", "Error al eliminar: ${respuesta.code()}")

                    Toast.makeText(
                        this@MainActivity,
                        "Error al eliminar el negocio",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Log.e("CLAP_API", "Error al eliminar el negocio", e)

                Toast.makeText(
                    this@MainActivity,
                    "No se ha podido eliminar el negocio",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}