package com.example.clap.network

import com.example.clap.model.Categoria
import retrofit2.http.GET

interface CategoriaApi {

    @GET("api/categorias")
    suspend fun obtenerCategorias(): List<Categoria>

}