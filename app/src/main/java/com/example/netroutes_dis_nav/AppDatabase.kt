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

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContactoEntity::class,
        CitaEntity::class,
        UsuarioEntity::class
    ],
    version = 4,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun contactoDao(): ContactoDao

    abstract fun citaDao(): CitaDao

    abstract fun usuarioDao(): UsuarioDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "netroutes_database"
                ).fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}