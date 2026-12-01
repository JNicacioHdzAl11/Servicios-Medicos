package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.Data.ConsultaHistorialRawJM
import com.example.servicios_medicos.Data.ExpedienteDoctoraDataJM
import com.example.servicios_medicos.modelo.clsExpedienteMedicoAlumModeloJM
import com.example.servicios_medicos.vista.ExpedienteMedicoAlumActivityJM
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsExpedienteMedicoAlumPresentadorJM(private val vista: ExpedienteMedicoAlumActivityJM) {
    private val modelo = clsExpedienteMedicoAlumModeloJM()
    private var token = ""
    private var matricula = ""
    private var consultasRecientes: List<Any> = emptyList()

    fun iniciarPantalla(tokenSesion: String?, matriculaAlumno: String?) {
        if (!tokenSesion.isNullOrEmpty()) {
            token = tokenSesion
        } else {
            vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
        }
        if (!matriculaAlumno.isNullOrEmpty()) {
            matricula = matriculaAlumno
        }
    }

    fun cargarExpediente() {
        cargarExpedienteMedico()
    }

    fun cargarExpedienteMedico() {
        if (token.isEmpty()) {
            vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
            return
        }
        if (matricula.isEmpty()) {
            vista.mostrarError("No se recibió la matrícula del alumno.")
            return
        }
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modelo.obtenerExpedienteDoctoraPorMatricula(token, matricula)
                val cuerpo = respuesta.body()
                if (respuesta.isSuccessful && cuerpo != null) {
                    if (cuerpo.status && cuerpo.data != null) {
                        mostrarDatosDoctora(cuerpo.data)
                    } else {
                        vista.mostrarError(
                            cuerpo.message.ifBlank { "No se encontraron datos del expediente." }
                        )
                    }
                } else if (respuesta.code() == 401) {
                    vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
                } else {
                    val errRaw = runCatching { respuesta.errorBody()?.string()?.trim().orEmpty() }.getOrDefault("")
                    val errDetalle = if (errRaw.isNotEmpty()) errRaw.take(160) else "sin cuerpo de error"
                    vista.mostrarError("HTTP ${respuesta.code()} · mat='$matricula' · $errDetalle")
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar expediente: ${e.localizedMessage ?: "revisa tu conexión"}")
            }
        }
    }

    fun obtenerMatriculaActual(): String = matricula

    fun obtenerConsultasRecientes(): List<Any> = consultasRecientes

    private fun mostrarDatosDoctora(d: ExpedienteDoctoraDataJM) {
        try {
            val alumno = d.alumno
            val exp = d.expediente

            val matValor = alumno?.matricula.orEmpty().trim().ifEmpty { matricula }
            if (matValor.isNotEmpty()) {
                matricula = matValor
            }

            val nombre = alumno?.nombreCompleto.orEmpty().trim().ifEmpty {
                if (matricula.isNotEmpty()) "Alumno $matricula" else "Expediente del alumno"
            }

            val iniciales = modelo.armarIniciales(nombre)

            val edadTexto = exp?.edad.orEmpty().trim()
            val edadNum = edadTexto.toIntOrNull() ?: 0
            val textoMatricula = if (edadTexto.isNotEmpty() && edadNum == 0) {
                if (matricula.isNotEmpty()) "Matrícula $matricula · $edadTexto" else edadTexto
            } else {
                modelo.formatearMatriculaEdad(matricula, edadNum)
            }

            val area = alumno?.area.orEmpty().trim()
            val cuatri = alumno?.cuatrimestre.orEmpty().trim()
            val grupo = alumno?.grupo.orEmpty().trim()
            val gradoGrupo = listOfNotNull(
                cuatri.takeIf { it.isNotEmpty() }?.let { "${it}°" },
                grupo.takeIf { it.isNotEmpty() }
            ).joinToString(" ")
            val carreraGrupoRaw = listOfNotNull(
                area.takeIf { it.isNotEmpty() },
                gradoGrupo.takeIf { it.isNotEmpty() }
            ).joinToString(" · ")
            val carreraGrupo = modelo.resolverTexto(carreraGrupoRaw, "Carrera no especificada")

            val alergiaRaw = exp?.alergias.orEmpty().trim()
            val alertaAlergia = if (
                alergiaRaw.isNotEmpty() &&
                !alergiaRaw.equals("ninguna", ignoreCase = true) &&
                !alergiaRaw.equals("sin alergias", ignoreCase = true)
            ) {
                modelo.formatearAlertaAlergia(alergiaRaw)
            } else {
                "Sin alergias registradas"
            }

            val tipoSangre = modelo.resolverTexto(exp?.tipoSangre.orEmpty().trim(), "No registrado")
            val enfermedades = modelo.resolverTexto(exp?.enfermedades.orEmpty().trim(), "Ninguna referida")
            val alergenos = modelo.resolverTexto(alergiaRaw, "Ninguno")
            val cirugias = modelo.resolverTexto(exp?.antecedentes.orEmpty().trim(), "Sin antecedentes")
            val tratamiento = modelo.resolverTexto(exp?.motivoConsulta.orEmpty().trim(), "Ninguno referido")

            vista.mostrarIniciales(iniciales)
            vista.mostrarNombrePaciente(nombre)
            vista.mostrarMatriculaEdad(textoMatricula)
            vista.mostrarCarreraGrupo(carreraGrupo)
            vista.mostrarAlertaAlergia(alertaAlergia)
            vista.mostrarResumenClinico(tipoSangre, enfermedades)
            vista.mostrarAntecedentes(alergenos, cirugias, tratamiento)

            val todasLasConsultas = d.historialConsultas
                .map(::formatearConsulta)
                .filter { it.isNotBlank() }

            consultasRecientes = todasLasConsultas
            vista.mostrarHistorialConsultas(consultasRecientes)
        } catch (e: Exception) {
            vista.mostrarError("Error al mostrar expediente: ${e.localizedMessage ?: "dato inválido"}")
        }
    }

    private fun formatearConsulta(c: ConsultaHistorialRawJM): String {
        val titulo = listOfNotNull(
            c.fechaConsulta.trim().takeIf { it.isNotEmpty() },
            c.diagnostico?.trim()?.takeIf { it.isNotEmpty() }
                ?: c.motivo?.trim()?.takeIf { it.isNotEmpty() }
        ).joinToString(" · ")
        val notas = c.notas?.trim().orEmpty()
        return if (notas.isNotEmpty()) "$titulo — $notas" else titulo
    }
}