package com.example.netroutes_dis_nav

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CitasActivity : AppCompatActivity() {

    private lateinit var listaCitas: MutableList<CitaEntity>
    private lateinit var adapter: CitasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        listaCitas = mutableListOf()

        configurarPantalla()
        cargarCitasDesdeRoom()
    }

    private fun configurarPantalla() {
        setContentView(R.layout.activity_citas)

        val rvCitas =
            findViewById<RecyclerView>(R.id.rvCitas)

        rvCitas.layoutManager =
            LinearLayoutManager(this)

        val btnAgregarCita =
            findViewById<Button>(R.id.btnAgregarCita)

        val btnSalirCitas =
            findViewById<Button>(R.id.btnSalirCitas)

        adapter = CitasAdapter(
            citas = listaCitas,

            onConfirmarClick = { cita ->

                lifecycleScope.launch(Dispatchers.IO) {
                    val db = AppDatabase.getDatabase(this@CitasActivity)
                    db.citaDao().confirmarCita(cita.id)

                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@CitasActivity,
                            "Cita confirmada. Recordatorio activado",
                            Toast.LENGTH_SHORT
                        ).show()

                        cargarCitasDesdeRoom()
                    }
                }
            },

            onAnularClick = { cita, position ->

                lifecycleScope.launch(Dispatchers.IO) {
                    val db = AppDatabase.getDatabase(this@CitasActivity)
                    db.citaDao().eliminar(cita)

                    withContext(Dispatchers.Main) {
                        adapter.eliminarEnPosicion(position)

                        Toast.makeText(
                            this@CitasActivity,
                            "Cita anulada",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )

        rvCitas.adapter = adapter

        btnAgregarCita.setOnClickListener {
            val intent = Intent(this, AgendamientoActivity::class.java)
            startActivity(intent)
        }

        btnSalirCitas.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun cargarCitasDesdeRoom() {
        lifecycleScope.launch {

            val citasGuardadas = withContext(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(this@CitasActivity)
                db.citaDao().obtenerTodas()
            }

            listaCitas.clear()
            listaCitas.addAll(citasGuardadas)

            adapter.notifyDataSetChanged()
        }
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            cargarCitasDesdeRoom()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        configurarPantalla()
        cargarCitasDesdeRoom()

        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            Toast.makeText(
                this,
                "Modo horizontal activado",
                Toast.LENGTH_SHORT
            ).show()
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            Toast.makeText(
                this,
                "Modo vertical activado",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}