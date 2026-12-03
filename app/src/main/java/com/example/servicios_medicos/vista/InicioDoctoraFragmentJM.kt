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
import androidx.activity.OnBackPressedCallback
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
    private lateinit var txtCarreraGrupoEspera: TextView
    private lateinit var txtMotivoConsulta: TextView
    private lateinit var txtValorPresion: TextView
    private lateinit var txtValorTemperatura: TextView
    private lateinit var txtValorFc: TextView
    private lateinit var txtValorSpo2: TextView
    private lateinit var txtSignosVitalesResumen: TextView
    private lateinit var cvProxima1: MaterialCardView
    private lateinit var txtProxima1: TextView
    private lateinit var txtDetalleProxima1: TextView
    private lateinit var txtHoraProxima1: TextView
    private lateinit var cvProxima2: MaterialCardView
    private lateinit var txtProxima2: TextView
    private lateinit var txtDetalleProxima2: TextView
    private lateinit var txtHoraProxima2: TextView
    private lateinit var btnVerExpediente: MaterialButton
    private lateinit var btnAjustesDoctora: ImageButton
    private lateinit var presentador: clsInicioDoctoraPresentadorJM

    private var token = ""
    private var correo = ""
    private var matriculaEspera = ""
    private var refrescoSilencioso = false

    private val handlerActualizacion = Handler(Looper.getMainLooper())
    private val intervaloActualizacionMs = 5000L
    private val runnableActualizacion = object : Runnable {
        override fun run() { // actualiza los datos del panel en silencio cada intervalo
            if (isAdded && view != null && ::presentador.isInitialized) {
                refrescoSilencioso = true
                presentador.cargarDatosInicio()
            }
            handlerActualizacion.postDelayed(this, intervaloActualizacionMs)
        }
    }

    override fun onCreateView( // carga el diseño de la pantalla de inicio de la doctora
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_inicio_doctora_jm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // conecta los elementos de la pantalla y arranca el inicio de la doctora
        super.onViewCreated(view, savedInstanceState)

        txtSaludoDoctora = view.findViewById(R.id.txtSaludoDoctora)
        txtCedulaDoctora = view.findViewById(R.id.txtCedulaDoctora)
        txtFechaActual = view.findViewById(R.id.txtFechaActual)
        txtTotalCitasHoy = view.findViewById(R.id.txtTotalCitasHoy)
        txtTotalAtenciones = view.findViewById(R.id.txtTotalAtenciones)
        txtInicialesPaciente = view.findViewById(R.id.txtInicialesPaciente)
        txtNombrePaciente = view.findViewById(R.id.txtNombrePaciente)
        txtMatriculaEdad = view.findViewById(R.id.txtMatriculaEdad)
        txtCarreraGrupoEspera = view.findViewById(R.id.txtCarreraGrupoEspera)
        txtMotivoConsulta = view.findViewById(R.id.txtMotivoConsulta)
        txtValorPresion = view.findViewById(R.id.txtValorPresion)
        txtValorTemperatura = view.findViewById(R.id.txtValorTemperatura)
        txtValorFc = view.findViewById(R.id.txtValorFc)
        txtValorSpo2 = view.findViewById(R.id.txtValorSpo2)
        txtSignosVitalesResumen = view.findViewById(R.id.txtSignosVitalesResumen)
        cvProxima1 = view.findViewById(R.id.cvProxima1)
        txtProxima1 = view.findViewById(R.id.txtProxima1)
        txtDetalleProxima1 = view.findViewById(R.id.txtDetalleProxima1)
        txtHoraProxima1 = view.findViewById(R.id.txtHoraProxima1)
        cvProxima2 = view.findViewById(R.id.cvProxima2)
        txtProxima2 = view.findViewById(R.id.txtProxima2)
        txtDetalleProxima2 = view.findViewById(R.id.txtDetalleProxima2)
        txtHoraProxima2 = view.findViewById(R.id.txtHoraProxima2)
        btnVerExpediente = view.findViewById(R.id.btnAbrirExpedienteAlumno)
        btnAjustesDoctora = view.findViewById(R.id.btnConfiguracion)

        token = arguments?.getString("token")
            ?: requireActivity().intent.getStringExtra("token").orEmpty()
        correo = arguments?.getString("correo")
            ?: requireActivity().intent.getStringExtra("correo").orEmpty()

        configurarListeners()
        configurarBotonAtras()

        presentador = clsInicioDoctoraPresentadorJM(this, requireContext())
        presentador.iniciarPantalla(token)
    }

    private fun configurarListeners() { // dice que hacen ver expediente y ajustes de la doctora
        btnVerExpediente.setOnClickListener {
            presentador.verExpedienteAlumno(matriculaEspera)
        }
        btnAjustesDoctora.setOnClickListener {
            presentador.verConfiguracion()
        }
    }

    private fun configurarBotonAtras() { // en inicio el boton atras se maneja desde la actividad o navegacion
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { // se ejecuta al picar atras o hacer el gesto
            }
        })
    }

    override fun onResume() { // carga los datos cada vez que se ve la pantalla
        super.onResume()
        refrescoSilencioso = false
        presentador.cargarDatosInicio()
        handlerActualizacion.removeCallbacks(runnableActualizacion)
        handlerActualizacion.postDelayed(runnableActualizacion, intervaloActualizacionMs)
    }

    override fun onPause() { // detiene el refresco automatico al salir de la pantalla
        super.onPause()
        handlerActualizacion.removeCallbacks(runnableActualizacion)
    }

    fun refrescarPanelAhora() { // actualiza los datos del panel al momento
        if (!isAdded || view == null || !::presentador.isInitialized) return
        refrescoSilencioso = false
        handlerActualizacion.removeCallbacks(runnableActualizacion)
        presentador.cargarDatosInicio()
        handlerActualizacion.postDelayed(runnableActualizacion, intervaloActualizacionMs)
    }

    fun mostrarFechaHoy(fecha: String) { // muestra la fecha de hoy
        txtFechaActual.text = fecha
    }

    fun mostrarDoctora(saludo: String, cedula: String, fecha: String) { // muestra el saludo, cedula y fecha de la doctora
        txtSaludoDoctora.text = saludo
        txtCedulaDoctora.text = cedula
        txtFechaActual.text = fecha
    }

    fun mostrarResumen(citasHoy: String, atenciones: String) { // muestra las citas de hoy y las consultas realizadas
        txtTotalCitasHoy.text = citasHoy
        txtTotalAtenciones.text = atenciones
    }

    fun mostrarPacienteEnEspera( // muestra los datos y signos vitales del paciente en espera
        matricula: String,
        iniciales: String,
        nombre: String,
        detalle: String,
        motivo: String,
        signos: String,
        carreraGrupo: String = ""
    ) {
        matriculaEspera = matricula
        btnVerExpediente.isEnabled = matricula.isNotBlank()
        txtInicialesPaciente.text = iniciales
        txtNombrePaciente.text = nombre
        txtMatriculaEdad.text = detalle
        txtCarreraGrupoEspera.text = carreraGrupo
        txtCarreraGrupoEspera.visibility = if (carreraGrupo.isNotBlank()) View.VISIBLE else View.GONE
        txtMotivoConsulta.text = motivo
        txtSignosVitalesResumen.text = signos
        poblarSignosVitales(signos)
    }

    fun mostrarProximasConsultas(prox1: String, prox2: String) { // muestra las tarjetas de proximas consultas
        poblarTarjetaProxima(
            texto = prox1,
            tarjeta = cvProxima1,
            txtNombre = txtProxima1,
            txtDetalle = txtDetalleProxima1,
            txtHora = txtHoraProxima1,
            ocultarSiVacio = false
        )
        poblarTarjetaProxima(
            texto = prox2,
            tarjeta = cvProxima2,
            txtNombre = txtProxima2,
            txtDetalle = txtDetalleProxima2,
            txtHora = txtHoraProxima2,
            ocultarSiVacio = true
        )
    }

    fun abrirExpediente(matricula: String) { // abre el expediente del alumno en espera
        (activity as? DoctoraMainActivityJM)?.abrirExpedienteAlumno(matricula)
    }

    fun abrirConfiguracion() { // abre la pantalla de configuracion de la doctora
        val intent = Intent(requireContext(), ConfiguracionDoctoraActivityJM::class.java)
        intent.putExtra("token", token)
        intent.putExtra("correo", correo)
        startActivity(intent)
    }

    fun mostrarMensaje(mensaje: String) { // muestra un aviso a la doctora
        if (!isAdded || context == null) return
        if (refrescoSilencioso && mensaje == "Revisa tu conexión a internet e intenta de nuevo.") {
            return
        }
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
    }

    private fun poblarSignosVitales(signos: String) { // coloca cada signo vital en su casilla de la cuadricula 2x2
        val limpio = signos.trim()
        if (limpio.isEmpty()) {
            txtValorPresion.text = "—"
            txtValorTemperatura.text = "—"
            txtValorFc.text = "—"
            txtValorSpo2.text = "—"
            return
        }

        val segmentos = limpio.split("·").map { it.trim() }

        fun buscarValor(vararg etiquetas: String): String {
            for (seg in segmentos) {
                val lower = seg.lowercase()
                if (etiquetas.any { lower.startsWith(it.lowercase()) }) {
                    val idx = seg.indexOf(':')
                    return if (idx >= 0) seg.substring(idx + 1).trim() else seg
                }
            }
            return ""
        }

        txtValorPresion.text = buscarValor("presión", "presion", "pa").ifEmpty { "—" }
        txtValorTemperatura.text = buscarValor("temp", "temperatura").ifEmpty { "—" }
        txtValorFc.text = buscarValor("fc", "frecuencia").ifEmpty { "—" }
        txtValorSpo2.text = buscarValor("spo", "oxígeno", "oxigeno", "sat").ifEmpty { "—" }
    }

    private fun poblarTarjetaProxima( // separa y llena nombre, detalle y hora de cada proxima consulta
        texto: String,
        tarjeta: MaterialCardView,
        txtNombre: TextView,
        txtDetalle: TextView,
        txtHora: TextView,
        ocultarSiVacio: Boolean
    ) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) {
            if (ocultarSiVacio) {
                tarjeta.visibility = View.GONE
                txtNombre.text = ""
                txtDetalle.text = ""
                txtHora.text = ""
            } else {
                tarjeta.visibility = View.VISIBLE
                txtNombre.text = "Sin próxima consulta"
                txtDetalle.text = ""
                txtHora.text = ""
            }
            return
        }

        tarjeta.visibility = View.VISIBLE
        val partes = limpio.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }
        if (partes.size >= 3) {
            txtNombre.text = partes.dropLast(2).joinToString(" · ")
            txtDetalle.text = partes[partes.size - 2]
            txtHora.text = partes.last()
        } else if (partes.size == 2) {
            txtNombre.text = partes[0]
            txtDetalle.text = partes[1]
            txtHora.text = ""
        } else {
            txtNombre.text = limpio
            txtDetalle.text = ""
            txtHora.text = ""
        }
    }
}