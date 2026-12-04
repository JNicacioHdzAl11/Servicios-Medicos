package com.example.servicios_medicos.presentador

import com.example.servicios_medicos.Data.dataCampaniaJN
import com.example.servicios_medicos.modelo.clsCampaniasModeloN
import com.example.servicios_medicos.vista.campanias_jn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsCampaniasPresentadorN(val vista: campanias_jn) {
    private val modelo = clsCampaniasModeloN()

    fun cargarCampanias(token: String) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modelo.obtenerCampanias(token)
                val resultado = respuesta.body()

                var listaCompleta: List<dataCampaniaJN>? = null
                if (resultado != null) {
                    listaCompleta = resultado.data
                }

                if (respuesta.isSuccessful && resultado != null && resultado.status && listaCompleta != null) {
                    val listaOrdenada = listaCompleta.sortedWith(
                        compareByDescending<dataCampaniaJN> { it.fechaInicio }
                            .thenByDescending { it.idCampania }
                    )

                    var destacada: dataCampaniaJN? = null
                    if (listaOrdenada.isNotEmpty()) {
                        destacada = listaOrdenada[0]
                    }

                    var secundarias: List<dataCampaniaJN> = emptyList()
                    if (listaOrdenada.size > 1) {
                        secundarias = listaOrdenada.subList(1, listaOrdenada.size)
                    }

                    vista.mostrarCampanias(destacada, secundarias)
                } else {
                    var msg = "No se pudieron cargar las campañas (${respuesta.code()})"
                    if (resultado != null && resultado.message.isNotEmpty()) {
                        msg = resultado.message
                    }
                    vista.mostrarError(msg)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar campañas: " + e.localizedMessage)
            } finally {
                vista.mostrarCargando(false)
            }
        }
    }
}