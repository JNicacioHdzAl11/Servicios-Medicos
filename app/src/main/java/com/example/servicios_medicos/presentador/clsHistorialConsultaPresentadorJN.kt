package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.modelo.clsHistorialConsultaModeloJN
import com.example.servicios_medicos.vista.HistorialConsultaJN
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsHistorialConsultaPresentadorJN(
    private val vista: HistorialConsultaJN
) {
    private val modelo = clsHistorialConsultaModeloJN()

    fun cargarHistorialConsultas(token: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = modelo.obtenerHistorialConsultas(token)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val respuesta = response.body()!!
                        if (respuesta.status) {
                            vista.mostrarHistorial(respuesta.data)
                        } else {
                            vista.mostrarMensaje(
                                respuesta.message.ifBlank { "No se pudo obtener el historial" }
                            )
                        }
                    } else {
                        vista.mostrarMensaje("Error al cargar el historial (${response.code()})")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    vista.mostrarMensaje("Error de conexión: ${e.localizedMessage}")
                }
            }
        }
    }
}