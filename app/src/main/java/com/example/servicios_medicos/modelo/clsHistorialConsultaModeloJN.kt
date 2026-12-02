package com.example.servicios_medicos.modelo

import com.example.servicios_medicos.Data.dataHistorialConsultasResponseJ
import com.example.servicios_medicos.network.RetrofitCliente
import retrofit2.Response

class clsHistorialConsultaModeloJN {

    suspend fun obtenerHistorialConsultas(token: String): Response<dataHistorialConsultasResponseJ> {
        return RetrofitCliente.apiExpediente.obtenerHistorialConsultas("Bearer $token")
    }
}