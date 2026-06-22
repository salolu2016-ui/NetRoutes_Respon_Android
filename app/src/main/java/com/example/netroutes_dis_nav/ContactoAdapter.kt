package com.example.netroutes_dis_nav
/*
Tarea 3
Diana Luna
Diplomado de Diseño y Programación de Apps
ING2451 - PROGRAMACIÓN DE APPS PARA ANDROID - (A74)
14/06/2026
Reto de aprendizaje 3. Aplicación para gestionar contactos en Android: NetRoutes

Aplicación Android desarrollada para la gestión de contactos y el agendamiento de citas utilizando una base de datos local SQLite implementada mediante Room.

La aplicación permite al usuario:

1. Crear, visualizar, editar y eliminar contactos mediante operaciones CRUD almacenadas en la base de datos local.

2. Gestionar la información de los contactos incluyendo nombre, empresa, teléfono y correo electrónico, con validaciones de datos para garantizar la integridad de la información.

3. Consultar los contactos registrados a través de un RecyclerView con opciones de visualización, edición y eliminación.

4. Seleccionar contactos almacenados en la base de datos para el agendamiento de citas mediante un Spinner conectado dinámicamente a Room.

5. Programar citas virtuales o presenciales, seleccionar fecha y hora, registrar direcciones para reuniones presenciales y visualizar una confirmación con el resumen completo de la cita.
 */

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import android.app.AlertDialog
import android.widget.EditText
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ContactoAdapter(
    private var contactos: List<ContactoEntity>
) : RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {

    class ContactoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvEmpresa: TextView = itemView.findViewById(R.id.tvEmpresa)
        val tvTelefono: TextView = itemView.findViewById(R.id.tvTelefono)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)

        val btnVer: ImageButton = itemView.findViewById(R.id.btnVer)
        val btnEditar: ImageButton = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacto, parent, false)

        return ContactoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ContactoViewHolder,
        position: Int
    ) {

        val contacto = contactos[position]

        holder.tvNombre.text = contacto.nombre
        holder.tvEmpresa.text = contacto.empresa
        holder.tvTelefono.text = contacto.telefono
        holder.tvEmail.text = contacto.correo

        holder.btnVer.setOnClickListener {

            val vista = LayoutInflater.from(holder.itemView.context)
                .inflate(R.layout.dialog_ver_contacto, null)

            val tvNombreVer =
                vista.findViewById<TextView>(R.id.tvNombreVer)

            val tvEmpresaVer =
                vista.findViewById<TextView>(R.id.tvEmpresaVer)

            val tvTelefonoVer =
                vista.findViewById<TextView>(R.id.tvTelefonoVer)

            val tvCorreoVer =
                vista.findViewById<TextView>(R.id.tvCorreoVer)

            tvNombreVer.text = "Nombre: ${contacto.nombre}"
            tvEmpresaVer.text = "Empresa: ${contacto.empresa}"
            tvTelefonoVer.text = "Teléfono: ${contacto.telefono}"
            tvCorreoVer.text = "Correo: ${contacto.correo}"

            AlertDialog.Builder(holder.itemView.context)
                .setView(vista)
                .setPositiveButton("Cerrar", null)
                .show()
        }

        holder.btnEditar.setOnClickListener {

            val vista = LayoutInflater.from(holder.itemView.context)
                .inflate(R.layout.dialog_editar_contacto, null)

            val etNombre = vista.findViewById<EditText>(R.id.etNombreEditar)
            val etEmpresa = vista.findViewById<EditText>(R.id.etEmpresaEditar)
            val etTelefono = vista.findViewById<EditText>(R.id.etTelefonoEditar)
            val etCorreo = vista.findViewById<EditText>(R.id.etCorreoEditar)

            etNombre.setText(contacto.nombre)
            etEmpresa.setText(contacto.empresa)
            etTelefono.setText(contacto.telefono)
            etCorreo.setText(contacto.correo)

            AlertDialog.Builder(holder.itemView.context)
                .setView(vista)
                .setPositiveButton("Guardar") { _, _ ->

                    val nombre = etNombre.text.toString().trim()
                    val empresa = etEmpresa.text.toString().trim()
                    val telefono = etTelefono.text.toString().trim()
                    val correo = etCorreo.text.toString().trim()

                    if (nombre.isEmpty()) {
                        Toast.makeText(
                            holder.itemView.context,
                            "Ingrese el nombre",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    if (!nombre.matches(Regex("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+"))) {
                        Toast.makeText(
                            holder.itemView.context,
                            "Ingrese un nombre válido",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    if (telefono.isEmpty()) {
                        Toast.makeText(
                            holder.itemView.context,
                            "Ingrese el teléfono",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    if (!telefono.matches(Regex("^\\+?[0-9]{1,13}$"))) {
                        Toast.makeText(
                            holder.itemView.context,
                            "Ingrese un teléfono válido",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    if (correo.isEmpty()) {
                        Toast.makeText(
                            holder.itemView.context,
                            "Ingrese el correo",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    if (!correo.contains("@")) {
                        Toast.makeText(
                            holder.itemView.context,
                            "Ingrese un E-mail válido",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }

                    val contactoEditado = contacto.copy(
                        nombre = nombre,
                        empresa = empresa,
                        telefono = telefono,
                        correo = correo
                    )

                    CoroutineScope(Dispatchers.Main).launch {

                        val dao = AppDatabase
                            .getDatabase(holder.itemView.context)
                            .contactoDao()

                        val contactosActualizados = withContext(Dispatchers.IO) {
                            dao.actualizar(contactoEditado)
                            dao.obtenerTodos()
                        }

                        contactos = contactosActualizados
                        notifyDataSetChanged()

                        Toast.makeText(
                            holder.itemView.context,
                            "Contacto actualizado",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                .setNegativeButton("Cancelar", null)
                .show()
        }

        holder.btnEliminar.setOnClickListener {

            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Eliminar contacto")
                .setMessage("¿Deseas eliminar a ${contacto.nombre}?")
                .setPositiveButton("Aceptar") { _, _ ->

                    CoroutineScope(Dispatchers.Main).launch {

                        val dao = AppDatabase
                            .getDatabase(holder.itemView.context)
                            .contactoDao()

                        val contactosActualizados = withContext(Dispatchers.IO) {
                            dao.eliminar(contacto)
                            dao.obtenerTodos()
                        }

                        contactos = contactosActualizados
                        notifyDataSetChanged()

                        Toast.makeText(
                            holder.itemView.context,
                            "Contacto eliminado",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

    }

    override fun getItemCount(): Int {
        return contactos.size
    }
}