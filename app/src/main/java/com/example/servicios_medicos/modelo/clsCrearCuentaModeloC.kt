package com.example.servicios_medicos.modelo

import com.example.servicios_medicos.Data.dataCrearCuentaC
import com.example.servicios_medicos.Data.dataCrearCuentaRespuestaC
import com.example.servicios_medicos.network.RetrofitCliente
import retrofit2.Response

class clsCrearCuentaModeloC {

    suspend fun obtenerCatalogos(): Response<dataCatalogosRespuestaC> {

        return RetrofitCliente.apiAutenticacion
            .obtenerCatalogos()
    }

    suspend fun crearCuenta(
        nombre: String,
        matricula: String,
        correo: String,
        contrasena: String,
        confirmar: String,
        idArea: Int,
        idGrupo: Int,
        idCuatrimestre: Int,
        telefono: String? = null,
        curp: String? = null,
        nss: String? = null,
        edad: Int? = null,
        sexo: String? = null,
        tipo_sangre: String? = null,
        peso: String? = null,
        talla: String? = null,
        alergias: String? = null,
        enfermedades: String? = null,
        antecedentes: String? = null,
        revision_ocular: String? = null,
        motivo_consulta: String? = null
    ): Response<dataCrearCuentaRespuestaC> {

        val datos = dataCrearCuentaC(
            nombre,
            matricula,
            correo,
            contrasena,
            confirmar,
            idArea,
            idGrupo,
            idCuatrimestre,
            telefono,
            curp,
            nss,
            edad,
            sexo,
            tipo_sangre,
            peso,
            talla,
            alergias,
            enfermedades,
            antecedentes,
            revision_ocular,
            motivo_consulta
        )

        return RetrofitCliente.apiAutenticacion
            .crearCuenta(datos)
    }
}