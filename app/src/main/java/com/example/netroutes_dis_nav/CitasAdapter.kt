package com.example.netroutes_dis_nav

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class CitasAdapter(
    private val citas: MutableList<CitaEntity>,
    private val onConfirmarClick: (CitaEntity) -> Unit,
    private val onAnularClick: (CitaEntity, Int) -> Unit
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

        val btnMapaCita: ImageButton =
            itemView.findViewById(R.id.btnMapaCita)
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
                    "Teléfono: ${cita.telefono}\n" +
                    "Correo: ${cita.correo}\n" +
                    "Modalidad: ${cita.tipoCita}\n" +
                    "Fecha: ${cita.fecha}\n" +
                    "Hora: ${cita.hora}\n" +
                    if (cita.direccion.isNotEmpty()) {
                        "Dirección: ${cita.direccion}"
                    } else {
                        ""
                    }

        holder.btnConfirmarCita.setOnClickListener {
            onConfirmarClick(cita)
        }

        holder.btnAnularCita.setOnClickListener {
            onAnularClick(cita, holder.adapterPosition)
        }

        if (
            cita.tipoCita.equals("Presencial", ignoreCase = true)
            && cita.direccion.isNotEmpty()
        ) {
            holder.btnMapaCita.visibility = View.VISIBLE

            holder.btnMapaCita.setOnClickListener {
                val context = holder.itemView.context
                val uri = Uri.parse(
                    "geo:0,0?q=${Uri.encode(cita.direccion)}"
                )

                val intent = Intent(Intent.ACTION_VIEW, uri)

                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "No se pudo abrir Google Maps",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        } else {
            holder.btnMapaCita.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return citas.size
    }

    fun eliminarEnPosicion(position: Int) {
        if (position >= 0 && position < citas.size) {
            citas.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}