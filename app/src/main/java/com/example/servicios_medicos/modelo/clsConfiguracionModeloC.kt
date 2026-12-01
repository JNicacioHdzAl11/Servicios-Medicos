package com.example.servicios_medicos.modelo

import com.example.servicios_medicos.Data.dataActualizarContrasenaC
import com.example.servicios_medicos.Data.dataContactoEmergenciaC
import com.example.servicios_medicos.Data.dataOperacionRespuestaC
import com.example.servicios_medicos.Data.dataPerfilRespuestaC
import com.example.servicios_medicos.Data.dataPreferenciasConfiguracionC
import com.example.servicios_medicos.network.RetrofitCliente
import retrofit2.Call

class clsConfiguracionModeloC {

    fun obtenerConfiguracion(token: String): Call<dataPerfilRespuestaC> {
        return RetrofitCliente.apiConfiguracionC.obtenerConfiguracion("Bearer $token")
    }

    fun actualizarContrasena(
        token: String,
        actual: String,
        nueva: String,
        confirmar: String
    ): Call<dataOperacionRespuestaC> {
        val datos = dataActualizarContrasenaC(
            contrasenaActual = actual,
            contrasenaNueva = nueva,
            confirmarContrasena = confirmar
        )
        return RetrofitCliente.apiConfiguracionC.actualizarContrasena(
            "Bearer $token",
            datos
        )
    }

    fun guardarContacto(
        token: String,
        nombreContacto: String,
        parentesco: String,
        telefonoContacto: String
    ): Call<dataOperacionRespuestaC> {
        val datos = dataContactoEmergenciaC(
            nombreContacto = nombreContacto,
            parentesco = parentesco,
            telefonoContacto = telefonoContacto
        )
        return RetrofitCliente.apiConfiguracionC.guardarContacto(
            "Bearer $token",
            datos
        )
    }

    fun guardarPreferencias(
        token: String,
        recordatoriosCitas: Boolean,
        avisosCampanias: Boolean
    ): Call<dataOperacionRespuestaC> {
        val datos = dataPreferenciasConfiguracionC(
            recordatoriosCitas = recordatoriosCitas,
            avisosCampanias = avisosCampanias
        )
        return RetrofitCliente.apiConfiguracionC.guardarPreferencias(
            "Bearer $token",
            datos
        )
    }
}