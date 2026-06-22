package com.example.netroutes_dis_nav

import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CitasActivity : AppCompatActivity() {

    private lateinit var listaCitas: MutableList<Cita>
    private lateinit var adapter: CitasAdapter
    private lateinit var etNuevaCita: EditText
    private var textoNuevaCita: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nombresGuardados =
            savedInstanceState?.getStringArrayList("lista_citas")

        listaCitas =
            if (nombresGuardados != null) {
                nombresGuardados.map {
                    Cita(
                        it,
                        "Empresa pendiente",
                        "0990000000",
                        "correo@ejemplo.com",
                        "Presencial",
                        "26/06/2026",
                        "10:00",
                        "Quito"
                    )
                }.toMutableList()
            } else {
                obtenerCitasIniciales()
            }

        textoNuevaCita =
            savedInstanceState?.getString("texto_nueva_cita") ?: ""

        configurarPantalla()
    }

    private fun configurarPantalla() {
        setContentView(R.layout.activity_citas)

        val rvCitas =
            findViewById<RecyclerView>(R.id.rvCitas)

        rvCitas.layoutManager =
            LinearLayoutManager(this)

        etNuevaCita =
            findViewById(R.id.etNuevaCita)

        etNuevaCita.setText(textoNuevaCita)

        val btnAgregarCita =
            findViewById<Button>(R.id.btnAgregarCita)

        adapter = CitasAdapter(listaCitas)

        rvCitas.adapter = adapter

        btnAgregarCita.setOnClickListener {

            val nombreContacto =
                etNuevaCita.text.toString().trim()

            if (nombreContacto.isEmpty()) {
                Toast.makeText(
                    this,
                    "Ingrese el nombre del contacto",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val nuevaCita = Cita(
                nombreContacto,
                "Empresa pendiente",
                "0990000000",
                "correo@ejemplo.com",
                "Presencial",
                "26/06/2026",
                "10:00",
                "Quito"
            )

            listaCitas.add(nuevaCita)

            adapter.notifyItemInserted(
                listaCitas.size - 1
            )

            rvCitas.scrollToPosition(
                listaCitas.size - 1
            )

            etNuevaCita.text.clear()
            textoNuevaCita = ""

            Toast.makeText(
                this,
                "Cita agregada",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        textoNuevaCita =
            if (::etNuevaCita.isInitialized) {
                etNuevaCita.text.toString()
            } else {
                ""
            }

        super.onConfigurationChanged(newConfig)

        configurarPantalla()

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

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        val nombresCitas =
            ArrayList(listaCitas.map { it.contacto })

        outState.putStringArrayList(
            "lista_citas",
            nombresCitas
        )

        outState.putString(
            "texto_nueva_cita",
            if (::etNuevaCita.isInitialized) {
                etNuevaCita.text.toString()
            } else {
                textoNuevaCita
            }
        )
    }

    private fun obtenerCitasIniciales(): MutableList<Cita> {
        return mutableListOf(
            Cita("Juan Pérez", "ABC Solutions", "0991111111", "juan@gmail.com", "Presencial", "20/06/2026", "09:00", "Quito"),
            Cita("María López", "NetCorp", "0992222222", "maria@gmail.com", "Virtual", "20/06/2026", "11:00", ""),
            Cita("Carlos Ruiz", "TechSoft", "0993333333", "carlos@gmail.com", "Presencial", "21/06/2026", "14:00", "Quito"),
            Cita("Ana Torres", "Consulting", "0994444444", "ana@gmail.com", "Virtual", "22/06/2026", "10:00", ""),
            Cita("Pedro Gómez", "Digital SA", "0995555555", "pedro@gmail.com", "Presencial", "22/06/2026", "15:00", "Quito"),
            Cita("Laura Vega", "NGO Ecuador", "0996666666", "laura@gmail.com", "Virtual", "23/06/2026", "08:00", ""),
            Cita("David León", "Business Plus", "0997777777", "david@gmail.com", "Presencial", "23/06/2026", "13:00", "Quito"),
            Cita("Patricia Mora", "Marketing Pro", "0998888888", "patricia@gmail.com", "Virtual", "24/06/2026", "16:00", ""),
            Cita("Miguel Silva", "StartUp EC", "0999999999", "miguel@gmail.com", "Presencial", "25/06/2026", "12:00", "Quito"),
            Cita("Verónica Díaz", "ONG Futuro", "0988888888", "veronica@gmail.com", "Virtual", "25/06/2026", "17:00", "")
        )
    }
}