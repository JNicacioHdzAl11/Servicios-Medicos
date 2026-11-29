package com.example.servicios_medicos.presentador

import android.content.Context
import com.example.servicios_medicos.Data.dataConfigDoctoraRespuestaJM
import com.example.servicios_medicos.Data.dataOperacionDoctoraJM
import com.example.servicios_medicos.modelo.clsConfigDoctoraModeloJM
import com.example.servicios_medicos.modelo.clsInicioDoctoraModeloJM
import com.example.servicios_medicos.vista.CedulaFirmaDoctoraFragmentJM
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsCedulaFirmaDoctoraPresentadorJM(
    private val vista: CedulaFirmaDoctoraFragmentJM,
    context: Context
) {

    private val modelo = clsConfigDoctoraModeloJM()
    private val modeloInicio = clsInicioDoctoraModeloJM()

    private val prefs = context.applicationContext.getSharedPreferences(
        "config_doctora_jm",
        Context.MODE_PRIVATE
    )

    private var solicitud: Call<dataConfigDoctoraRespuestaJM>? = null
    private var solicitudGuardar: Call<dataOperacionDoctoraJM>? = null
    private var jobCargaBd: Job? = null

    fun cargarDatos(tokenSesion: String? = null) {
        val cedulaLocal = prefs.getString("cedula_profesional", "").orEmpty()
        val firmaLocal = prefs.getString("firma_digital", "").orEmpty()
        vista.mostrarDatosActuales(cedulaLocal, firmaLocal)

        val tokenLimpio = tokenSesion?.trim().orEmpty()
        if (tokenLimpio.isBlank()) {
            return
        }

        jobCargaBd?.cancel()
        jobCargaBd = CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modeloInicio.obtenerInicioDoctora(tokenLimpio)
                val cuerpo = respuesta.body()
                val doctora = cuerpo?.data?.doctora

                if (respuesta.isSuccessful && cuerpo?.status == true && doctora != null) {
                    val cedulaBd = doctora.cedula.orEmpty().trim()
                    val firmaBd = doctora.firma.orEmpty().trim()

                    val cedulaFinal = cedulaBd.ifBlank { cedulaLocal }
                    val firmaFinal = firmaBd.ifBlank { cedulaBd.ifBlank { firmaLocal } }

                    prefs.edit()
                        .putString("cedula_profesional", cedulaFinal)
                        .putString("firma_digital", firmaFinal)
                        .apply()

                    vista.mostrarDatosActuales(cedulaFinal, firmaFinal)
                }
            } catch (_: Exception) {
                // Mantiene los valores locales si no hay conexión
            }
        }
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
        solicitudGuardar?.cancel()
        solicitudGuardar = modelo.guardarCedulaFirma(token.trim(), cedulaLimpia, firmaLimpia).apply {
            enqueue(object : Callback<dataOperacionDoctoraJM> {
                override fun onResponse(
                    call: Call<dataOperacionDoctoraJM>,
                    response: Response<dataOperacionDoctoraJM>
                ) {
                    vista.mostrarCargando(false)
                    val cuerpo = response.body()
                    if (response.isSuccessful && cuerpo?.status == true) {
                        prefs.edit()
                            .putString("cedula_profesional", cedulaLimpia)
                            .putString("firma_digital", firmaLimpia)
                            .apply()
                        vista.mostrarCedulaFirmaGuardada()
                    } else {
                    vista.mostrarError(
                        cuerpo?.message?.takeIf { it.isNotBlank() }
                            ?: "No se pudo guardar la cédula y firma en la base de datos (HTTP ${response.code()})."
                    )
                }

                }

                override fun onFailure(call: Call<dataOperacionDoctoraJM>, t: Throwable) {
                    if (call.isCanceled) return
                    vista.mostrarCargando(false)
                    vista.mostrarError("Revisa tu conexión a internet e intenta de nuevo.")
                }
            })
        }
    }

    fun cancelar() {
        solicitud?.cancel()
        solicitudGuardar?.cancel()
        jobCargaBd?.cancel()
    }
}