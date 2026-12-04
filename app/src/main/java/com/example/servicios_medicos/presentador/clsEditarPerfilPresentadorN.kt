package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.modelo.clsEditarPerfilModeloN
import com.example.servicios_medicos.vista.EditarPerfilAlumnoN
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class clsEditarPerfilPresentadorN(private val vista: EditarPerfilAlumnoN) {

    private val modelo = clsEditarPerfilModeloN()

    fun guardarTelefono(token: String, telefonoTexto: String) {
        val telefonoLimpio = telefonoTexto.trim()

        if (!telefonoLimpio.matches(Regex("[0-9]{10}"))) {
            vista.mostrarErrorTelefono("El teléfono debe tener exactamente 10 dígitos")
            return
        }

        vista.limpiarErrorTelefono()
        vista.mostrarCargando(true)

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modelo.actualizarTelefono(token, telefonoLimpio)
                val cuerpo = respuesta.body()

                var estadoOk = false
                if (cuerpo != null && cuerpo.estado) {
                    estadoOk = true
                }

                if (respuesta.isSuccessful && cuerpo != null && estadoOk) {
                    var msgExito = "Teléfono actualizado correctamente"
                    val mensajeCuerpo = cuerpo.mensaje
                    if (mensajeCuerpo != null && mensajeCuerpo.isNotEmpty()) {
                        msgExito = mensajeCuerpo
                    }
                    vista.mostrarGuardadoExitoso(msgExito)
                } else {
                    var mensaje = "No se pudo actualizar el teléfono"
                    if (cuerpo != null) {
                        val mensajeCuerpo = cuerpo.mensaje
                        if (mensajeCuerpo != null && mensajeCuerpo.isNotEmpty()) {
                            mensaje = mensajeCuerpo
                        }
                    }

                    val errorBody = respuesta.errorBody()
                    if (errorBody != null) {
                        val errorRaw = errorBody.string()
                        if (errorRaw.isNotEmpty()) {
                            try {
                                val jsonError = JSONObject(errorRaw)
                                val msgJson = jsonError.optString("message", "")
                                if (msgJson.isNotEmpty()) {
                                    mensaje = msgJson
                                }
                            } catch (e: Exception) {
                            }
                        }
                    }

                    vista.mostrarError(mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al guardar teléfono: " + e.localizedMessage)
            } finally {
                vista.mostrarCargando(false)
            }
        }
    }
}