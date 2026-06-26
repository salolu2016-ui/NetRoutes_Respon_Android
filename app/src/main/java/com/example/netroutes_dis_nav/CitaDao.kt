package com.example.netroutes_dis_nav

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CitaDao {

    @Insert
    fun insertar(cita: CitaEntity)

    @Query("SELECT * FROM citas ORDER BY fecha, hora")
    fun obtenerTodas(): List<CitaEntity>

    @Delete
    fun eliminar(cita: CitaEntity)

    @Query("UPDATE citas SET confirmada = 1, recordatorioCerrado = 0 WHERE id = :id")
    fun confirmarCita(id: Int)

}