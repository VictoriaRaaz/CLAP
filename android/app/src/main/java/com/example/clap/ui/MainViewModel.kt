package com.example.clap.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clap.model.Negocio
import com.example.clap.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _negocios = MutableStateFlow<List<Negocio>>(emptyList())
    val negocios = _negocios.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    fun cargarNegocios() {

        viewModelScope.launch {
            try {
                val listaNegocios = RetrofitClient.negocioApi
                    .obtenerNegocios()

                _negocios.value = listaNegocios

                Log.d("CLAP_API", "Negocios recibidos: ${listaNegocios.size}")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _mensaje.value = "Error al obtener los negocios"

                Log.e("CLAP_API", "Error al obtener negocios", e)
            }
        }
    }

    fun eliminarNegocio(idNegocio: Int) {

        viewModelScope.launch {
            try {
                val respuesta = RetrofitClient.negocioApi
                    .eliminarNegocio(idNegocio)

                if (respuesta.isSuccessful) {

                    _mensaje.value = "Negocio eliminado correctamente"

                    cargarNegocios()

                } else {

                    _mensaje.value = "Error al eliminar el negocio"

                    Log.e("CLAP_API", "Error al eliminar: ${respuesta.code()}")
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _mensaje.value = "No se ha podido eliminar el negocio"

                Log.e("CLAP_API", "Error al eliminar el negocio", e)
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

}