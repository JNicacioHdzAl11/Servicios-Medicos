package com.example.servicios_medicos.vista

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.Data.dataConsultaJN
import com.example.servicios_medicos.R
import com.example.servicios_medicos.adaptador.clsConsultaAdaptadorJN
import com.example.servicios_medicos.presentador.clsHistorialConsultaPresentadorJN

class HistorialConsultaJN : AppCompatActivity(), clsConsultaAdaptadorJN.OnConsultaClickListener {

    private lateinit var btnRegresar: ImageButton
    private lateinit var rvHistorialConsultas: RecyclerView
    private lateinit var adaptador: clsConsultaAdaptadorJN
    private lateinit var presentador: clsHistorialConsultaPresentadorJN

    private var token: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_historial_consulta_jn)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        enlazarVistas()
        configurarRecyclerView()
        configurarNavegacion()

        presentador = clsHistorialConsultaPresentadorJN(this)

        token = intent.getStringExtra("token") ?: ""
        if (token.isNotBlank()) {
            presentador.cargarHistorialConsultas(token)
        } else {
            mostrarMensaje("No se recibió token de sesión")
        }
    }

    private fun enlazarVistas() {
        btnRegresar = findViewById(R.id.btnRegresar)
        rvHistorialConsultas = findViewById(R.id.rvHistorialConsultas)
    }

    private fun configurarRecyclerView() {
        adaptador = clsConsultaAdaptadorJN(emptyList(), this)
        rvHistorialConsultas.layoutManager = LinearLayoutManager(this)
        rvHistorialConsultas.adapter = adaptador
    }

    private fun configurarNavegacion() {
        btnRegresar.setOnClickListener {
            finish()
        }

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
        adaptador.actualizarLista(lista)
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    override fun onConsultaItemClick(consulta: dataConsultaJN) {
        val intent = Intent(this, DetalleDiagnosticoJN::class.java).apply {
            putExtra("token", token)
            putExtra("id_consulta", consulta.idConsulta)
        }
        startActivity(intent)
    }

    override fun onDescargarRecetaClick(consulta: dataConsultaJN) {
        // Sin acción en esta pantalla
    }
}