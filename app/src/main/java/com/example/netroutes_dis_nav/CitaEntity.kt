package com.example.netroutes_dis_nav

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "citas")
data class CitaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val contacto: String,
    val empresa: String,
    val telefono: String,
    val correo: String,
    val tipoCita: String,
    val fecha: String,
    val hora: String,
    val direccion: String,

    val confirmada: Boolean = false,
    val recordatorioCerrado: Boolean = false
)