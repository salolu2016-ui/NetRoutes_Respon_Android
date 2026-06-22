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

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Button
import android.content.Intent
import android.app.AlertDialog
import android.view.LayoutInflater
import android.widget.EditText

class ContactosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_contactos)
        val rvContactos = findViewById<RecyclerView>(R.id.rvContactos)

        rvContactos.layoutManager = LinearLayoutManager(this)

        val db = AppDatabase.getDatabase(this)
        val dao = db.contactoDao()
        val btnSalir = findViewById<Button>(R.id.btnSalir)
        val btnNuevoContacto = findViewById<Button>(R.id.btnNuevoContacto)

        btnSalir.setOnClickListener {

            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnNuevoContacto.setOnClickListener {

            val vista = LayoutInflater.from(this)
                .inflate(R.layout.dialog_nuevo_contacto, null)

            val etNombre = vista.findViewById<EditText>(R.id.etNombre)

            etNombre.filters = arrayOf(
                android.text.InputFilter { source, _, _, _, _, _ ->

                    if (source.matches(Regex("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]*"))) {
                        source
                    } else {
                        ""
                    }
                }
            )

            val etEmpresa = vista.findViewById<EditText>(R.id.etEmpresa)
            val etTelefono = vista.findViewById<EditText>(R.id.etTelefono)
            val etCorreo = vista.findViewById<EditText>(R.id.etCorreo)

            AlertDialog.Builder(this)
                .setView(vista)
                .setPositiveButton("Agregar") { _, _ ->

                    val nombre = etNombre.text.toString().trim()
                    val empresa = etEmpresa.text.toString().trim()
                    val telefono = etTelefono.text.toString().trim()
                    val correo = etCorreo.text.toString().trim()

                    if (nombre.isEmpty()) {
                        etNombre.error = "Ingrese el nombre"
                        return@setPositiveButton
                    }

                    if (!nombre.matches(Regex("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+"))) {
                        etNombre.error = "Ingrese un nombre válido"
                        return@setPositiveButton
                    }

                    if (telefono.isEmpty()) {
                        etTelefono.error = "Ingrese el teléfono"
                        return@setPositiveButton
                    }

                    if (!telefono.matches(Regex("^\\+?[0-9]{1,13}$"))) {
                        etTelefono.error = "Ingrese un teléfono válido"
                        return@setPositiveButton
                    }

                    if (correo.isEmpty()) {
                        etCorreo.error = "Ingrese el correo"
                        return@setPositiveButton
                    }

                    if (!correo.contains("@")) {
                        etCorreo.error = "Ingrese un email válido"

                        Toast.makeText(
                            this@ContactosActivity,
                            "Ingrese un email válido",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setPositiveButton
                    }

                    val contacto = ContactoEntity(
                        nombre = nombre,
                        empresa = empresa,
                        telefono = telefono,
                        correo = correo
                    )

                    lifecycleScope.launch {

                        withContext(Dispatchers.IO) {
                            dao.insertar(contacto)
                        }

                        val contactosActualizados = withContext(Dispatchers.IO) {
                            dao.obtenerTodos()
                        }

                        rvContactos.adapter = ContactoAdapter(contactosActualizados)

                        Toast.makeText(
                            this@ContactosActivity,
                            "Contacto agregado",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }                .setNegativeButton("Cancelar", null)
                .show()
        }



        lifecycleScope.launch {

            val contactos = withContext(Dispatchers.IO) {
                dao.obtenerTodos()
            }

            rvContactos.adapter = ContactoAdapter(contactos)

            Toast.makeText(
                this@ContactosActivity,
                "Contactos encontrados: ${contactos.size}",
                Toast.LENGTH_LONG
            ).show()
        }


    }
}