package com.lmw.threadslite.models

import com.google.gson.annotations.SerializedName

data class Publicaciones(
    @SerializedName("publi_id")
    val publiId: Int? = null,

    @SerializedName("titulo")
    val titulo: String,

    @SerializedName("contenido")
    val contenido: String,

    @SerializedName("usuario_id")   // 🔥 aquí estaba el fallo
    val usuarioId: Int? = null,

    @SerializedName("url_imagen")
    val url: String? = null,

    @SerializedName("nombre_usuario")
    val nombreUsuario: String? = null
)



data class Usuario(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("nombre_usuario") val nombre_usuario: String,
    @SerializedName("contraseña") val password: String
)

