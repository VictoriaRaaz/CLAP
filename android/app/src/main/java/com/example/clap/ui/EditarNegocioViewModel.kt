package com.example.clap.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clap.model.Categoria
import com.example.clap.model.Negocio
import com.example.clap.network.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EditarNegocioViewModel : ViewModel() {

    private val _negocio = MutableStateFlow<Negocio?>(null)
    val negocio = _negocio.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _categoriasSeleccionadas = MutableStateFlow<List<Categoria>>(emptyList())
    val categoriasSeleccionadas = _categoriasSeleccionadas.asStateFlow()

    private val _categoriasDisponibles = MutableStateFlow<List<Categoria>?>(null)
    val categoriasDisponibles = _categoriasDisponibles.asStateFlow()

    private val _guardadoCorrectamente = MutableStateFlow(false)
    val guardadoCorrectamente = _guardadoCorrectamente.asStateFlow()

    fun cargarNegocio(idNegocio: Int) {

        viewModelScope.launch {

            try {
                //Recupera el negocio
                _negocio.value = RetrofitClient.negocioApi.obtenerNegocioPorId(idNegocio)

                //Inicializa las categorías seleccionadas del negocio
                _categoriasSeleccionadas.value = _negocio.value?.categorias.orEmpty()

                Log.d(
                    "CLAP_API",
                    "Negocio a editar: ${_negocio.value?.nombreNegocio}"
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _mensaje.value = "Error al recuperar el negocio"

                Log.e("CLAP_API", "Error al recuperar el negocio", e)
            }
        }
    }

    fun obtenerCategoriasDisponibles() {

        viewModelScope.launch {

            try {

                val todasCategorias = RetrofitClient.categoriaApi.obtenerCategorias()

                _categoriasDisponibles.value = todasCategorias.filter { categoria ->

                        _categoriasSeleccionadas.value.none {
                            it.idCategoria == categoria.idCategoria
                        }
                    }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _mensaje.value = "Error al recuperar las categorías"

                Log.e(
                    "CLAP_API",
                    "Error al recuperar las categorías",
                    e
                )
            }
        }
    }

    fun guardarCambios(negocioActualizado: Negocio) {

        val idNegocio = negocioActualizado.idNegocio ?: return

        val idsCategorias = _categoriasSeleccionadas.value.mapNotNull {
            it.idCategoria
        }.toSet()

        viewModelScope.launch {

            try {

                val respuestaNegocio = RetrofitClient.negocioApi.actualizarNegocio(idNegocio, negocioActualizado)

                if (respuestaNegocio.isSuccessful) {

                    Log.d("CLAP_API", "Negocio actualizado correctamente")

                    val respuestaCategorias = RetrofitClient.negocioApi.actualizarCategoriasDeNegocio(idNegocio, idsCategorias)

                    if (respuestaCategorias.isSuccessful) {

                        Log.d("CLAP_API", "Categorías actualizadas correctamente")

                        _guardadoCorrectamente.value = true

                    } else {

                        _mensaje.value = "Negocio actualizado, pero error al guardar categorías"

                        Log.e("CLAP_API", "Error al actualizar categorías")
                    }

                } else {

                    _mensaje.value = "Error al actualizar el negocio"

                    Log.e("CLAP_API", "Error al actualizar el negocio")
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _mensaje.value = "No se ha podido completar el guardado"

                Log.e("CLAP_API", "Error al guardar los cambios", e)
            }
        }
    }

    fun addCategoria(categoria: Categoria) {

        if (_categoriasSeleccionadas.value.none {
                it.idCategoria == categoria.idCategoria
            }) {

            _categoriasSeleccionadas.value = _categoriasSeleccionadas.value + categoria
        }
    }

    fun eliminarCategoria(categoria: Categoria) {

        _categoriasSeleccionadas.value = _categoriasSeleccionadas.value.filter {
            it.idCategoria != categoria.idCategoria
        }
    }

    fun limpiarCategoriasDisponibles() {

        _categoriasDisponibles.value = null
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}