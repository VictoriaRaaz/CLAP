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

class DetalleNegocioViewModel : ViewModel() {

    //utilizamos Negocio? porque inicialmente no hemos recuperado ningún negocio del backend
    private val _negocio = MutableStateFlow<Negocio?>(null)
    val negocio = _negocio.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarNegocio(idNegocio: Int) {

        viewModelScope.launch {

            _error.value = null

            try {
                _negocio.value = RetrofitClient.negocioApi.obtenerNegocioPorId(idNegocio)

                Log.d("CLAP_API", "Negocio: ${_negocio.value?.nombreNegocio}")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _error.value = "Error al obtener los datos del negocio"

                Log.e("CLAP_API", "Error al obtener el negocio", e)
            }
        }
    }

}