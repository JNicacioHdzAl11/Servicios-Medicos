package com.example.servicios_medicos.Data

import com.google.gson.annotations.SerializedName

data class dataCrearCuentaC(
    val nombre: String,
    val matricula: String,
    val correo: String,
    val contrasena: String,
    val confirmar_contrasena: String,
    val id_area: Int,
    val id_grupo: Int,
    val id_cuatrimestre: Int,
    val telefono: String? = null,
    val curp: String? = null,
    val nss: String? = null,
    val edad: Int? = null,
    val sexo: String? = null,
    val tipo_sangre: String? = null,
    val peso: String? = null,
    val talla: String? = null,
    val alergias: String? = null,
    val enfermedades: String? = null,
    val antecedentes: String? = null,
    val revision_ocular: String? = null,
    val motivo_consulta: String? = null
)

data class dataCrearCuentaRespuestaC(

    @SerializedName("status")
    val estado: Boolean = false,

    @SerializedName("message")
    val mensaje: String = ""
)