# NetRoutes

Tarea 4  
Diana Luna  
Diplomado de Diseño y Programación de Apps  
ING2451 - PROGRAMACIÓN DE APPS PARA ANDROID - (A74)  
21/06/2026  
Reto de aprendizaje 4. Desarrollo de una aplicación responsiva en Android: NetRoutes

## Descripción

Aplicación Android desarrollada para la gestión de contactos y el agendamiento de citas utilizando una base de datos local SQLite implementada mediante Room.

La aplicación permite al usuario:

1. Crear, visualizar, editar y eliminar contactos mediante operaciones CRUD almacenadas en la base de datos local.

2. Gestionar la información de los contactos incluyendo nombre, empresa, teléfono y correo electrónico, con validaciones de datos para garantizar la integridad de la información.

3. Consultar los contactos registrados a través de un RecyclerView con opciones de visualización, edición y eliminación.

4. Seleccionar contactos almacenados en la base de datos para el agendamiento de citas mediante un Spinner conectado dinámicamente a Room.

5. Programar citas virtuales o presenciales, seleccionar fecha y hora, registrar direcciones para reuniones presenciales y visualizar una confirmación con el resumen completo de la cita.

6. Programar recordatorios automáticos mediante AlarmManager y BroadcastReceiver, permitiendo notificar al usuario sobre una cita agendada en el momento programado.

## Autora

Diana Salomé Luna Gavilanes

## Funcionalidades

### Gestión de Contactos

- Crear contactos.
- Visualizar contactos registrados.
- Editar contactos existentes.
- Eliminar contactos.
- Validación de datos de entrada.

### Agendamiento de Citas

- Selección de contactos desde la base de datos.
- Selección de fecha y hora.
- Citas virtuales o presenciales.
- Confirmación de cita mediante widget emergente.
- Programación de recordatorios mediante AlarmManager.
- Recepción de alertas utilizando BroadcastReceiver.

## Tecnologías Utilizadas

- Kotlin
- Android Studio
- Room Database
- SQLite
- RecyclerView
- Material Design Components
- AlarmManager
- BroadcastReceiver

## Estructura Principal del Proyecto

### Base de Datos

- ContactoEntity.kt
- ContactoDao.kt
- AppDatabase.kt

### Gestión de Contactos

- ContactosActivity.kt
- ContactoAdapter.kt

### Agendamiento

- AgendamientoActivity.kt

### Navegación

- MainActivity.kt
- RegistroActivity.kt
- HomeActivity.kt

## Validaciones Implementadas

- Nombre obligatorio.
- Nombre con solo letras.
- Teléfono obligatorio.
- Teléfono con formato válido.
- Correo electrónico obligatorio.
- Validación básica de correo electrónico.

## Ejecución del Proyecto

1. Abrir el proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Ejecutar la aplicación en un emulador o dispositivo Android.
4. Utilizar las opciones de registro, gestión de contactos y agendamiento.

## Base de Datos

La aplicación utiliza Room sobre SQLite para almacenar los contactos localmente en el dispositivo.

## Estado del Proyecto

Versión académica desarrollada para el reto de aprendizaje de Programación de Apps para Android.

Incluye gestión de contactos mediante Room, operaciones CRUD completas, agendamiento de citas y programación de recordatorios utilizando AlarmManager y BroadcastReceiver.

### Recordatorios y Alarmas

- AlarmaCitaReceiver.kt

Responsividad y Adaptación Multidispositivo - Tarea S4

Durante esta etapa del proyecto NetRoutes se implementó el módulo "Tus citas", enfocado en la adaptación de la interfaz a diferentes tamaños y orientaciones de pantalla dentro del ecosistema Android.

Funcionalidades implementadas
Creación de la pantalla Tus citas utilizando RecyclerView para la visualización dinámica de información.
Implementación de un Adapter personalizado para la gestión de registros.
Incorporación de una lista temporal de citas para demostrar el funcionamiento del módulo.
Funcionalidad para agregar nuevas citas de forma dinámica.
Conservación de los datos ingresados mediante onSaveInstanceState().
Implementación de layouts adaptativos para orientación vertical y horizontal.
Uso de recursos centralizados mediante archivos dimens.xml.
Creación de recursos específicos para dispositivos de mayor tamaño mediante values-sw600dp.
Pruebas de compatibilidad realizadas

Se realizaron pruebas de ejecución y visualización en los siguientes dispositivos virtuales:

Pixel 4 XL
Pixel Tablet
Pixel Fold

Las pruebas permitieron verificar:

Correcta visualización de la interfaz en diferentes tamaños de pantalla.
Adaptación al cambio de orientación (portrait y landscape).
Conservación de los datos ingresados durante la rotación de pantalla.
Correcto funcionamiento del RecyclerView en múltiples configuraciones de dispositivo.
Incidencias técnicas resueltas

Durante las pruebas en tablet y dispositivos plegables se identificaron problemas de interacción y renderizado ocasionados por la configuración gráfica del emulador Android.

La incidencia fue solucionada modificando la configuración:

Device Manager
→ Edit Device
→ Show Advanced Settings
→ Emulated Performance
→ Graphics = Software
→ Cold Boot Now

Después de aplicar este ajuste, la aplicación respondió correctamente a los eventos táctiles y las pruebas de responsividad pudieron completarse satisfactoriamente.

Mejoras futuras

La pantalla Tus citas utiliza actualmente una lista temporal para demostrar la implementación de RecyclerView, responsividad y manejo de estado.

Como mejora futura se contempla:

Integrar el módulo con Room.
Mostrar automáticamente los agendamientos reales creados desde AgendamientoActivity.
Sincronizar contactos y citas dentro de una única estructura de persistencia local.