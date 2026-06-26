package com.example.netroutes_dis_nav

/*
Tarea 3
Diana Luna
Diplomado de Diseño y Programación de Apps
ING2451 - PROGRAMACIÓN DE APPS PARA ANDROID - (A74)
14/06/2026
Reto de aprendizaje 3. Aplicación para gestionar contactos en Android: NetRoutes
*/

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeActivity : AppCompatActivity() {

    private var citaRecordatorioActual: CitaEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        configurarBotones()
        cargarRecordatorioPendiente()
    }

    override fun onResume() {
        super.onResume()
        cargarRecordatorioPendiente()
    }

    private fun configurarBotones() {
        val btnIrAgenda = findViewById<Button>(R.id.btnIrAgenda)

        btnIrAgenda.setOnClickListener {
            val intent = Intent(this, AgendamientoActivity::class.java)
            startActivity(intent)
        }

        val btnSalir = findViewById<Button>(R.id.btnSalir)

        btnSalir.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        val btnContactos = findViewById<Button>(R.id.btnContactos)

        btnContactos.setOnClickListener {
            val intent = Intent(this, ContactosActivity::class.java)
            startActivity(intent)
        }

        val btnCitasProgramadas = findViewById<Button>(R.id.btnCitasProgramadas)

        btnCitasProgramadas.setOnClickListener {
            val intent = Intent(this, CitasActivity::class.java)
            startActivity(intent)
        }
    }

    private fun cargarRecordatorioPendiente() {
        lifecycleScope.launch {
            val citaPendiente = withContext(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(this@HomeActivity)
                db.citaDao().obtenerRecordatorioPendiente()
            }

            citaRecordatorioActual = citaPendiente

            if (citaPendiente != null) {
                mostrarBannerRecordatorio(citaPendiente)
            } else {
                ocultarBannerRecordatorio()
            }
        }
    }

    private fun mostrarBannerRecordatorio(cita: CitaEntity) {
        val layoutBanner =
            findViewById<View>(R.id.includeBannerRecordatorio)

        val tvMensaje =
            findViewById<TextView>(R.id.tvMensajeRecordatorio)

        val tvDetalle =
            findViewById<TextView>(R.id.tvDetalleRecordatorio)

        val tvDireccion =
            findViewById<TextView>(R.id.tvDireccionRecordatorio)

        val btnCerrar =
            findViewById<TextView>(R.id.btnCerrarRecordatorio)

        layoutBanner.visibility = View.VISIBLE

        tvMensaje.text =
            "Tienes una cita confirmada con ${cita.contacto}."

        tvDetalle.text =
            "📅 ${cita.fecha}   🕒 ${cita.hora}   ${cita.tipoCita}"

        if (cita.tipoCita.equals("Presencial", ignoreCase = true)
            && cita.direccion.isNotEmpty()
        ) {
            tvDireccion.visibility = View.VISIBLE
            tvDireccion.text = "📍 ${cita.direccion}"
        } else {
            tvDireccion.visibility = View.GONE
        }

        btnCerrar.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(this@HomeActivity)

                citaRecordatorioActual?.let {
                    db.citaDao().cerrarRecordatorio(it.id)
                }

                withContext(Dispatchers.Main) {
                    ocultarBannerRecordatorio()
                }
            }
        }
    }

    private fun ocultarBannerRecordatorio() {
        val layoutBanner =
            findViewById<View>(R.id.includeBannerRecordatorio)

        layoutBanner.visibility = View.GONE
    }
}