package com.example.servicios_medicos.vista

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.servicios_medicos.Data.dataDetalleCampaniaJN
import com.example.servicios_medicos.R
import com.example.servicios_medicos.adaptador.clsRequisitosAdaptadorJN
import com.example.servicios_medicos.presentador.clsDetalleCampaniaPresentadorN
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class DetalleCampaniaActivityN : AppCompatActivity() {

    private lateinit var presenter: clsDetalleCampaniaPresentadorN

    private lateinit var btnRegresar: ImageButton

    private lateinit var cardImagenCampania: MaterialCardView
    private lateinit var imgCampania: ImageView

    private lateinit var txtCategoria: TextView
    private lateinit var txtNombreCampania: TextView
    private lateinit var txtLema: TextView
    private lateinit var cgEtiquetas: ChipGroup

    private lateinit var txtFechas: TextView
    private lateinit var txtHorario: TextView
    private lateinit var txtUbicacion: TextView

    private lateinit var txtDescripcion: TextView
    private lateinit var rvRequisitos: RecyclerView
    private lateinit var adapterRequisitos: clsRequisitosAdaptadorJN

    private var campaniaActual: dataDetalleCampaniaJN? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_campania_n)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), object : OnApplyWindowInsetsListener {
            override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                return insets
            }
        })

        // 1. Enlazar componentes XML
        btnRegresar = findViewById(R.id.btnRegresar)

        cardImagenCampania = findViewById(R.id.cardImagenCampania)
        imgCampania = findViewById(R.id.imgCampania)

        txtCategoria = findViewById(R.id.txtCategoria)
        txtNombreCampania = findViewById(R.id.txtNombreCampania)
        txtLema = findViewById(R.id.txtLema)
        cgEtiquetas = findViewById(R.id.cgEtiquetas)

        txtFechas = findViewById(R.id.txtFechas)
        txtHorario = findViewById(R.id.txtHorario)
        txtUbicacion = findViewById(R.id.txtUbicacion)

        txtDescripcion = findViewById(R.id.txtDescripcion)
        rvRequisitos = findViewById(R.id.rvRequisitos)
        rvRequisitos.layoutManager = LinearLayoutManager(this)
        adapterRequisitos = clsRequisitosAdaptadorJN(emptyList())
        rvRequisitos.adapter = adapterRequisitos

        // 2. Obtener datos enviados al Activity
        val tokenExtra = intent.getStringExtra("token")
        var token = ""
        if (tokenExtra != null) {
            token = tokenExtra
        }
        val idCampania = intent.getIntExtra("id_campania", 0)

        // 3. Inicializar presentador, listeners y cargar detalle
        presenter = clsDetalleCampaniaPresentadorN(this)
        configurarListeners()

        if (token.isNotEmpty() && idCampania > 0) {
            presenter.cargarDetalleCampania(token, idCampania)
        } else {
            mostrarError("No se recibieron los datos de la campaña")
        }
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener {
            finish()
        }
    }

    fun mostrarCargando(cargando: Boolean) {
    }

    fun mostrarDetalleCampania(detalle: dataDetalleCampaniaJN) {
        campaniaActual = detalle

        var anio = "2026"
        if (detalle.fechaInicio.length >= 4) {
            anio = detalle.fechaInicio.substring(0, 4)
        }

        var categoriaTexto = "Salud preventiva"
        val categoriaActual = detalle.categoria
        if (categoriaActual != null && categoriaActual.isNotBlank()) {
            categoriaTexto = categoriaActual
        }
        txtCategoria.text = "$categoriaTexto · $anio"

        txtNombreCampania.text = detalle.titulo

        cargarImagenCampania(detalle.imagenUrl)

        val lemaActual = detalle.lema
        if (lemaActual != null && lemaActual.isNotBlank()) {
            txtLema.text = lemaActual
            txtLema.visibility = View.VISIBLE
        } else {
            txtLema.visibility = View.GONE
        }

        cargarEtiquetas(detalle.etiquetas)

        txtFechas.text = formatearFechasDetalle(detalle.fechaInicio, detalle.fechaFin)
        txtHorario.text = "${detalle.horario} hrs."
        txtUbicacion.text = detalle.lugar

        txtDescripcion.text = detalle.descripcion

        val listaReq = parsearRequisitos(detalle.requisitos)
        adapterRequisitos.actualizarLista(listaReq)
    }

    private fun cargarImagenCampania(url: String?) {
        if (url == null || url.isBlank()) {
            Glide.with(this).clear(imgCampania)
            cardImagenCampania.visibility = View.GONE
            return
        }

        cardImagenCampania.visibility = View.VISIBLE
        Glide.with(this)
            .load(url)
            .centerCrop()
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    cardImagenCampania.visibility = View.GONE
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }
            })
            .into(imgCampania)
    }

    private fun cargarEtiquetas(etiquetas: List<String>) {
        cgEtiquetas.removeAllViews()
        if (etiquetas.isEmpty()) {
            cgEtiquetas.visibility = View.GONE
            return
        }
        cgEtiquetas.visibility = View.VISIBLE
        for (texto in etiquetas) {
            val chip = Chip(this, null, com.google.android.material.R.attr.chipStyle)
            chip.text = texto
            chip.isClickable = false
            chip.isCheckable = false
            chip.setChipBackgroundColorResource(R.color.color_fondo_azul_claro)
            chip.setTextColor(getColor(R.color.color_enlace))
            chip.chipStrokeWidth = 0f
            cgEtiquetas.addView(chip)
        }
    }

    private fun parsearRequisitos(requisitosRaw: String?): List<String> {
        if (requisitosRaw == null || requisitosRaw.isBlank()) {
            return listOf("No se especificaron requisitos adicionales.")
        }
        val resultado = ArrayList<String>()
        val partes = requisitosRaw.split("\n", ";", "•")
        for (parte in partes) {
            val limpio = parte.trim()
            if (limpio.isNotEmpty()) {
                resultado.add(limpio)
            }
        }
        return resultado
    }

    private fun formatearFechasDetalle(inicio: String, fin: String): String {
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

            val claveMes = pFin[1]
            var mes = claveMes
            val mesEncontrado = meses[claveMes]
            if (mesEncontrado != null) {
                mes = mesEncontrado
            }

            val anio = pFin[0]
            if (diaIni == diaFin) {
                "$diaIni de $mes de $anio."
            } else {
                "$diaIni al $diaFin de $mes de $anio."
            }
        } catch (e: Exception) {
            inicio
        }
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}