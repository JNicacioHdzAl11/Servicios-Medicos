package com.example.servicios_medicos.Data

import com.google.gson.annotations.SerializedName

data class DoctoraPerfilJM(
    @SerializedName("nombre_completo")
    val nombreCompleto: String? = null,
    val cedula: String? = null,
    val firma: String? = null,
    val correo: String? = null
)

data class ResumenConsultasDoctoraJM(
    @SerializedName("en_espera")
    val enEspera: Int = 0,
    @SerializedName("citas_hoy")
    val citasHoy: Int = 0,
    @SerializedName("atendidas_hoy")
    val atendidasHoy: Int = 0
)

data class ConsultaEsperaDoctoraJM(
    val matricula: String = "",
    @SerializedName("nombre_alumno")
    val nombreAlumno: String = "",
    val fecha: String = "",
    val hora: String = "",
    @SerializedName("hora_signos")
    val horaSignos: String? = null,
    val motivo: String = "",
    val presion: String? = null,
    val temperatura: String? = null,
    @SerializedName("frecuencia_cardiaca")
    val frecuenciaCardiaca: String? = null,
    @SerializedName("saturacion_oxigeno")
    val saturacionOxigeno: String? = null
)

data class ProximaConsultaDoctoraJM(
    @SerializedName("id_cita")
    val idCita: Int = 0,
    val matricula: String = "",
    val fecha: String = "",
    val hora: String = "",
    val motivo: String = "",
    val consultorio: String? = null,
    val estado: String = "",
    @SerializedName("nombre_alumno")
    val nombreAlumno: String = "",
    @SerializedName("tiene_signos")
    val tieneSignos: Int = 0
)

data class InicioDoctoraDataJM(
    val doctora: DoctoraPerfilJM? = null,
    val resumen: ResumenConsultasDoctoraJM? = null,
    @SerializedName("consultas_en_espera")
    val consultasEnEspera: List<ConsultaEsperaDoctoraJM> = emptyList(),
    @SerializedName("proximas_consultas")
    val proximasConsultas: List<ProximaConsultaDoctoraJM> = emptyList()
)

data class dataInicioDoctoraJM(
    val status: Boolean? = null,
    val data: InicioDoctoraDataJM? = null,
    val message: String? = null
)