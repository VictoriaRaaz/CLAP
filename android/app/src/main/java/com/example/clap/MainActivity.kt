package com.example.clap

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView
import com.example.clap.adapter.NegocioAdapter
import com.example.clap.model.Negocio
import com.example.clap.ui.MainViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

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
            val intent = Intent(this, CrearNegocioActivity::class.java)

            startActivity(intent)
        }

        observarNegocios()
        observarMensajes()

    }

    override fun onResume() {
        super.onResume()

        viewModel.cargarNegocios()
    }

    private fun mostrarNegocios(negocios: List<Negocio>) {

        val rvNegocios = findViewById<RecyclerView>(R.id.rvNegocios)
        val tvTotalNegocios = findViewById<TextView>(R.id.tvTotalNegocios)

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

        viewModel.eliminarNegocio(idNegocio)

    }

    //Observadores del ViewModel
    private fun observarNegocios() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.negocios.collect { negocios ->

                    Log.d("CLAP_API", "Negocios observados: ${negocios.size}")

                    mostrarNegocios(negocios)

                }
            }
        }
    }

    private fun observarMensajes() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.mensaje.collect { mensaje ->

                    //comprobamos que el mensaje no sea nulo
                    if (mensaje != null) {
                        //mostramos el toast
                        Toast.makeText(
                            this@MainActivity,
                            mensaje,
                            Toast.LENGTH_SHORT
                        ).show()
                        //y luego, limpiamos el mensaje
                        viewModel.limpiarMensaje()
                    }
                }
            }
        }
    }

}