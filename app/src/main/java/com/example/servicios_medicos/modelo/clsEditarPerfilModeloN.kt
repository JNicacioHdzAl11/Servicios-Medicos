package com.example.servicios_medicos.modelo

import com.example.servicios_medicos.Data.dataActualizarPerfilN
import com.example.servicios_medicos.Data.dataActualizarPerfilResponseN
import com.example.servicios_medicos.network.RetrofitCliente
import retrofit2.Response

class clsEditarPerfilModeloN {

    suspend fun actualizarTelefono(
        token: String,
        telefono: String
    ): Response<dataActualizarPerfilResponseN> {
        val request = dataActualizarPerfilN(telefono)
        return RetrofitCliente.apiExpediente.actualizarDatosAlumno("Bearer $token", request)
    }
}