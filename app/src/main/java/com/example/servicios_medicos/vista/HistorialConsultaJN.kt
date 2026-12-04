package com.example.servicios_medicos.vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.Data.dataConsultaJN
import com.example.servicios_medicos.R
import com.example.servicios_medicos.adaptador.clsConsultaAdaptadorJN
import com.example.servicios_medicos.presentador.clsHistorialConsultaPresentadorJN

class HistorialConsultaJN : AppCompatActivity(), clsConsultaAdaptadorJN.OnConsultaClickListener {

    private lateinit var presenter: clsHistorialConsultaPresentadorJN

    private lateinit var btnRegresar: ImageButton
    private lateinit var rvHistorialConsultas: RecyclerView
    private lateinit var adapterConsultas: clsConsultaAdaptadorJN

    private var token: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial_consulta_jn)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), object : OnApplyWindowInsetsListener {
            override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                return insets
            }
        })

        // 1. Enlazar componentes XML
        enlazarVistas()

        // 2. Obtener datos enviados al Activity
        val tokenExtra = intent.getStringExtra("token")
        if (tokenExtra != null) {
            token = tokenExtra
        }

        // 3. Inicializar presentador, listeners y cargar historial
        presenter = clsHistorialConsultaPresentadorJN(this)
        configurarListeners()
        configurarBotonAtras()

        if (token.isNotBlank()) {
            presenter.cargarHistorialConsultas(token)
        } else {
            mostrarMensaje("No se recibió token de sesión")
        }
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        rvHistorialConsultas = findViewById(R.id.rvHistorialConsultas)

        adapterConsultas = clsConsultaAdaptadorJN(emptyList(), this)
        rvHistorialConsultas.layoutManager = LinearLayoutManager(this)
        rvHistorialConsultas.adapter = adapterConsultas
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener {
            finish()
        }
    }

    private fun configurarBotonAtras() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }

    fun mostrarHistorial(lista: List<dataConsultaJN>) {
        if (lista.isEmpty()) {
            mostrarMensaje("Aún no tienes consultas registradas")
        }
        adapterConsultas.actualizarLista(lista)
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    override fun onConsultaItemClick(consulta: dataConsultaJN) {
        val intent = Intent(this, DetalleDiagnosticoJN::class.java)
        intent.putExtra("token", token)
        intent.putExtra("id_consulta", consulta.idConsulta)
        startActivity(intent)
    }


}