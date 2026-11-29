package com.example.servicios_medicos.presentador

import android.content.Context
import com.example.servicios_medicos.Data.ConsultaEsperaDoctoraJM
import com.example.servicios_medicos.Data.ProximaConsultaDoctoraJM
import com.example.servicios_medicos.Data.dataInicioDoctoraJM
import com.example.servicios_medicos.modelo.clsInicioDoctoraModeloJM
import com.example.servicios_medicos.vista.InicioDoctoraFragmentJM
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsInicioDoctoraPresentadorJM(
    private val vista: InicioDoctoraFragmentJM,
    context: Context
) {
    private val modelo = clsInicioDoctoraModeloJM()
    private val prefs = context.applicationContext.getSharedPreferences(
        "config_doctora_jm",
        Context.MODE_PRIVATE
    )
    private var token = ""
    private var listaEsperaRestante: MutableList<ConsultaEsperaDoctoraJM> = mutableListOf()
    private var listaProximas: MutableList<ProximaConsultaDoctoraJM> = mutableListOf()
    private var citasHoyActual: Int = 0
    private var atendidasHoyActual: Int = 0

    fun iniciarPantalla(tokenSesion: String?) {
        vista.mostrarFechaHoy(modelo.obtenerFechaHoy())
        val cedulaLocal = prefs.getString("cedula_profesional", "").orEmpty()
        if (cedulaLocal.isNotBlank()) {
            vista.mostrarEncabezadoDoctora(
                modelo.armarSaludo(""),
                modelo.formatearCedula(cedulaLocal),
                modelo.obtenerFechaHoy()
            )
        }
        if (!tokenSesion.isNullOrEmpty()) {
            token = tokenSesion
        } else {
            vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
        }
    }

    fun cargarInicioDoctora() {
        if (token.isEmpty()) {
            return
        }
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modelo.obtenerInicioDoctora(token)
                if (!vista.isAdded || vista.view == null) {
                    return@launch
                }
                val datos = respuesta.body()
                if (respuesta.isSuccessful && datos != null && datos.status == true) {
                    mostrarDatos(datos)
                } else if (respuesta.code() == 401) {
                    vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
                } else {
                    vista.mostrarError(
                        datos?.message?.takeIf { it.isNotBlank() }
                            ?: "No pudimos cargar el panel de la doctora. Intenta de nuevo."
                    )
                }
            } catch (_: Exception) {
                if (vista.isAdded && vista.view != null) {
                    vista.mostrarError("Revisa tu conexión a internet e intenta de nuevo.")
                }
            }
        }
    }

    fun terminarConsultaActual() {
        val actual = listaEsperaRestante.firstOrNull()
        if (actual == null) {
            vista.mostrarError("No hay pacientes en espera por atender.")
            return
        }
        if (token.isEmpty()) {
            vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val ok = modelo.marcarCitaCompletada(
                    token = token,
                    matricula = actual.matricula,
                    fecha = actual.fecha,
                    hora = actual.hora,
                    estado = "Completada"
                )
                if (!vista.isAdded || vista.view == null) {
                    return@launch
                }
                if (ok) {
                    listaEsperaRestante.removeAt(0)
                    atendidasHoyActual += 1
                    renderizarEstadoActual()
                    cargarInicioDoctora()
                } else {
                    vista.mostrarError("No se pudo actualizar el estado de la cita a Completada.")
                }
            } catch (_: Exception) {
                if (vista.isAdded && vista.view != null) {
                    vista.mostrarError("Revisa tu conexión a internet e intenta de nuevo.")
                }
            }
        }
    }

    private fun mostrarDatos(datos: dataInicioDoctoraJM) {
        val contenido = datos.data ?: return

        val cedulaLocal = prefs.getString("cedula_profesional", "").orEmpty()
        val doctora = contenido.doctora
        if (doctora != null) {
            val nombreCompleto = doctora.nombreCompleto.orEmpty().trim()
            val saludoBase = modelo.armarSaludo(nombreCompleto).trim()
            val saludoFinal = if (
                nombreCompleto.isNotBlank() &&
                !saludoBase.contains(nombreCompleto, ignoreCase = true)
            ) {
                "Buenos días, $nombreCompleto"
            } else {
                saludoBase
            }
            val cedula = doctora.cedula.orEmpty().ifBlank { cedulaLocal }
            vista.mostrarEncabezadoDoctora(
                saludoFinal,
                modelo.formatearCedula(cedula),
                modelo.obtenerFechaHoy()
            )
        } else if (cedulaLocal.isNotBlank()) {
            vista.mostrarEncabezadoDoctora(
                modelo.armarSaludo(""),
                modelo.formatearCedula(cedulaLocal),
                modelo.obtenerFechaHoy()
            )
        }

        val resumen = contenido.resumen
        citasHoyActual = resumen?.citasHoy ?: 0
        atendidasHoyActual = resumen?.atendidasHoy ?: 0
        listaEsperaRestante = contenido.consultasEnEspera.toMutableList()
        listaProximas = contenido.proximasConsultas.toMutableList()

        renderizarEstadoActual()
    }

    private fun renderizarEstadoActual() {
        vista.mostrarContadores(
            modelo.formatearContador(citasHoyActual),
            modelo.formatearContador(atendidasHoyActual)
        )

        if (listaEsperaRestante.isNotEmpty()) {
            val actual = listaEsperaRestante[0]
            val nombreEspera = actual.nombreAlumno.trim().ifEmpty {
                actual.matricula.trim().ifEmpty { "Paciente en espera" }
            }
            val signosLista = listOfNotNull(
                actual.presion?.takeIf { it.isNotBlank() }?.let { "Presión: $it" },
                actual.temperatura?.takeIf { it.isNotBlank() }?.let { "Temp: $it" },
                actual.frecuenciaCardiaca?.takeIf { it.isNotBlank() }?.let { "FC: $it" },
                actual.saturacionOxigeno?.takeIf { it.isNotBlank() }?.let { "SpO₂: $it" }
            )
            val signos = if (signosLista.isNotEmpty()) {
                signosLista.joinToString(" · ")
            } else {
                "Sin signos vitales registrados"
            }
            vista.mostrarPacienteEnEspera(
                actual.matricula.trim(),
                modelo.obtenerInicialesPaciente(nombreEspera),
                nombreEspera,
                "Fecha: ${actual.fecha.trim()} · Hora: ${actual.hora.trim()}",
                actual.motivo.trim(),
                signos
            )
        } else {
            vista.mostrarPacienteEnEspera(
                "",
                "--",
                "Sin pacientes en espera",
                "Sin matrícula ni hora",
                "No hay consultas en espera por ahora",
                "Sin signos vitales registrados"
            )
        }

        val siguientesEspera = if (listaEsperaRestante.size > 1) {
            listaEsperaRestante.drop(1)
        } else {
            emptyList()
        }

        val prox1 = if (listaProximas.isNotEmpty()) {
            val p1 = listaProximas[0]
            val nombre1 = p1.nombreAlumno.trim().ifEmpty { p1.matricula.trim() }
            "$nombre1 · ${p1.motivo.trim()} · ${p1.hora.trim()}"
        } else if (siguientesEspera.isNotEmpty()) {
            val p1 = siguientesEspera[0]
            val nombre1 = p1.nombreAlumno.trim().ifEmpty { p1.matricula.trim() }
            "$nombre1 · ${p1.motivo.trim()} · ${p1.hora.trim()}"
        } else {
            "Sin próxima consulta"
        }

        val prox2 = if (listaProximas.size > 1) {
            val p2 = listaProximas[1]
            val nombre2 = p2.nombreAlumno.trim().ifEmpty { p2.matricula.trim() }
            "$nombre2 · ${p2.motivo.trim()} · ${p2.hora.trim()}"
        } else if (listaProximas.isEmpty() && siguientesEspera.size > 1) {
            val p2 = siguientesEspera[1]
            val nombre2 = p2.nombreAlumno.trim().ifEmpty { p2.matricula.trim() }
            "$nombre2 · ${p2.motivo.trim()} · ${p2.hora.trim()}"
        } else {
            ""
        }

        vista.mostrarProximasConsultas(prox1, prox2)
    }
}