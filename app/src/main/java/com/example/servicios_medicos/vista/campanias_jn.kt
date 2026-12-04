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
import com.example.servicios_medicos.Data.dataCampaniaJN
import com.example.servicios_medicos.R
import com.example.servicios_medicos.adaptador.clsCampaniaAdaptadorJN
import com.example.servicios_medicos.presentador.clsCampaniasPresentadorN
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class campanias_jn : Fragment(), clsCampaniaAdaptadorJN.OnCampaniaClickListener {

    private lateinit var presenter: clsCampaniasPresentadorN

    private lateinit var btnRegresar: ImageButton

    private lateinit var cardVacunacion: MaterialCardView
    private lateinit var txtNombreCampaniaDestacada: TextView
    private lateinit var txtTipoCampaniaDestacada: TextView
    private lateinit var txtDescripcionCampaniaDestacada: TextView
    private lateinit var txtFechaCampaniaDestacada: TextView
    private lateinit var txtLugarCampaniaDestacada: TextView
    private lateinit var btnVerInformacionDestacada: MaterialButton

    private lateinit var rvCampanias: RecyclerView
    private lateinit var adapterCampanias: clsCampaniaAdaptadorJN

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_campanias_jn, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnRegresar = view.findViewById(R.id.btnRegresar)

        cardVacunacion = view.findViewById(R.id.cardVacunacion)
        txtNombreCampaniaDestacada = view.findViewById(R.id.txtNombreCampaniaDestacada)
        txtTipoCampaniaDestacada = view.findViewById(R.id.txtTipoCampaniaDestacada)
        txtDescripcionCampaniaDestacada = view.findViewById(R.id.txtDescripcionCampaniaDestacada)
        txtFechaCampaniaDestacada = view.findViewById(R.id.txtFechaCampaniaDestacada)
        txtLugarCampaniaDestacada = view.findViewById(R.id.txtLugarCampaniaDestacada)
        btnVerInformacionDestacada = view.findViewById(R.id.btnVerInformacionDestacada)

        rvCampanias = view.findViewById(R.id.rvCampanias)
        rvCampanias.layoutManager = LinearLayoutManager(requireContext())
        adapterCampanias = clsCampaniaAdaptadorJN(emptyList(), this)
        rvCampanias.adapter = adapterCampanias

        presenter = clsCampaniasPresentadorN(this)

        configurarListeners()
        configurarBotonAtras()
        cargarDatosIniciales()
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener {
            val bnvNavegacion = requireActivity().findViewById<BottomNavigationView>(R.id.bnvNavegacion)
            bnvNavegacion.selectedItemId = R.id.nav_inicio
        }

        btnVerInformacionDestacada.setOnClickListener {
            val tagCampania = btnVerInformacionDestacada.tag
            if (tagCampania is dataCampaniaJN) {
                seleccionarCampania(tagCampania)
            }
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
            presenter.cargarCampanias(token)
        } else {
            mostrarError("No se recibió token de sesión")
        }
    }

    override fun onVerInformacionClick(campania: dataCampaniaJN) {
        seleccionarCampania(campania)
    }

    fun seleccionarCampania(campania: dataCampaniaJN) {
        abrirDetalleCampania(campania.idCampania)
    }

    fun mostrarCargando(cargando: Boolean) {
        btnVerInformacionDestacada.isEnabled = !cargando
    }

    fun mostrarCampanias(destacada: dataCampaniaJN?, listaCampanias: List<dataCampaniaJN>) {
        if (destacada != null) {
            cardVacunacion.visibility = View.VISIBLE
            txtNombreCampaniaDestacada.text = destacada.titulo
            txtTipoCampaniaDestacada.text = "Jornada preventiva"
            txtDescripcionCampaniaDestacada.text = destacada.descripcion
            txtFechaCampaniaDestacada.text = formatearFechaLarga(destacada.fechaInicio, destacada.fechaFin)
            txtLugarCampaniaDestacada.text = "${destacada.horario} · ${destacada.lugar}"
            btnVerInformacionDestacada.tag = destacada
        } else {
            cardVacunacion.visibility = View.GONE
            btnVerInformacionDestacada.tag = null
        }

        adapterCampanias.actualizarLista(listaCampanias)
    }

    fun abrirDetalleCampania(idCampania: Int) {
        val tokenExtra = requireActivity().intent.getStringExtra("token")
        var token = ""
        if (tokenExtra != null) {
            token = tokenExtra
        }

        val intent = Intent(requireContext(), DetalleCampaniaActivityN::class.java)
        intent.putExtra("token", token)
        intent.putExtra("id_campania", idCampania)
        startActivity(intent)
    }

    private fun formatearFechaLarga(inicio: String, fin: String): String {
        return try {
            val meses = mapOf(
                "01" to "enero", "02" to "febrero", "03" to "marzo", "04" to "abril",
                "05" to "mayo", "06" to "junio", "07" to "julio", "08" to "agosto",
                "09" to "septiembre", "10" to "octubre", "11" to "noviembre", "12" to "diciembre"
            )
            val pIni = inicio.split("-")
            val pFin = fin.split("-")
            val diaIni = pIni[2].toInt()
            val diaFin = pFin[2].toInt()

            val mesClave = pFin[1]
            var mes = mesClave
            val mesEncontrado = meses[mesClave]
            if (mesEncontrado != null) {
                mes = mesEncontrado
            }

            val anio = pFin[0]
            if (diaIni == diaFin) {
                "$diaIni de $mes de $anio"
            } else {
                "$diaIni–$diaFin de $mes de $anio"
            }
        } catch (e: Exception) {
            inicio
        }
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
    }
}