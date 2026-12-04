package com.example.servicios_medicos.vista

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.Data.dataConsultaJN
import com.example.servicios_medicos.Data.dataExpedienteJN
import com.example.servicios_medicos.Data.dataSolicitudExpedienteJ
import com.example.servicios_medicos.R
import com.example.servicios_medicos.adaptador.clsConsultaAdaptadorJN
import com.example.servicios_medicos.presentador.clsExpedienteAlumPresentadorJM
import com.google.android.material.bottomnavigation.BottomNavigationView

class expedienteAlumnoJ : Fragment(), clsConsultaAdaptadorJN.OnConsultaClickListener {

    private lateinit var presenter: clsExpedienteAlumPresentadorJM

    private lateinit var btnRegresar: ImageButton
    private lateinit var btnAjustes: ImageButton
    private lateinit var btnVerHistorial: TextView

    private lateinit var txtNombreAlumno: TextView
    private lateinit var txtMatriculaActualizacion: TextView

    private lateinit var txtTipoSangre: TextView
    private lateinit var txtAlergias: TextView
    private lateinit var txtAlergiasNota: TextView

    private lateinit var txtPadecimientos: TextView
    private lateinit var txtCirugias: TextView
    private lateinit var txtTratamiento: TextView

    private lateinit var rvConsultasRecientes: RecyclerView
    private lateinit var adapterConsultas: clsConsultaAdaptadorJN

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_expediente_alumno_j, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        enlazarVistas(view)
        configurarListeners()
        configurarBotonAtras()

