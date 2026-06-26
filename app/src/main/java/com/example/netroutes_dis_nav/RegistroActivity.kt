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

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.EditText
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        val btnEnviar = findViewById<Button>(R.id.Enviar)
        val cancelar1 = findViewById<Button>(R.id.cancelar1)

        val etNombre = findViewById<EditText>(R.id.et_nombre)
        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val etTelefono = findViewById<EditText>(R.id.et_telefono)


        btnEnviar.setOnClickListener {

            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()

            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || telefono.isEmpty()) {
                Toast.makeText(
                    this,
                    "Complete todos los campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {

                val db = AppDatabase.getDatabase(this@RegistroActivity)

                val usuarioExistente =
                    db.usuarioDao().buscarPorEmail(email)

                if (usuarioExistente != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@RegistroActivity,
                            "El correo ya está registrado",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                val usuario = UsuarioEntity(
                    nombre = nombre,
                    email = email,
                    password = password,
                    telefono = telefono
                )

                db.usuarioDao().insertar(usuario)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@RegistroActivity,
                        "Usuario registrado correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@RegistroActivity, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cancelar1.setOnClickListener {
            finish()
        }

    }
}