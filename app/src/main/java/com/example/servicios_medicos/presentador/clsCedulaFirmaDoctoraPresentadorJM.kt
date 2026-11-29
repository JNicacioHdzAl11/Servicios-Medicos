package com.example.servicios_medicos.presentador

import android.content.Context
import com.example.servicios_medicos.Data.dataConfigDoctoraRespuestaJM
import com.example.servicios_medicos.modelo.clsConfigDoctoraModeloJM
import com.example.servicios_medicos.vista.CedulaFirmaDoctoraFragmentJM
import retrofit2.Call

class clsCedulaFirmaDoctoraPresentadorJM(
    private val vista: CedulaFirmaDoctoraFragmentJM,
    context: Context
) {

    private val modelo = clsConfigDoctoraModeloJM()

    private val prefs = context.applicationContext.getSharedPreferences(
        "config_doctora_jm",
        Context.MODE_PRIVATE
    )

    private var solicitud: Call<dataConfigDoctoraRespuestaJM>? = null

    fun cargarDatos() {
        val cedulaGuardada = prefs.getString("cedula_profesional", "").orEmpty()
        val firmaGuardada = prefs.getString("firma_digital", "").orEmpty()
        vista.mostrarDatosActuales(cedulaGuardada, firmaGuardada)
    }

    fun guardar(
        token: String,
        cedula: String,
        firma: String
    ) {
        if (token.isBlank()) {
            vista.mostrarError("Necesitas iniciar sesión")
            return
        }

        val cedulaLimpia = cedula.trim()
        val firmaLimpia = firma.trim()

        if (cedulaLimpia.isBlank() || firmaLimpia.isBlank()) {
            vista.mostrarError("Completa todos los campos")
            return
        }

        if (cedulaLimpia.length < 6) {
            vista.mostrarError("Ingresa una cédula profesional válida (mínimo 6 caracteres)")
            return
        }

        vista.mostrarCargando(true)
        prefs.edit()
            .putString("cedula_profesional", cedulaLimpia)
            .putString("firma_digital", firmaLimpia)
            .apply()
        vista.mostrarCargando(false)
        vista.mostrarCedulaFirmaGuardada()
    }

    fun cancelar() {
        solicitud?.cancel()
    }
}