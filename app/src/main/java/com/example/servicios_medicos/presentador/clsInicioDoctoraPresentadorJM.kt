package com.example.servicios_medicos.presentador

import android.content.Context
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

    fun iniciarPantalla(tokenSesion: String?) { // guarda el token y muestra la fecha de hoy
        token = tokenSesion ?: ""
        if (token.isEmpty()) {
            vista.mostrarMensaje("Tu sesión terminó, vuelve a entrar")
        }
        val fechaHoy = modelo.obtenerFechaHoy()
        vista.mostrarFechaHoy(fechaHoy)
        val cedulaLocal = prefs.getString("cedula_profesional", "").orEmpty()
        if (cedulaLocal.isNotBlank()) {
            vista.mostrarDoctora(
                modelo.armarSaludo(""),
                modelo.formatearCedula(cedulaLocal),
                fechaHoy
            )
        }
    }

    fun cargarDatosInicio() { // pide los datos del panel de la doctora y los manda a la vista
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
                    val contenido = datos.data
                    if (contenido != null) {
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
                            vista.mostrarDoctora(
                                saludoFinal,
                                modelo.formatearCedula(cedula),
                                modelo.obtenerFechaHoy()
                            )
                        }

                        val resumen = contenido.resumen
                        val citasHoy = resumen?.citasHoy ?: 0
                        val atendidasHoy = resumen?.atendidasHoy ?: 0
                        vista.mostrarResumen(
                            modelo.formatearContador(citasHoy),
                            atenciones = modelo.formatearContador(cantidad = atendidasHoy)
                        )

                        val espera = contenido.consultasEnEspera
                        if (espera.isNotEmpty()) {
                            val actual = espera[0]
                            val nombreEspera = actual.nombreAlumno.trim().ifEmpty {
                                actual.matricula.trim().ifEmpty { "Paciente en espera" }
                            }
                            vista.mostrarPacienteEnEspera(
                                actual.matricula.trim(),
                                modelo.obtenerInicialesPaciente(nombreEspera),
                                nombreEspera,
                                "Fecha: ${actual.fecha.trim()} · Hora: ${actual.hora.trim()}",
                                actual.motivo.trim(),
                                modelo.armarSignosVitales(
                                    actual.presion,
                                    actual.temperatura,
                                    actual.frecuenciaCardiaca,
                                    actual.saturacionOxigeno
                                )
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

                        val siguientesEspera = if (espera.size > 1) espera.drop(1) else emptyList()
                        val proximas = contenido.proximasConsultas

                        val prox1 = if (proximas.isNotEmpty()) {
                            val p1 = proximas[0]
                            val nombre1 = p1.nombreAlumno.trim().ifEmpty { p1.matricula.trim() }
                            "$nombre1 · ${p1.motivo.trim()} · ${p1.hora.trim()}"
                        } else if (siguientesEspera.isNotEmpty()) {
                            val p1 = siguientesEspera[0]
                            val nombre1 = p1.nombreAlumno.trim().ifEmpty { p1.matricula.trim() }
                            "$nombre1 · ${p1.motivo.trim()} · ${p1.hora.trim()}"
                        } else {
                            "Sin próxima consulta"
                        }

                        val prox2 = if (proximas.size > 1) {
                            val p2 = proximas[1]
                            val nombre2 = p2.nombreAlumno.trim().ifEmpty { p2.matricula.trim() }
                            "$nombre2 · ${p2.motivo.trim()} · ${p2.hora.trim()}"
                        } else if (proximas.isEmpty() && siguientesEspera.size > 1) {
                            val p2 = siguientesEspera[1]
                            val nombre2 = p2.nombreAlumno.trim().ifEmpty { p2.matricula.trim() }
                            "$nombre2 · ${p2.motivo.trim()} · ${p2.hora.trim()}"
                        } else {
                            ""
                        }

                        vista.mostrarProximasConsultas(prox1, prox2)
                    }
                } else if (respuesta.code() == 401) {
                    vista.mostrarMensaje("Tu sesión terminó, vuelve a entrar")
                } else {
                    vista.mostrarMensaje(
                        datos?.message?.takeIf { it.isNotBlank() }
                            ?: "Error al cargar los datos"
                    )
                }
            } catch (_: Exception) {
                if (vista.isAdded && vista.view != null) {
                    vista.mostrarMensaje("Revisa tu conexión a internet e intenta de nuevo.")
                }
            }
        }
    }

    fun verExpedienteAlumno(matricula: String) { // abre el expediente del alumno seleccionado
        if (matricula.isBlank()) {
            vista.mostrarMensaje("No hay un paciente en espera para ver su expediente.")
            return
        }
        vista.abrirExpediente(matricula)
    }

    fun verConfiguracion() { // abre configuracion
        vista.abrirConfiguracion()
    }
}