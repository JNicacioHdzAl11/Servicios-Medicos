package com.example.servicios_medicos.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.Data.dataConsultaJN
import com.example.servicios_medicos.R
import com.google.android.material.button.MaterialButton

class clsConsultaAdaptadorJN(
    private var listaConsultas: List<dataConsultaJN>,
    private val listener: OnConsultaClickListener
) : RecyclerView.Adapter<clsConsultaAdaptadorJN.ConsultaViewHolder>() {

    interface OnConsultaClickListener {
        fun onConsultaItemClick(consulta: dataConsultaJN)
    }

    class ConsultaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtFecha: TextView = itemView.findViewById(R.id.txtFecha)
        val txtServicio: TextView = itemView.findViewById(R.id.txtServicio)
        val txtMedico: TextView = itemView.findViewById(R.id.txtMedico)
        val btnDetalleDiagnostico: MaterialButton = itemView.findViewById(R.id.btnDetalleDiagnostico)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConsultaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_consulta, parent, false)
        return ConsultaViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConsultaViewHolder, position: Int) {
        val consulta = listaConsultas[position]

        holder.txtFecha.text = formatearFechaCorta(consulta.fechaConsulta)

        var servicioTexto = "Consulta médica"
        val motivoSeguro = consulta.motivo
        if (motivoSeguro != null && motivoSeguro.isNotBlank()) {
            servicioTexto = motivoSeguro.trim()
        }
        holder.txtServicio.text = servicioTexto

        var doctoraTexto = "Médico asignado"
        val doctoraSegura = consulta.doctora
        if (doctoraSegura != null && doctoraSegura.isNotBlank()) {
            doctoraTexto = doctoraSegura.trim()
        }
        holder.txtMedico.text = "$doctoraTexto · Consulta concluida"

        holder.btnDetalleDiagnostico.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                listener.onConsultaItemClick(consulta)
            }
        })


    }

    override fun getItemCount(): Int {
        return listaConsultas.size
    }

    fun actualizarLista(nuevaLista: List<dataConsultaJN>) {
        listaConsultas = nuevaLista
        notifyDataSetChanged()
    }

    private fun formatearFechaCorta(fechaRaw: String?): String {
        if (fechaRaw == null || fechaRaw.isBlank()) {
            return "Sin fecha"
        }
        return try {
            val meses = mapOf(
                "01" to "ene", "02" to "feb", "03" to "mar", "04" to "abr",
                "05" to "may", "06" to "jun", "07" to "jul", "08" to "ago",
                "09" to "sep", "10" to "oct", "11" to "nov", "12" to "dic"
            )
            val soloFecha = fechaRaw.trim().split(" ")[0]
            val partes = soloFecha.split("-")
            val dia = partes[2]

            val claveMes = partes[1]
            var mes = claveMes
            val mesEncontrado = meses[claveMes]
            if (mesEncontrado != null) {
                mes = mesEncontrado
            }

            val anio = partes[0]
            "$dia $mes $anio"
        } catch (e: Exception) {
            fechaRaw
        }
    }
}