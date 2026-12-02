package com.example.servicios_medicos.Data

import com.google.gson.annotations.SerializedName

data class dataExpedienteDoctoraJM(
    @SerializedName("status") val status: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: ExpedienteDoctoraDataJM? = null
)

data class ExpedienteDoctoraDataJM(
    @SerializedName("alumno") val alumno: AlumnoExpedienteRawJM? = null,
    @SerializedName("expediente") val expediente: FichaExpedienteRawJM? = null,
    @SerializedName("historial_consultas") val historialConsultas: List<ConsultaHistorialRawJM> = emptyList(),
    @SerializedName("iniciales") val iniciales: String = "",
    @SerializedName("nombre_paciente") val nombrePaciente: String = "",
    @SerializedName("matricula") val matricula: String = "",
    @SerializedName("edad") val edad: String = "",
    @SerializedName("carrera_grupo") val carreraGrupo: String = "",
    @SerializedName("alergia") val alergia: String = "",
    @SerializedName("tipo_sangre") val tipoSangre: String = "",
    @SerializedName("enfermedades_cronicas") val enfermedadesCronicas: String = "",
    @SerializedName("alergenos_detalle") val alergenosDetalle: String = "",
    @SerializedName("cirugias_previas") val cirugiasPrevias: String = "",
    @SerializedName("tratamiento_habitual") val tratamientoHabitual: String = "",
    @SerializedName("consulta_1") val consulta1: String = "",
    @SerializedName("consulta_2") val consulta2: String = ""
)

data class AlumnoExpedienteRawJM(
    @SerializedName("matricula") val matricula: String = "",
    @SerializedName("nombre_completo") val nombreCompleto: String = "",
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("area") val area: String? = null,
    @SerializedName("cuatrimestre") val cuatrimestre: String? = null,
    @SerializedName("grupo") val grupo: String? = null
)

data class FichaExpedienteRawJM(
    @SerializedName("id_expediente") val idExpediente: Int? = null,
    @SerializedName("curp") val curp: String? = null,
    @SerializedName("nss") val nss: String? = null,
    @SerializedName("edad") val edad: String? = null,
    @SerializedName("sexo") val sexo: String? = null,
    @SerializedName("tipo_sangre") val tipoSangre: String? = null,
    @SerializedName("talla") val talla: String? = null,
    @SerializedName("peso") val peso: String? = null,
    @SerializedName("alergias") val alergias: String? = null,
    @SerializedName("enfermedades") val enfermedades: String? = null,
    @SerializedName("antecedentes") val antecedentes: String? = null,
    @SerializedName("revision_ocular") val revisionOcular: String? = null,
    @SerializedName("motivo_consulta") val motivoConsulta: String? = null
)

data class ConsultaHistorialRawJM(
    @SerializedName("id_consulta") val idConsulta: Int = 0,
    @SerializedName("fecha_consulta") val fechaConsulta: String = "",
    @SerializedName("motivo") val motivo: String? = null,
    @SerializedName("presion") val presion: String? = null,
    @SerializedName("temperatura") val temperatura: String? = null,
    @SerializedName("notas") val notas: String? = null,
    @SerializedName("diagnostico") val diagnostico: String? = null
)