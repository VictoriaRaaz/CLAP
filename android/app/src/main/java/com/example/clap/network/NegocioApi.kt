package com.example.clap.network

import com.example.clap.model.Negocio
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface NegocioApi {

    @POST("api/negocios")
    suspend fun crearNegocio(
        @Body negocio: Negocio
    ): Response<Negocio>

    @GET("api/negocios") //indica la ruta del endpoint de Spring Boot.
    suspend fun obtenerNegocios(): List<Negocio>

    //@Path: Permite sustituir dinámicamente el parámetro de la URL por el valor que recibe nuestra función.
    @GET("api/negocios/{id}")
    suspend fun obtenerNegocioPorId(
        @Path("id") id: Int
    ): Negocio

    @PUT("api/negocios/{id}")
    suspend fun actualizarNegocio(
        @Path("id") id: Int,
        @Body negocio: Negocio
    ): Response<Negocio>

    @DELETE("api/negocios/{id}")
    suspend fun eliminarNegocio(
        @Path("id") id: Int
    ): Response<Void>

    //Gestión de la relación N:M entre negocios y categorías
    @PUT("api/negocios/{id}/categorias")
    suspend fun actualizarCategoriasDeNegocio(
        @Path("id") id: Int,
        @Body idsCategorias: Set<Int>
    ): Response<Void>
}