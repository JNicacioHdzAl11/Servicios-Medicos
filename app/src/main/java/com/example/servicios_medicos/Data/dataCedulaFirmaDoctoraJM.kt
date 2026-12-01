package com.example.servicios_medicos.Data

import com.google.gson.annotations.SerializedName

data class dataCedulaFirmaDoctoraJM(
    @SerializedName("cedula")
    val cedulaProfesional: String = "",
    @SerializedName("firma_digital")
    val firmaDigital: String = ""
)