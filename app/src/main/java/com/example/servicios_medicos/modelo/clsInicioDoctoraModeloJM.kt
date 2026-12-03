package com.example.servicios_medicos.modelo

import com.example.servicios_medicos.Data.dataInicioDoctoraJM
import com.example.servicios_medicos.network.RetrofitCliente
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class clsInicioDoctoraModeloJM {

    suspend fun obtenerInicioDoctora(token: String): Response<dataInicioDoctoraJM> { // pide a la api los datos de inicio de la doctora
        val tokenLimpio = token.removePrefix("Bearer ").trim()
        return RetrofitCliente.apiDoctoraJM.obtenerInicioDoctora("Bearer $tokenLimpio")
    }

    fun armarSaludo(nombreCompleto: String): String { // arma el saludo de la doctora
        val nombre = nombreCompleto.trim()
        if (nombre.isEmpty()) {
            return "Buenos días, Doctora"
        }
        return "Buenos días, Dr. $nombre"
    }

    fun formatearCedula(cedula: String): String { // da formato al texto de la cedula profesional
        val valor = cedula.trim()
        if (valor.isEmpty()) {
            return "Cédula profesional no registrada"
        }
        return "Cédula profesional $valor"
    }

    fun formatearContador(cantidad: Int): String { // formatea contadores a dos digitos
        return String.format(Locale.US, "%02d", cantidad)
    }

    fun obtenerInicialesPaciente(nombreEspera: String): String { // obtiene las iniciales del paciente en espera
        val partes = nombreEspera.trim().split(" ").filter { it.isNotEmpty() }
        return when {
            partes.size >= 2 -> (partes[0].take(1) + partes[1].take(1)).uppercase()
            partes.size == 1 -> partes[0].take(2).uppercase()
            else -> "AL"
        }
    }

    fun armarSignosVitales( // junta los signos vitales disponibles en una sola cadena separada por puntos medios
        presion: String?,
        temperatura: String?,
        frecuenciaCardiaca: String?,
        saturacionOxigeno: String?
    ): String {
        val signosLista = listOfNotNull(
            presion?.trim()?.takeIf { it.isNotEmpty() }?.let { "Presión: $it" },
            temperatura?.trim()?.takeIf { it.isNotEmpty() }?.let { "Temp: $it" },
            frecuenciaCardiaca?.trim()?.takeIf { it.isNotEmpty() }?.let { "FC: $it" },
            saturacionOxigeno?.trim()?.takeIf { it.isNotEmpty() }?.let { "SpO₂: $it" }
        )
        return if (signosLista.isNotEmpty()) {
            signosLista.joinToString(" · ")
        } else {
            "Sin signos vitales registrados"
        }
    }

    fun obtenerFechaHoy(): String { // obtiene la fecha de hoy formateada en español de mexico
        val fecha = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "MX")).format(Date())
        return fecha.substring(0, 1).uppercase() + fecha.substring(1)
    }
}