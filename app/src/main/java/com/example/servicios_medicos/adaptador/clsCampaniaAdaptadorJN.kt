package com.example.servicios_medicos.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.Data.dataCampaniaJN
import com.example.servicios_medicos.R
import com.google.android.material.button.MaterialButton

class clsCampaniaAdaptadorJN(
    private var listaCampanias: List<dataCampaniaJN>,
    private val listener: OnCampaniaClickListener
) : RecyclerView.Adapter<clsCampaniaAdaptadorJN.CampaniaViewHolder>() {

    interface OnCampaniaClickListener {
        fun onVerInformacionClick(campania: dataCampaniaJN)
    }

    class CampaniaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgCampania: ImageView = itemView.findViewById(R.id.imgCampania)
        val txtNombreCampania: TextView = itemView.findViewById(R.id.txtNombreCampania)
        val txtFechaCampania: TextView = itemView.findViewById(R.id.txtFechaCampania)
        val txtDetalleCampania: TextView = itemView.findViewById(R.id.txtDetalleCampania)
        val btnVerInformacion: MaterialButton = itemView.findViewById(R.id.btnVerInformacion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CampaniaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_campania, parent, false)
        return CampaniaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CampaniaViewHolder, position: Int) {
        val campania = listaCampanias[position]

        holder.txtNombreCampania.text = campania.titulo

        val fechaCorta = formatearFechaCorta(campania.fechaInicio, campania.fechaFin)
        holder.txtFechaCampania.text = "$fechaCorta · ${campania.horario}"
        holder.txtDetalleCampania.text = "Actividad preventiva · ${campania.lugar}"

        holder.imgCampania.setImageResource(R.drawable.ic_campania)

        holder.btnVerInformacion.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                listener.onVerInformacionClick(campania)
            }
        })
    }

    override fun getItemCount(): Int {
        return listaCampanias.size
    }

    fun actualizarLista(nuevaLista: List<dataCampaniaJN>) {
        listaCampanias = nuevaLista
        notifyDataSetChanged()
    }

    private fun formatearFechaCorta(inicio: String, fin: String): String {
        return try {
            val meses = mapOf(
                "01" to "ene", "02" to "feb", "03" to "mar", "04" to "abr",
                "05" to "may", "06" to "jun", "07" to "jul", "08" to "ago",
                "09" to "sep", "10" to "oct", "11" to "nov", "12" to "dic"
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

            if (diaIni == diaFin) {
                "$diaIni $mes"
            } else {
                "$diaIni–$diaFin $mes"
            }
        } catch (e: Exception) {
            inicio
        }
    }
}