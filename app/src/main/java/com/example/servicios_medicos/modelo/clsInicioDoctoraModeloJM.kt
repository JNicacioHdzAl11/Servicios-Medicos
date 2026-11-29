package com.example.servicios_medicos.modelo

import com.example.servicios_medicos.Data.dataInicioDoctoraJM
import com.example.servicios_medicos.network.RetrofitCliente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class clsInicioDoctoraModeloJM {

    suspend fun obtenerInicioDoctora(token: String): Response<dataInicioDoctoraJM> {
        val tokenLimpio = token.removePrefix("Bearer ").trim()
        return RetrofitCliente.apiDoctoraJM.obtenerInicioDoctora("Bearer $tokenLimpio")
    }

    suspend fun marcarCitaCompletada(
        token: String,
        matricula: String,
        fecha: String,
        hora: String,
        estado: String = "Completada"
    ): Boolean = withContext(Dispatchers.IO) {
        val tokenLimpio = token.removePrefix("Bearer ").trim()
        val url = URL("https://movil.uthhbola8.com/Servi_medicos/doctora/actualizar_estado_cita.php")
        val conexion = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10000
            readTimeout = 10000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $tokenLimpio")
        }

        val cuerpoJson = JSONObject().apply {
            put("matricula", matricula.trim())
            put("fecha", fecha.trim())
            put("hora", hora.trim())
            put("estado", estado)
        }.toString()

        conexion.outputStream.use { os ->
            os.write(cuerpoJson.toByteArray(Charsets.UTF_8))
        }

        val codigo = conexion.responseCode
        conexion.disconnect()
        codigo in 200..299
    }

    fun armarSaludo(nombreCompleto: String): String {
        val nombre = nombreCompleto.trim()
        if (nombre.isEmpty()) {
            return "Buenos días, Doctora"
        }
        return "Buenos días,Dra $nombre"
    }

    fun formatearCedula(cedula: String): String {
        val valor = cedula.trim()
        if (valor.isEmpty()) {
            return "Cédula profesional no registrada"
        }
        return "Cédula profesional $valor"
    }

    fun formatearContador(cantidad: Int): String {
        return String.format(Locale.US, "%02d", cantidad)
    }

    fun obtenerInicialesPaciente(nombreEspera: String): String {
        val partes = nombreEspera.trim().split(" ").filter { it.isNotEmpty() }
        return when {
            partes.size >= 2 -> (partes[0].take(1) + partes[1].take(1)).uppercase()
            partes.size == 1 -> partes[0].take(2).uppercase()
            else -> "AL"
        }
    }

    fun obtenerFechaHoy(): String {
        val formato = SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "MX"))
        val fecha = formato.format(Date())
        return fecha.substring(0, 1).uppercase() + fecha.substring(1)
    }
}