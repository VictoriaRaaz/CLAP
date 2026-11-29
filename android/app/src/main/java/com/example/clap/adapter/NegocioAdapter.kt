package com.example.clap.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.clap.R
import com.example.clap.model.Negocio
import com.google.android.material.button.MaterialButton

class NegocioAdapter(

    private val negocios: List<Negocio>,
    private val onDetalleClick: (Negocio) -> Unit,
    private val onEditarClick: (Negocio) -> Unit,
    private val onEliminarClick: (Negocio) -> Unit

) : RecyclerView.Adapter<NegocioAdapter.NegocioViewHolder>() {
    class NegocioViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvNombreNegocio: TextView = itemView.findViewById(R.id.tvNombreNegocio)

        val tvCategoriaNegocio: TextView = itemView.findViewById(R.id.tvCategoriaNegocio)

        val ivDetalleNegocio: ImageView =
            itemView.findViewById(R.id.ivDetalleNegocio)

        val btnEdit: MaterialButton =
            itemView.findViewById(R.id.btnEdit)

        val btnDelete: MaterialButton =
            itemView.findViewById(R.id.btnDelete)
    }


    //Muestra el número de elementos que se mostrarán
    override fun getItemCount(): Int {
        return negocios.size
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NegocioViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_negocio, parent, false)

        return NegocioViewHolder(vista)
    }


    override fun onBindViewHolder(
        holder: NegocioViewHolder,
        position: Int
    ) {
        val negocio = negocios[position]

        holder.tvNombreNegocio.text = negocio.nombreNegocio

        holder.tvCategoriaNegocio.text = negocio.categorias
            ?.joinToString(" · ") {it.nombreCategoria}

        holder.ivDetalleNegocio.setOnClickListener {
            onDetalleClick(negocio)
        }

        holder.btnEdit.setOnClickListener {
            onEditarClick(negocio)
        }

        holder.btnDelete.setOnClickListener {
            onEliminarClick(negocio)
        }
    }
}