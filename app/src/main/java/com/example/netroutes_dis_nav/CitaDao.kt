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

    @Query("""
    SELECT * FROM citas
    WHERE confirmada = 1
      AND recordatorioCerrado = 0
    ORDER BY fecha, hora
    LIMIT 1
""")
    fun obtenerRecordatorioPendiente(): CitaEntity?

    @Query("UPDATE citas SET recordatorioCerrado = 1 WHERE id = :id")
    fun cerrarRecordatorio(id: Int)

}