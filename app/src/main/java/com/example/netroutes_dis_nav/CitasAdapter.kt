package com.example.netroutes_dis_nav

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class CitasAdapter(
    private val citas: MutableList<Cita>
) : RecyclerView.Adapter<CitasAdapter.CitaViewHolder>() {

    class CitaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvContactoCita: TextView =
            itemView.findViewById(R.id.tvContactoCita)

        val tvDetalleCita: TextView =
            itemView.findViewById(R.id.tvDetalleCita)

        val btnConfirmarCita: Button =
            itemView.findViewById(R.id.btnConfirmarCita)

        val btnAnularCita: Button =
            itemView.findViewById(R.id.btnAnularCita)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CitaViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cita, parent, false)

        return CitaViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: CitaViewHolder,
        position: Int
    ) {

        val cita = citas[position]

        holder.tvContactoCita.text = cita.contacto

        holder.tvDetalleCita.text =
            "Empresa: ${cita.empresa}\n" +
                    "Fecha: ${cita.fecha}\n" +
                    "Hora: ${cita.hora}"

        holder.btnConfirmarCita.setOnClickListener {

            Toast.makeText(
                holder.itemView.context,
                "Cita confirmada",
                Toast.LENGTH_SHORT
            ).show()
        }

        holder.btnAnularCita.setOnClickListener {

            citas.removeAt(position)

            notifyItemRemoved(position)

            Toast.makeText(
                holder.itemView.context,
                "Cita anulada",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int {

        return citas.size
    }
}