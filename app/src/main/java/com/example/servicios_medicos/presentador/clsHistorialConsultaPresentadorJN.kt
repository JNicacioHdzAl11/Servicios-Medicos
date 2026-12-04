package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.modelo.clsHistorialConsultaModeloJN
import com.example.servicios_medicos.vista.HistorialConsultaJN
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsHistorialConsultaPresentadorJN(private val vista: HistorialConsultaJN) {

    private val modelo = clsHistorialConsultaModeloJN()

    fun cargarHistorialConsultas(token: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val resp = modelo.obtenerHistorialConsultas(token)
                val body = resp.body()

                if (resp.isSuccessful && body != null && body.status) {
                    vista.mostrarHistorial(body.data)
                } else {
                    var msg = "Error al cargar el historial (${resp.code()})"
                    if (body != null) {
                        val mensajeServidor = body.message
                        if (mensajeServidor != null && mensajeServidor.isNotEmpty()) {
                            msg = mensajeServidor
                        } else {
                            msg = "No se pudo obtener el historial"
                        }
                    }
                    vista.mostrarMensaje(msg)
                }
            } catch (e: Exception) {
                vista.mostrarMensaje("Error al cargar historial: " + e.localizedMessage)
            }
        }
    }
}