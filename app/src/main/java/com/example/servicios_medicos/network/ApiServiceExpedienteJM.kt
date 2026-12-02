package com.example.servicios_medicos.network

import com.example.servicios_medicos.Data.dataExpedienteDoctoraJM
import com.example.servicios_medicos.Data.dataPerfilJN
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiServiceExpedienteJM {

    @GET("expediente/obtener_perfil.php")
    suspend fun obtenerPerfil(
        @Header("Authorization") tokenBearer: String
    ): Response<dataPerfilJN>

    @GET("doctora/expediente_alumno.php")
    suspend fun obtenerExpedienteDoctoraPorMatricula(
        @Header("Authorization") tokenBearer: String,
        @Query("matricula") matricula: String
    ): Response<dataExpedienteDoctoraJM>
}