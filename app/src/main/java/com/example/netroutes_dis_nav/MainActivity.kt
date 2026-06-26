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

package com.example.netroutes_dis_nav

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Button
import android.widget.Toast
import android.app.AlertDialog
import android.widget.EditText
import android.widget.LinearLayout
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val btnIngresar = findViewById<Button>(R.id.Ingresar)
        /*
                btnIngresar.setOnClickListener {
                    Toast.makeText(
                        this,
                        "Login en construcción",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                  val btnRegistrarse = findViewById<Button>(R.id.Registrarse)


                        startActivity(intent)
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

                        btnIngresar.setOnClickListener {

                            val intent = Intent(this, RegistroActivity::class.java)
                            startActivity(intent)
                            Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show()
                        }


                btnRegistrarse.setOnClickListener {

                    val intent = Intent(this, RegistroActivity::class.java)
                    startActivity(intent)
                    Toast.makeText(this, "Registre sus datos", Toast.LENGTH_SHORT).show()
                }
        */

        btnIngresar.setOnClickListener {
            mostrarDialogoLogin()
        }

        val btnRegistrarse = findViewById<Button>(R.id.Registrarse)

        btnRegistrarse.setOnClickListener {

            Toast.makeText(
                this,
                "Registrarse presionado",
                Toast.LENGTH_SHORT
            ).show()

            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun mostrarDialogoLogin() {

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 20, 50, 10)

        val etEmail = EditText(this)
        etEmail.hint = "E-mail"
        etEmail.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        val etPassword = EditText(this)
        etPassword.hint = "Password"
        etPassword.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD

        layout.addView(etEmail)
        layout.addView(etPassword)

        val dialogo = AlertDialog.Builder(this)
            .setTitle("Ingrese sus credenciales:")
            .setView(layout)
            .setPositiveButton("Continuar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialogo.setOnShowListener {

            val btnContinuar =
                dialogo.getButton(AlertDialog.BUTTON_POSITIVE)

            btnContinuar.setOnClickListener {

                val email = etEmail.text.toString().trim()
                val password = etPassword.text.toString().trim()

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Ingrese email y password",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                lifecycleScope.launch(Dispatchers.IO) {

                    val db = AppDatabase.getDatabase(this@MainActivity)

                    val usuario =
                        db.usuarioDao().validarLogin(email, password)

                    withContext(Dispatchers.Main) {

                        if (usuario != null) {
                            Toast.makeText(
                                this@MainActivity,
                                "Ingreso exitoso",
                                Toast.LENGTH_SHORT
                            ).show()

                            dialogo.dismiss()

                            val intent = Intent(
                                this@MainActivity,
                                HomeActivity::class.java
                            )
                            startActivity(intent)

                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                "No hay un usuario con esos datos",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        dialogo.show()
    }

}