package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.modelo.clsExpedienteMedicoAlumModeloJM
import com.example.servicios_medicos.vista.expedienteAlumnoJ
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsExpedienteAlumPresentadorJM(private val vista: expedienteAlumnoJ) {

    private val modelo = clsExpedienteMedicoAlumModeloJM()

    fun cargarDatosExpediente(token: String, matricula: String) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respExp = modelo.obtenerExpedientePorMatricula(token, matricula)
                val bodyExp = respExp.body()
                val contenedor = bodyExp?.data

                if (respExp.isSuccessful && bodyExp != null && bodyExp.status && contenedor?.expediente != null) {
                    vista.mostrarDatosExpediente(contenedor.expediente, contenedor.historialConsultas)

                    val recientes = if (contenedor.historialConsultas.size > 2) {
                        contenedor.historialConsultas.subList(0, 2)
                    } else {
                        contenedor.historialConsultas
                    }
                    vista.mostrarConsultasRecientes(recientes)
                } else {
                    val msg = bodyExp?.message ?: "No se pudo cargar el expediente (${respExp.code()})"
                    vista.mostrarError(msg)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error de conexión: " + e.localizedMessage)
            } finally {
                vista.mostrarCargando(false)
            }
        }
    }
}