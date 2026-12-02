package com.example.servicios_medicos.vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.R
import com.example.servicios_medicos.presentador.clsExpedienteMedicoAlumPresentadorJM
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView

class ExpedienteMedicoAlumActivityJM : AppCompatActivity() {
    private lateinit var btnRegresar: ImageButton
    private lateinit var txtTituloExpediente: TextView
    private lateinit var txtIniciales: TextView
    private lateinit var txtNombrePaciente: TextView
    private lateinit var txtMatriculaEdad: TextView
    private lateinit var txtCarreraGrupo: TextView
    private lateinit var txtAlertaAlergia: TextView
    private lateinit var txtTipoSangre: TextView
    private lateinit var txtEnfermedadesCronicas: TextView
    private lateinit var txtAlergenosDetalle: TextView
    private lateinit var txtCirugiasPrevias: TextView
    private lateinit var txtTratamientoHabitual: TextView
    private lateinit var clContenidoExpediente: ConstraintLayout
    private lateinit var txtTituloHistorial: TextView
    private lateinit var cardConsulta1: MaterialCardView
    private lateinit var cardConsulta2: MaterialCardView
    private lateinit var txtConsulta1: TextView
    private lateinit var txtConsulta2: TextView
    private lateinit var txtPieExpediente: TextView

    private val tarjetasHistorialDinamicas = mutableListOf<MaterialCardView>()
    private var btnIniciarNuevaConsulta: MaterialButton? = null
    private var ivAvatarMedico: ShapeableImageView? = null
    private var rvHistorialConsultas: RecyclerView? = null
    private lateinit var presentador: clsExpedienteMedicoAlumPresentadorJM
    private var token = ""
    private var correo = ""
    private var matricula = ""
    private var idConsulta = 0

    override fun onCreate(savedInstanceState: Bundle?) { // conecta los elementos de la pantalla y arranca el expediente medico del alumno
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expediente_doctora_alum_jm)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnRegresar = findViewById(R.id.btnRegresar)
        txtTituloExpediente = findViewById(R.id.txtTituloExpediente)
        txtIniciales = findViewById(R.id.txtIniciales)
        txtNombrePaciente = findViewById(R.id.txtNombrePaciente)
        txtMatriculaEdad = findViewById(R.id.txtMatriculaEdad)
        txtCarreraGrupo = findViewById(R.id.txtCarreraGrupo)
        txtAlertaAlergia = findViewById(R.id.txtAlertaAlergia)
        txtTipoSangre = findViewById(R.id.txtTipoSangre)
        txtEnfermedadesCronicas = findViewById(R.id.txtEnfermedadesCronicas)
        txtAlergenosDetalle = findViewById(R.id.txtAlergenosDetalle)
        txtCirugiasPrevias = findViewById(R.id.txtCirugiasPrevias)
        txtTratamientoHabitual = findViewById(R.id.txtTratamientoHabitual)
        clContenidoExpediente = findViewById(R.id.clContenidoExpediente)
        txtTituloHistorial = findViewById(R.id.txtTituloHistorial)
        cardConsulta1 = findViewById(R.id.cardConsulta1)
        cardConsulta2 = findViewById(R.id.cardConsulta2)
        txtConsulta1 = findViewById(R.id.txtConsulta1)
        txtConsulta2 = findViewById(R.id.txtConsulta2)
        txtPieExpediente = findViewById(R.id.txtPieExpediente)
        btnIniciarNuevaConsulta = findViewById(resources.getIdentifier("btnIniciarNuevaConsulta", "id", packageName))
        ivAvatarMedico = findViewById(resources.getIdentifier("ivAvatarMedico", "id", packageName))
        rvHistorialConsultas = findViewById(resources.getIdentifier("rvHistorialConsultas", "id", packageName))

        configurarListeners()

        presentador = clsExpedienteMedicoAlumPresentadorJM(this)
        val tokenRecibido = intent.getStringExtra("token")
        if (tokenRecibido != null) {
            token = tokenRecibido
        }
        val correoRecibido = intent.getStringExtra("correo")
        if (correoRecibido != null) {
            correo = correoRecibido
        }
        val matriculaRecibida = intent.getStringExtra("matricula")
        if (matriculaRecibida != null) {
            matricula = matriculaRecibida
        }
        idConsulta = intent.getIntExtra("id_consulta", 0)

