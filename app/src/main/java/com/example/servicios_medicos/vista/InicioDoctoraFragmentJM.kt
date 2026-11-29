package com.example.servicios_medicos.vista

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.servicios_medicos.R
import com.example.servicios_medicos.presentador.clsInicioDoctoraPresentadorJM
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class InicioDoctoraFragmentJM : Fragment() {
    private lateinit var txtSaludoDoctora: TextView
    private lateinit var txtCedulaDoctora: TextView
    private lateinit var txtFechaActual: TextView
    private lateinit var txtTotalCitasHoy: TextView
    private lateinit var txtTotalAtenciones: TextView
    private lateinit var txtInicialesPaciente: TextView
    private lateinit var txtNombrePaciente: TextView
    private lateinit var txtMatriculaEdad: TextView
    private lateinit var txtMotivoConsulta: TextView
    private lateinit var txtSignosVitalesResumen: TextView
    private lateinit var cvProxima1: MaterialCardView
    private lateinit var txtProxima1: TextView
    private lateinit var txtDetalleProxima1: TextView
    private lateinit var txtHoraProxima1: TextView
    private lateinit var cvProxima2: MaterialCardView
    private lateinit var txtProxima2: TextView
    private lateinit var txtDetalleProxima2: TextView
    private lateinit var txtHoraProxima2: TextView
    private lateinit var btnAbrirExpedienteAlumno: MaterialButton
    private lateinit var btnTerminarConsulta: MaterialButton
    private lateinit var btnAjustesDoctora: ImageButton
    private lateinit var presentador: clsInicioDoctoraPresentadorJM
    private var token = ""
    private var correo = ""
    private var matriculaEspera = ""
    private var refrescoSilencioso = false

    private val handlerActualizacion = Handler(Looper.getMainLooper())
    private val intervaloActualizacionMs = 5000L
    private val runnableActualizacion = object : Runnable {
        override fun run() {
            if (isAdded && view != null && ::presentador.isInitialized) {
                refrescoSilencioso = true
                presentador.cargarInicioDoctora()
            }
            handlerActualizacion.postDelayed(this, intervaloActualizacionMs)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inicio_doctora_jm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        txtSaludoDoctora = view.findViewById(R.id.txtSaludoDoctora)
        txtCedulaDoctora = view.findViewById(R.id.txtCedulaDoctora)
        txtFechaActual = view.findViewById(R.id.txtFechaActual)
        txtTotalCitasHoy = view.findViewById(R.id.txtTotalCitasHoy)
        txtTotalAtenciones = view.findViewById(R.id.txtTotalAtenciones)
        txtInicialesPaciente = view.findViewById(R.id.txtInicialesPaciente)
        txtNombrePaciente = view.findViewById(R.id.txtNombrePaciente)
        txtMatriculaEdad = view.findViewById(R.id.txtMatriculaEdad)
        txtMotivoConsulta = view.findViewById(R.id.txtMotivoConsulta)
        txtSignosVitalesResumen = view.findViewById(R.id.txtSignosVitalesResumen)
        cvProxima1 = view.findViewById(R.id.cvProxima1)
        txtProxima1 = view.findViewById(R.id.txtProxima1)
        txtDetalleProxima1 = view.findViewById(R.id.txtDetalleProxima1)
        txtHoraProxima1 = view.findViewById(R.id.txtHoraProxima1)
        cvProxima2 = view.findViewById(R.id.cvProxima2)
        txtProxima2 = view.findViewById(R.id.txtProxima2)
        txtDetalleProxima2 = view.findViewById(R.id.txtDetalleProxima2)
        txtHoraProxima2 = view.findViewById(R.id.txtHoraProxima2)
        btnAbrirExpedienteAlumno = view.findViewById(R.id.btnAbrirExpedienteAlumno)
        btnTerminarConsulta = view.findViewById(R.id.btnVerExpedienteAlumno)
        btnAjustesDoctora = view.findViewById(R.id.btnConfiguracion)

        token = arguments?.getString("token")
            ?: requireActivity().intent.getStringExtra("token").orEmpty()
        correo = arguments?.getString("correo")
            ?: requireActivity().intent.getStringExtra("correo").orEmpty()

        configurarListeners()

        presentador = clsInicioDoctoraPresentadorJM(this, requireContext())
        presentador.iniciarPantalla(token)
    }

    private fun configurarListeners() {
        btnAjustesDoctora.setOnClickListener {
            val destino = Intent(requireContext(), ConfiguracionDoctoraActivityJM::class.java)
            destino.putExtra("token", token)
            destino.putExtra("correo", correo)
            startActivity(destino)
        }
        btnAbrirExpedienteAlumno.setOnClickListener {
            if (matriculaEspera.isBlank()) {
                mostrarError("No hay un paciente en espera para ver su expediente.")
                return@setOnClickListener
            }
            (activity as? DoctoraMainActivityJM)?.abrirExpedienteAlumno(matriculaEspera)
        }
        btnTerminarConsulta.setOnClickListener {
            if (::presentador.isInitialized) {
                presentador.terminarConsultaActual()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refrescoSilencioso = false
        if (::presentador.isInitialized) {
            presentador.iniciarPantalla(token)
            presentador.cargarInicioDoctora()
        }
        handlerActualizacion.removeCallbacks(runnableActualizacion)
        handlerActualizacion.postDelayed(runnableActualizacion, intervaloActualizacionMs)
    }

    override fun onPause() {
        super.onPause()
        handlerActualizacion.removeCallbacks(runnableActualizacion)
    }

    fun mostrarFechaHoy(fecha: String) {
        txtFechaActual.text = fecha
    }

    fun mostrarEncabezadoDoctora(saludo: String, cedula: String, fecha: String) {
        txtSaludoDoctora.text = saludo
        txtCedulaDoctora.text = cedula
        txtFechaActual.text = fecha
    }

    fun mostrarContadores(citasHoy: String, atenciones: String) {
        txtTotalCitasHoy.text = citasHoy
        txtTotalAtenciones.text = atenciones
    }

    fun mostrarPacienteEnEspera(
        matricula: String,
        iniciales: String,
        nombre: String,
        detalle: String,
        motivo: String,
        signos: String
    ) {
        matriculaEspera = matricula
        btnAbrirExpedienteAlumno.isEnabled = matricula.isNotBlank()
        txtInicialesPaciente.text = iniciales
        txtNombrePaciente.text = nombre
        txtMatriculaEdad.text = detalle
        txtMotivoConsulta.text = motivo
        txtSignosVitalesResumen.text = signos
    }

    fun mostrarProximasConsultas(prox1: String, prox2: String) {
        val partes1 = prox1.split(" · ")
        val nombre1 = partes1.getOrNull(0)?.trim().orEmpty()
        txtProxima1.text = nombre1.ifEmpty { "Sin próxima consulta" }
        txtDetalleProxima1.text = partes1.getOrNull(1)?.trim().orEmpty()
        txtHoraProxima1.text = partes1.getOrNull(2)?.trim().orEmpty()

        val partes2 = prox2.split(" · ")
        val nombre2 = partes2.getOrNull(0)?.trim().orEmpty()
        if (nombre2.isEmpty()) {
            cvProxima2.visibility = View.GONE
            txtProxima2.text = ""
            txtDetalleProxima2.text = ""
            txtHoraProxima2.text = ""
        } else {
            cvProxima2.visibility = View.VISIBLE
            txtProxima2.text = nombre2
            txtDetalleProxima2.text = partes2.getOrNull(1)?.trim().orEmpty()
            txtHoraProxima2.text = partes2.getOrNull(2)?.trim().orEmpty()
        }
    }

    fun mostrarError(mensaje: String) {
        if (!isAdded || context == null) return
        if (refrescoSilencioso && mensaje == "Revisa tu conexión a internet e intenta de nuevo.") {
            return
        }
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
    }
}