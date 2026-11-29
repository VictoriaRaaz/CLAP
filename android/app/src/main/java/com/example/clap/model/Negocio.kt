package com.example.clap.model

data class Negocio(
    val idNegocio: Int?,
    val nombreNegocio: String,
    val descripcion: String?,
    val direccion: String?,
    val telefono: String?,
    val web: String?,
    val horario: String?,
    val parking: Boolean?,
    val accesoPmr: Boolean?,
    val imagenPortada: String?,
    val longitud: Double?,
    val latitud: Double?,

    val categorias: List<Categoria>? = null
)