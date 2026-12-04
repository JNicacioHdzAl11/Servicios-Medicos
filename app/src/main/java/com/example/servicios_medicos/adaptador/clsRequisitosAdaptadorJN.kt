package com.example.servicios_medicos.adaptador

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.servicios_medicos.R

class clsRequisitosAdaptadorJN(
    private var listaRequisitos: List<String>
) : RecyclerView.Adapter<clsRequisitosAdaptadorJN.RequisitoViewHolder>() {

    class RequisitoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtRequisito: TextView = itemView.findViewById(R.id.txtRequisito)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequisitoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_requisito, parent, false)
        return RequisitoViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequisitoViewHolder, position: Int) {
        val requisito = listaRequisitos[position]
        holder.txtRequisito.text = requisito
    }

    override fun getItemCount(): Int {
        return listaRequisitos.size
    }

    fun actualizarLista(nuevaLista: List<String>) {
        listaRequisitos = nuevaLista
        notifyDataSetChanged()
    }
}