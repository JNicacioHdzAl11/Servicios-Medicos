package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.Data.ExpedienteDoctoraDataJM
import com.example.servicios_medicos.Data.dataExpedienteDoctoraJM
import com.example.servicios_medicos.modelo.clsExpedienteAlumnoModeloJM
import com.example.servicios_medicos.vista.ExpedienteAlumnoActivityJM
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsExpedienteAlumnoPresentadorJM(private val vista: ExpedienteAlumnoActivityJM) {
    private val modelo = clsExpedienteAlumnoModeloJM()
    private var token = ""
    private var matricula = ""
    private var consulta: Call<dataExpedienteDoctoraJM>? = null

    fun iniciarPantalla(tokenSesion: String?, matriculaAlumno: String?) { // guarda token y matricula del alumno
        if (tokenSesion != null && tokenSesion.isNotEmpty()) {
            token = tokenSesion
        } else {
            vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
        }
        if (matriculaAlumno != null && matriculaAlumno.isNotEmpty()) {
            matricula = matriculaAlumno
        }
    }

    fun cargarExpediente() { // pide los datos del expediente sin congelar la pantalla
        if (token.isEmpty() || matricula.isEmpty()) {
            return
        }
        consulta?.cancel()
        val llamada = modelo.obtenerExpedienteAlumno(token, matricula)
        consulta = llamada
        llamada.enqueue(object : Callback<dataExpedienteDoctoraJM> {
            override fun onResponse(
                call: Call<dataExpedienteDoctoraJM>,
                response: Response<dataExpedienteDoctoraJM>
            ) {
                if (call.isCanceled) return
                val datos = response.body()
                if (response.isSuccessful && datos != null && datos.status) {
                    mostrarDatos(datos)
                } else if (response.code() == 401) {
                    vista.mostrarError("Tu sesión terminó. Vuelve a iniciar sesión.")
                } else {
                    vista.mostrarError(
                        if (datos != null && datos.message.isNotBlank()) datos.message
                        else "No pudimos cargar el expediente. Intenta de nuevo."
                    )
                }
            }

            override fun onFailure(call: Call<dataExpedienteDoctoraJM>, t: Throwable) {
                if (call.isCanceled) return
                vista.mostrarError("Revisa tu conexión a internet e intenta de nuevo.")
            }
        })
    }

    fun cancelar() {
        consulta?.cancel()
    }

    private fun mostrarDatos(datos: dataExpedienteDoctoraJM) { // manda a la vista los datos del alumno y antecedentes
        val exp = datos.data
        if (exp == null) {
            return
        }

        val nombre = exp.nombrePaciente.trim().ifEmpty { exp.alumno?.nombreCompleto.orEmpty().trim() }
        val mat = exp.matricula.trim().ifEmpty { exp.alumno?.matricula.orEmpty().trim() }
        val edad = exp.edad.trim().ifEmpty { exp.expediente?.edad.orEmpty().trim() }

        val area = exp.alumno?.area.orEmpty().trim()
        val cuatri = exp.alumno?.cuatrimestre.orEmpty().trim()
        val grupo = exp.alumno?.grupo.orEmpty().trim()
        val gradoGrupo = listOfNotNull(
            cuatri.takeIf { it.isNotEmpty() }?.let { "${it}°" },
            grupo.takeIf { it.isNotEmpty() }
        ).joinToString(" ")
        val carreraGrupoCalculada = listOfNotNull(
            area.takeIf { it.isNotEmpty() },
            gradoGrupo.takeIf { it.isNotEmpty() }
        ).joinToString(" · ")
        val carreraGrupo = exp.carreraGrupo.trim().ifEmpty { carreraGrupoCalculada }

        val alergia = exp.alergia.trim().ifEmpty { exp.expediente?.alergias.orEmpty().trim() }
        val tipoSangre = exp.tipoSangre.trim().ifEmpty { exp.expediente?.tipoSangre.orEmpty().trim() }
        val enfermedades = exp.enfermedadesCronicas.trim().ifEmpty { exp.expediente?.enfermedades.orEmpty().trim() }
        val alergenos = exp.alergenosDetalle.trim().ifEmpty { exp.expediente?.alergias.orEmpty().trim() }
        val cirugias = exp.cirugiasPrevias.trim().ifEmpty { exp.expediente?.antecedentes.orEmpty().trim() }
        val tratamiento = exp.tratamientoHabitual.trim().ifEmpty { exp.expediente?.motivoConsulta.orEmpty().trim() }

        val c1 = exp.consulta1.trim().ifEmpty { formatearConsultaItem(exp, 0) }
        val c2 = exp.consulta2.trim().ifEmpty { formatearConsultaItem(exp, 1) }

        val iniciales = if (exp.iniciales.isNotEmpty()) {
            exp.iniciales
        } else {
            modelo.armarIniciales(nombre)
        }
        vista.mostrarPaciente(
            iniciales,
            nombre,
            modelo.formatearMatriculaEdad(mat, edad),
            carreraGrupo
        )
        vista.mostrarClinicos(
            "Alergia: $alergia",
            "Tipo de sangre: $tipoSangre",
            "Enfermedades crónicas: $enfermedades"
        )
        vista.mostrarAntecedentes(
            "Alérgenos: $alergenos",
            "Cirugías previas: $cirugias",
            "Tratamiento habitual: $tratamiento"
        )
        vista.mostrarConsultas(c1, c2)
    }

    private fun formatearConsultaItem(exp: ExpedienteDoctoraDataJM, indice: Int): String {
        val item = exp.historialConsultas.getOrNull(indice) ?: return ""
        val fecha = item.fechaConsulta.trim()
        val tema = item.diagnostico?.trim()?.takeIf { it.isNotEmpty() }
            ?: item.motivo?.trim()?.takeIf { it.isNotEmpty() }
            ?: ""
        val titulo = listOfNotNull(
            fecha.takeIf { it.isNotEmpty() },
            tema.takeIf { it.isNotEmpty() }
        ).joinToString(" · ")
        val notas = item.notas?.trim().orEmpty()
        return if (notas.isNotEmpty()) "$titulo — $notas" else titulo
    }
}