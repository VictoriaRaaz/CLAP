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

class CrearNegocioViewModel : ViewModel() {

    private val _categoriasSeleccionadas = MutableStateFlow<List<Categoria>>(emptyList())
    val categoriasSeleccionadas = _categoriasSeleccionadas.asStateFlow()

    private val _categoriasDisponibles = MutableStateFlow<List<Categoria>?>(null)
    val categoriasDisponibles = _categoriasDisponibles.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _creandoNegocio = MutableStateFlow(false)
    val creandoNegocio = _creandoNegocio.asStateFlow()

    private val _resultadoCreacion = MutableStateFlow<String?>(null)
    val resultadoCreacion = _resultadoCreacion.asStateFlow()

    fun obtenerCategoriasDisponibles() {

        viewModelScope.launch {

            try {

                val todasCategorias =
                    RetrofitClient.categoriaApi.obtenerCategorias()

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

    fun crearNegocio(nuevoNegocio: Negocio) {

        if (_creandoNegocio.value || _resultadoCreacion.value != null) {
            return
        }

        val idsCategorias = _categoriasSeleccionadas.value
            .mapNotNull { it.idCategoria }
            .toSet()

        _creandoNegocio.value = true

        var negocioCreadoCorrectamente = false

        viewModelScope.launch {

            try {

                val respuestaNegocio = RetrofitClient.negocioApi
                    .crearNegocio(nuevoNegocio)

                if (respuestaNegocio.isSuccessful) {

                    negocioCreadoCorrectamente = true

                    val negocioCreado = respuestaNegocio.body()

                    val idNegocio = negocioCreado?.idNegocio

                    Log.d("CLAP_API", "Negocio creado correctamente")
                    Log.d("CLAP_API", "ID generado: $idNegocio")

                    if (idNegocio == null) {

                        _resultadoCreacion.value =
                            "Negocio creado, pero no se ha recuperado su ID"

                        return@launch
                    }

                    val respuestaCategorias = RetrofitClient.negocioApi
                        .actualizarCategoriasDeNegocio(idNegocio, idsCategorias)

                    if (respuestaCategorias.isSuccessful) {

                        Log.d("CLAP_API", "Categorías asociadas correctamente")

                        _resultadoCreacion.value =
                            "Negocio creado correctamente"

                    } else {

                        Log.e(
                            "CLAP_API",
                            "Error al asociar categorías: ${respuestaCategorias.code()}"
                        )

                        _resultadoCreacion.value =
                            "Negocio creado, pero error al asociar categorías"
                    }

                } else {

                    Log.e(
                        "CLAP_API",
                        "Error al crear: ${respuestaNegocio.code()}"
                    )

                    _mensaje.value = "Error al crear el negocio"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("CLAP_API", "Error durante la creación del negocio", e)

                if (negocioCreadoCorrectamente) {

                    _resultadoCreacion.value =
                        "Negocio creado, pero error al asociar categorías"

                } else {

                    _mensaje.value =
                        "No se ha podido confirmar la creación del negocio"
                }

            } finally {

                _creandoNegocio.value = false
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