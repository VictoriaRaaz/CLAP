package com.example.clap.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://127.0.0.1:8080/"

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val negocioApi: NegocioApi = retrofit.create(NegocioApi::class.java)

    val categoriaApi: CategoriaApi = retrofit.create(CategoriaApi::class.java)
}