        presentador.iniciarPantalla(token, matricula)
    }

    private fun configurarListeners() { // dice que hace cada boton de la pantalla
        btnRegresar.setOnClickListener {
            finish()
        }
        findViewById<MaterialButton>(R.id.btnNavInicio)?.setOnClickListener {
            val destino = Intent(this, DoctoraMainActivityJM::class.java)
            destino.putExtra("token", token)
            destino.putExtra("correo", correo)
            startActivity(destino)
            finish()
        }
        findViewById<MaterialButton>(R.id.btnNavConfiguracion)?.setOnClickListener {
            val destino = Intent(this, ConfiguracionDoctoraActivityJM::class.java)
            destino.putExtra("token", token)
            destino.putExtra("correo", correo)
            startActivity(destino)
            finish()
        }
    }

    override fun onResume() { // carga los datos cada vez que se ve la pantalla
        super.onResume()
        presentador.cargarExpediente()
    }

    fun mostrarIniciales(texto: String) { // muestra las iniciales en el circulo del alumno
        txtIniciales.text = texto
    }

    fun mostrarNombrePaciente(nombre: String) { // muestra el nombre completo del alumno
        txtNombrePaciente.text = nombre
    }

    fun mostrarMatriculaEdad(texto: String) { // muestra la matricula y la edad
        txtMatriculaEdad.text = texto
    }

    fun mostrarCarreraGrupo(texto: String) { // muestra la carrera, cuatrimestre y grupo
        txtCarreraGrupo.text = texto
    }

    fun mostrarAlertaAlergia(texto: String) { // muestra el banner rojo de alergias
        txtAlertaAlergia.text = texto
    }

    fun mostrarResumenClinico(tipoSangre: String, enfermedades: String) { // muestra tipo de sangre y enfermedades cronicas
        txtTipoSangre.text = tipoSangre
        txtEnfermedadesCronicas.text = enfermedades
    }

    fun mostrarAntecedentes(alergenos: String, cirugias: String, tratamiento: String) { // muestra alergenos, cirugias previas y tratamiento habitual
        txtAlergenosDetalle.text = alergenos
        txtCirugiasPrevias.text = cirugias
        txtTratamientoHabitual.text = tratamiento
    }

    fun mostrarHistorialConsultas(consultas: List<Any>) { // muestra todo el historial de consultas sin cortar
        rvHistorialConsultas?.tag = consultas

        for (tarjeta in tarjetasHistorialDinamicas) {
            clContenidoExpediente.removeView(tarjeta)
        }
        tarjetasHistorialDinamicas.clear()

        cardConsulta1.visibility = View.GONE
        cardConsulta2.visibility = View.GONE

        val elementos = consultas
            .map { it.toString().trim() }
            .filter { it.isNotEmpty() }

        val listaFinal = if (elementos.isEmpty()) {
            listOf("Sin consultas recientes registradas")
        } else {
            elementos
        }

        val density = resources.displayMetrics.density
        val marginTopPx = (10 * density).toInt()
        val paddingPx = (16 * density).toInt()
        val radioPx = 14 * density
        val strokePx = (1 * density).toInt()

        var anclaInferiorId = txtTituloHistorial.id

        for (textoConsulta in listaFinal) {
            val tarjeta = MaterialCardView(
                this,
                null,
                com.google.android.material.R.attr.materialCardViewOutlinedStyle
            ).apply {
                id = View.generateViewId()
                radius = radioPx
                cardElevation = 0f
                setCardBackgroundColor(ContextCompat.getColor(context, R.color.color_fondo))
                strokeColor = ContextCompat.getColor(context, R.color.color_borde)
                strokeWidth = strokePx
            }

            val contenedor = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(paddingPx, paddingPx, paddingPx, paddingPx)
            }

            val textoView = TextView(this).apply {
                text = textoConsulta
                setTextColor(ContextCompat.getColor(context, R.color.color_texto_principal))
                textSize = 14f
            }

            contenedor.addView(
                textoView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            tarjeta.addView(
                contenedor,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            val params = ConstraintLayout.LayoutParams(
                0,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topToBottom = anclaInferiorId
                startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                topMargin = marginTopPx
            }

            clContenidoExpediente.addView(tarjeta, params)
            tarjetasHistorialDinamicas.add(tarjeta)
            anclaInferiorId = tarjeta.id
        }

        val pieParams = txtPieExpediente.layoutParams as ConstraintLayout.LayoutParams
        pieParams.topToBottom = anclaInferiorId
        txtPieExpediente.layoutParams = pieParams
    }

    fun mostrarError(mensaje: String) { // muestra un mensaje cuando algo sale mal
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}