        presenter = clsExpedienteAlumPresentadorJM(this)
        cargarDatosIniciales()
    }

    private fun enlazarVistas(view: View) {
        btnRegresar = view.findViewById(R.id.btnRegresar)
        btnAjustes = view.findViewById(R.id.btnAjustes)
        btnVerHistorial = view.findViewById(R.id.btnVerHistorial)

        txtNombreAlumno = view.findViewById(R.id.txtNombreAlumno)
        txtMatriculaActualizacion = view.findViewById(R.id.txtMatriculaActualizacion)

        txtTipoSangre = view.findViewById(R.id.txtTipoSangre)
        txtAlergias = view.findViewById(R.id.txtAlergias)
        txtAlergiasNota = view.findViewById(R.id.txtAlergiasNota)

        txtPadecimientos = view.findViewById(R.id.txtPadecimientos)
        txtCirugias = view.findViewById(R.id.txtCirugias)
        txtTratamiento = view.findViewById(R.id.txtTratamiento)

        rvConsultasRecientes = view.findViewById(R.id.rvConsultasRecientes)
        rvConsultasRecientes.layoutManager = LinearLayoutManager(requireContext())

        adapterConsultas = clsConsultaAdaptadorJN(emptyList(), this)
        rvConsultasRecientes.adapter = adapterConsultas
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener {
            val bnvNavegacion = requireActivity().findViewById<BottomNavigationView>(R.id.bnvNavegacion)
            if (bnvNavegacion != null) {
                bnvNavegacion.selectedItemId = R.id.nav_inicio
            }
        }

        btnAjustes.setOnClickListener {
            abrirConfiguracion()
        }

        btnVerHistorial.setOnClickListener {
            abrirHistorialConsultas()
        }
    }

    private fun configurarBotonAtras() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val bnvNavegacion = requireActivity().findViewById<BottomNavigationView>(R.id.bnvNavegacion)
                    if (bnvNavegacion != null) {
                        bnvNavegacion.selectedItemId = R.id.nav_inicio
                    }
                }
            }
        )
    }

    private fun cargarDatosIniciales() {
        val tokenExtra = requireActivity().intent.getStringExtra("token")
        var token = ""
        if (tokenExtra != null) {
            token = tokenExtra
        }

        if (token.isNotEmpty()) {
            presenter.cargarDatosExpediente(token)
        } else {
            mostrarError("No se recibió token de sesión")
        }
    }

    private fun abrirConfiguracion() {
        val destino = Intent(requireContext(), ConfiguracionActivityC::class.java)
        destino.putExtra("token", requireActivity().intent.getStringExtra("token"))
        destino.putExtra("correo", requireActivity().intent.getStringExtra("correo"))
        startActivity(destino)
    }

    private fun abrirHistorialConsultas() {
        val intent = Intent(requireContext(), HistorialConsultaJN::class.java)
        intent.putExtra("token", requireActivity().intent.getStringExtra("token"))
        startActivity(intent)
    }

    fun mostrarCargando(cargando: Boolean) {
    }

    fun mostrarDatosExpediente(expediente: dataExpedienteJN, ultimaSolicitud: dataSolicitudExpedienteJ?) {
        var nombreTexto = ""
        val nombreActual = expediente.nombreCompleto
        if (nombreActual != null) {
            nombreTexto = nombreActual.trim()
        }
        txtNombreAlumno.text = nombreTexto

        var matriculaTexto = ""
        val matriculaActual = expediente.matricula
        if (matriculaActual != null) {
            matriculaTexto = matriculaActual
        }

        var fechaUltima = ""
        if (ultimaSolicitud != null) {
            val fechaActual = ultimaSolicitud.fechaSolicitud
            if (fechaActual != null) {
                fechaUltima = fechaActual
            }
        }

        if (fechaUltima.isNotBlank()) {
            txtMatriculaActualizacion.text =
                "Matrícula $matriculaTexto · Actualizado el ${formatearFechaCorta(fechaUltima)}"
        } else {
            txtMatriculaActualizacion.text = "Matrícula $matriculaTexto"
        }

        val tipoSangreActual = expediente.tipoSangre
        if (tipoSangreActual != null && tipoSangreActual.isNotBlank()) {
            txtTipoSangre.text = tipoSangreActual
        } else {
            txtTipoSangre.text = "N/D"
        }

        val alergiasActual = expediente.alergias
        if (alergiasActual != null && alergiasActual.isNotBlank() && !alergiasActual.equals("Ninguna", ignoreCase = true)) {
            txtAlergias.text = alergiasActual
            txtAlergiasNota.visibility = View.VISIBLE
        } else {
            txtAlergias.text = "Ninguna"
            txtAlergiasNota.visibility = View.GONE
        }

        val enfermedadesActual = expediente.enfermedades
        if (enfermedadesActual != null && enfermedadesActual.isNotBlank()) {
            txtPadecimientos.text = enfermedadesActual
        } else {
            txtPadecimientos.text = "Sin registros"
        }

        val antecedentesActual = expediente.antecedentes
        if (antecedentesActual != null && antecedentesActual.isNotBlank()) {
            txtCirugias.text = antecedentesActual
        } else {
            txtCirugias.text = "Sin antecedentes"
        }

        val motivoActual = expediente.motivoConsulta
        if (motivoActual != null && motivoActual.isNotBlank()) {
            txtTratamiento.text = motivoActual
        } else {
            txtTratamiento.text = "Sin registro activo"
        }
    }

    fun mostrarConsultasRecientes(consultas: List<dataConsultaJN>) {
        adapterConsultas.actualizarLista(consultas)
    }



    // AQUÍ SE ENLAZA CON LA PANTALLA DETALLE DIAGNÓSTICO
    override fun onConsultaItemClick(consulta: dataConsultaJN) {
        val intent = Intent(requireContext(), DetalleDiagnosticoJN::class.java)
        intent.putExtra("token", requireActivity().intent.getStringExtra("token"))
        intent.putExtra("id_consulta", consulta.idConsulta)
        startActivity(intent)
    }

    private fun formatearFechaCorta(fechaRaw: String): String {
        return try {
            val meses = mapOf(
                "01" to "ene", "02" to "feb", "03" to "mar", "04" to "abr",
                "05" to "may", "06" to "jun", "07" to "jul", "08" to "ago",
                "09" to "sep", "10" to "oct", "11" to "nov", "12" to "dic"
            )
            val soloFecha = fechaRaw.split(" ")[0]
            val partes = soloFecha.split("-")

            val claveMes = partes[1]
            var mes = claveMes
            val mesEncontrado = meses[claveMes]
            if (mesEncontrado != null) {
                mes = mesEncontrado
            }

            "${partes[2]} $mes ${partes[0]}"
        } catch (e: Exception) {
            fechaRaw
        }
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
    }
}