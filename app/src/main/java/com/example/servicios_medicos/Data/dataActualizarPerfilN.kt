package com.example.servicios_medicos.Data

import com.google.gson.annotations.SerializedName

data class dataActualizarPerfilN(
    val telefono: String
)

data class dataActualizarPerfilResponseN(
    @SerializedName("status")
    val estado: Boolean = false,
    @SerializedName("message")
    val mensaje: String = ""
)