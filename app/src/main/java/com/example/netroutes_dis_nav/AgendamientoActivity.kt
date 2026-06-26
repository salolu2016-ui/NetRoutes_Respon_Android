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
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.app.DatePickerDialog
import java.util.Calendar
import android.widget.ImageView
import android.app.TimePickerDialog
import android.widget.Button
import android.widget.EditText
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.app.AlarmManager
import android.app.PendingIntent

class AgendamientoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agendamiento)

        val rbVirtual = findViewById<RadioButton>(R.id.citavirtual)
        val rbPresencial = findViewById<RadioButton>(R.id.citapresencial)

        val tvZoom = findViewById<TextView>(R.id.tvZoom)
        val layoutDireccion = findViewById<LinearLayout>(R.id.layoutDireccion)
        val tvFechaElegida = findViewById<TextView>(R.id.tvFechaElegida)
        val imgHora = findViewById<ImageView>(R.id.imgHora)
        val tvHoraElegida = findViewById<TextView>(R.id.tvHoraElegida)
        val btnAgendar = findViewById<Button>(R.id.agendar)

        val layoutConfirmacion =
            findViewById<LinearLayout>(R.id.layoutConfirmacion)

        val tvMensajeConfirmacion =
            findViewById<TextView>(R.id.tvMensajeConfirmacion)

        val btnSalir =
            findViewById<Button>(R.id.btnSalir)

        val cancelar2 =
            findViewById<Button>(R.id.cancelar2)

        rbVirtual.setOnClickListener {
            tvZoom.visibility = View.VISIBLE
            layoutDireccion.visibility = View.GONE
        }

        rbPresencial.setOnClickListener {
            tvZoom.visibility = View.GONE
            layoutDireccion.visibility = View.VISIBLE
        }


        val imgCalendario = findViewById<ImageView>(R.id.imgCalendario)

        imgCalendario.setOnClickListener {

            val calendario = Calendar.getInstance()

            val anio = calendario.get(Calendar.YEAR)
            val mes = calendario.get(Calendar.MONTH)
            val dia = calendario.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->

                    tvFechaElegida.text = "$dayOfMonth/${month + 1}/$year"
                    tvFechaElegida.visibility = View.VISIBLE

                },
                anio,
                mes,
                dia
            )

            datePicker.show()
        }

        imgHora.setOnClickListener {

            val calendario = Calendar.getInstance()

            val hora = calendario.get(Calendar.HOUR_OF_DAY)
            val minuto = calendario.get(Calendar.MINUTE)

            val timePicker = TimePickerDialog(
                this,
                { _, selectedHour, selectedMinute ->

                    tvHoraElegida.text =
                        String.format("%02d:%02d", selectedHour, selectedMinute)

                    tvHoraElegida.visibility = View.VISIBLE
                },
                hora,
                minuto,
                true
            )

            timePicker.show()
        }

        val spinnerContacto = findViewById<Spinner>(R.id.spContacto)

        btnAgendar.setOnClickListener {

            if (spinnerContacto.selectedItem == null) {
                Toast.makeText(
                    this,
                    "Primero registre un contacto",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val contactoSeleccionado =
                spinnerContacto.selectedItem as ContactoEntity

            val fecha = tvFechaElegida.text.toString()
            val hora = tvHoraElegida.text.toString()

            val tipoCita =
                if (rbVirtual.isChecked) {
                    "Virtual"
                } else {
                    "Presencial"
                }

            val direccion =
                if (rbPresencial.isChecked) {
                    findViewById<EditText>(R.id.etDireccion).text.toString()
                } else {
                    ""
                }

            if (rbVirtual.isChecked) {

                tvMensajeConfirmacion.text =
                    "Su cita virtual ha sido agendada con:\n\n" +
                            "👤 ${contactoSeleccionado.nombre}\n\n" +
                            "🏢 ${contactoSeleccionado.empresa}\n\n" +
                            "📞 ${contactoSeleccionado.telefono}\n\n" +
                            "📧 ${contactoSeleccionado.correo}\n\n" +
                            "📅 $fecha\n\n" +
                            "🕒 $hora"

            } else {

                val direccion =
                    findViewById<EditText>(R.id.etDireccion)
                        .text.toString()

                tvMensajeConfirmacion.text =
                    "Su cita presencial ha sido agendada con:\n\n" +
                            "👤 ${contactoSeleccionado.nombre}\n\n" +
                            "🏢 ${contactoSeleccionado.empresa}\n\n" +
                            "📞 ${contactoSeleccionado.telefono}\n\n" +
                            "📧 ${contactoSeleccionado.correo}\n\n" +
                            "📅 $fecha\n\n" +
                            "🕒 $hora\n\n" +
                            "📍 $direccion"
            }

            layoutConfirmacion.visibility = View.VISIBLE

            val nuevaCita = CitaEntity(
                contacto = contactoSeleccionado.nombre,
                empresa = contactoSeleccionado.empresa,
                telefono = contactoSeleccionado.telefono,
                correo = contactoSeleccionado.correo,
                tipoCita = tipoCita,
                fecha = fecha,
                hora = hora,
                direccion = direccion
            )

            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(this@AgendamientoActivity)
                db.citaDao().insertar(nuevaCita)
            }

            Toast.makeText(this, "Cita creada correctamente", Toast.LENGTH_SHORT).show()

            programarAlarma(contactoSeleccionado.nombre)
        }

        btnSalir.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()

        }

        cancelar2.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
            Toast.makeText(this, "Usuario no registrado", Toast.LENGTH_SHORT).show()
        }


        // Obtiene los contactos almacenados en Room
        // para cargarlos dinámicamente en el Spinner
        val db = AppDatabase.getDatabase(this)
        val dao = db.contactoDao()

        // Recupera los contactos registrados en la base de datos
        // y los muestra en el Spinner de selección
        lifecycleScope.launch {

            val contactos = withContext(Dispatchers.IO) {
                dao.obtenerTodos()
            }

            val adapter = ArrayAdapter(
                this@AgendamientoActivity,
                android.R.layout.simple_spinner_item,
                contactos
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinnerContacto.adapter = adapter
        }
    }

    private fun programarAlarma(nombreContacto: String) {

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        val intent = Intent(this, AlarmaCitaReceiver::class.java)
        intent.putExtra("nombre_contacto", nombreContacto)

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val tiempoAlarma = System.currentTimeMillis() + 5 * 60 * 1000

        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            tiempoAlarma,
            pendingIntent
        )

        Toast.makeText(
            this,
            "Alarma programada para dentro de 5 minutos",
            Toast.LENGTH_SHORT
        ).show()
    }

}