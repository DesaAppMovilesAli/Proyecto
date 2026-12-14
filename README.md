# PlantCare

## Integrante
Alison Viviana Rojas Mora

## Descripción del proyecto

PlantCare es una aplicación móvil desarrollada en Android Studio utilizando Kotlin y XML. Su objetivo es ayudar a las personas a organizar y administrar la información de sus plantas de una manera sencilla.

La aplicación permite registrar plantas, consultar sus características, modificar sus datos y eliminar registros. También cuenta con búsqueda y filtros personalizados para facilitar la consulta de las plantas registradas.

Actualmente, PlantCare utiliza Room como base de datos local, lo que permite conservar la información incluso después de cerrar y volver a abrir la aplicación.

## Funcionalidades implementadas

### 1. Gestión de plantas (CRUD)

Se implementaron las cuatro operaciones principales:

- **Agregar:** registrar una planta indicando nombre, especie, ubicación, frecuencia de riego, fecha de adquisición y notas.
- **Consultar:** visualizar la información registrada de cada planta.
- **Editar:** modificar los datos de una planta conservando su identificador.
- **Eliminar:** borrar una planta mediante un diálogo de confirmación.

### 2. Base de datos Room

Se implementó Room para almacenar los registros de manera local y permanente.

La aplicación utiliza entidades, DAO, repositorio y ViewModel para gestionar la información.

También se implementó un ID numérico autoincremental, generado automáticamente al registrar cada planta.

### 3. Validaciones y restricciones

Se agregaron las siguientes restricciones:

- El ID de cada planta se genera automáticamente y no puede modificarse.
- El nombre y la especie son obligatorios.
- Se debe seleccionar una ubicación y una frecuencia de riego.
- La fecha de adquisición no puede ser posterior a la fecha actual.
- El nombre tiene un límite de 80 caracteres.
- La especie tiene un límite de 100 caracteres.
- Las notas tienen un límite de 500 caracteres.

### 4. Búsqueda y filtros personalizados

La pantalla principal permite buscar plantas por nombre o ID.

También cuenta con filtros por ubicación (Interior o Exterior) y frecuencia de riego (diariamente, cada 3 días, semanalmente o cada 15 días).

Los filtros pueden combinarse con la búsqueda para encontrar registros específicos.

### 5. Diálogos de confirmación

Se implementaron diálogos para confirmar las operaciones de actualización y eliminación de plantas.

El usuario puede aceptar o cancelar estas acciones antes de que se realicen los cambios.

### 6. Interfaz e idiomas

Se desarrollaron las pantallas principales utilizando XML, con una interfaz sencilla y colores relacionados con la temática de las plantas.

También se agregaron recursos de texto en español e inglés.

## Funcionalidades pendientes

### 1. Cámara y galería

Está pendiente implementar el funcionamiento de los botones para tomar fotografías con la cámara o seleccionar imágenes de la galería.

La finalidad es guardar una fotografía asociada a cada planta y mostrarla posteriormente en sus detalles.

### 2. Mapa y ubicaciones

Está pendiente completar la integración del mapa para registrar y visualizar la ubicación de las plantas.

Esta funcionalidad permitirá asociar una ubicación geográfica a cada registro.

## Tecnologías utilizadas

- **Android Studio:** entorno de desarrollo.
- **Kotlin:** lenguaje de programación.
- **XML:** diseño de las interfaces.
- **Room:** base de datos local.
- **ViewModel:** administración de los datos utilizados por las pantallas.
- **Coroutines y StateFlow:** operaciones asíncronas y actualización de la información.

## Mockups

Los siguientes mockups representan los diseños propuestos para las pantallas de PlantCare.

### Pantalla principal con la lista de plantas

<img src="Mockups/image3.png" width="300">

### Pantalla para registrar una planta

<img src="Mockups/image.png" width="300">

<img src="Mockups/image2.png" width="300">

### Pantalla para editar una planta

<img src="Mockups/image5.png" width="300">

<img src="Mockups/image6.png" width="300">

### Pantalla para consultar una planta

<img src="Mockups/image4.png" width="300">

### Pantalla de mapa

<img src="Mockups/mapa.png" width="300">

## Video demostrativo

En el siguiente video se presenta una demostración del funcionamiento actual de PlantCare. Se muestra el registro de plantas, la consulta de información, la búsqueda, los filtros personalizados, la edición y eliminación de registros, así como el almacenamiento de los datos mediante Room.

**Enlace del video demostrativo:**

El video quedará adjunto en el PR por temas de tamaño

## Estado actual del proyecto

El proyecto cuenta con las funcionalidades principales de gestión de plantas, incluyendo el CRUD completo, búsqueda, filtros, validaciones y almacenamiento local mediante Room.

Las funcionalidades de cámara, galería y mapa se encuentran pendientes de implementación.