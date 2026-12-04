package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.modelo.clsExpedienteAlumnoModeloJN
import com.example.servicios_medicos.vista.expedienteAlumnoJ
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsExpedienteAlumPresentadorJM(private val vista: expedienteAlumnoJ) {

    private val modelo = clsExpedienteAlumnoModeloJN()

    fun cargarDatosExpediente(token: String) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respExp = modelo.obtenerExpediente(token)
                val bodyExp = respExp.body()

                var contenedor = bodyExp?.data
                var expedienteActual = contenedor?.expediente

                if (respExp.isSuccessful && bodyExp != null && bodyExp.status && expedienteActual != null) {
                    vista.mostrarDatosExpediente(expedienteActual, contenedor?.ultimaSolicitud)
                } else {
                    var msg = "No se pudo cargar el expediente (${respExp.code()})"
                    if (bodyExp != null && bodyExp.message.isNotEmpty()) {
                        msg = bodyExp.message
                    }
                    vista.mostrarError(msg)
                }

                val respHist = modelo.obtenerHistorialConsultas(token)
                val bodyHist = respHist.body()
                if (respHist.isSuccessful && bodyHist != null && bodyHist.status) {
                    val lista = bodyHist.data
                    var recientes = lista
                    if (lista.size > 2) {
                        recientes = lista.subList(0, 2)
                    }
                    vista.mostrarConsultasRecientes(recientes)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar expediente: " + e.localizedMessage)
            } finally {
                vista.mostrarCargando(false)
            }
        }
    }
}