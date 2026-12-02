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

                if (respuesta.isSuccessful && cuerpo?.estado == true) {
                    vista.mostrarGuardadoExitoso(cuerpo.mensaje)
                } else {
                    var mensaje = cuerpo?.mensaje ?: "No se pudo actualizar el teléfono"
                    val errorRaw = respuesta.errorBody()?.string()
                    if (!errorRaw.isNullOrBlank()) {
                        try {
                            mensaje = JSONObject(errorRaw).optString("message", mensaje)
                        } catch (_: Exception) {
                        }
                    }
                    vista.mostrarError(mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error de conexión con el servidor")
            } finally {
                vista.mostrarCargando(false)
            }
        }
    }
}