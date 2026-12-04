# CLAP

## Descripción

CLAP es una aplicación móvil diseñada como un directorio de profesionales, servicios y negocios de Las Palmas de Gran Canaria.
Su objetivo es facilitar la consulta de negocios locales, organizados mediante categorías, proporcionando información sobre su ubicación, contacto, horarios y servicios disponibles.

La versión actual se centra en la administración de negocios mediante una aplicación Android conectada a una API REST.

## Funcionalidades implementadas

- Visualizar el listado de negocios.
- Consultar la información de cada negocio de forma detallada.
- Crear nuevos negocios.
- Editar negocios existentes.
- Eliminar negocios.
- Asociar múltiples categorías a un negocio.
- Gestionar categorías mediante una relación N:M.
- Información sobre disponibilidad de parking y acceso para
  personas con movilidad reducida (PMR) de cada negocio.
- Validación de campos obligatorios.

## Tecnologías utilizadas

### Frontend (Android)

- Kotlin
- XML
- Jetpack Compose
- Material Design
- Retrofit
- Arquitectura MVVM

### Backend

- Java
- Spring Boot
- Spring Data JPA
- Hibernate
- Maven
- API REST

### Base de datos

- MySQL

### Herramientas de desarrollo

- Android Studio
- Visual Studio Code
- MySQL Workbench

## Arquitectura del proyecto

### Frontend

La aplicación Android sigue el patrón arquitectónico MVVM (Model-View-ViewModel), que permite separar la interfaz de usuario de la lógica de la aplicación.

- **Model:** clases que representan los datos de la aplicación.
- **View:** Activities e interfaces desarrolladas mediante XML y Jetpack Compose.
- **ViewModel:** gestión del estado de la interfaz y comunicación con la API REST mediante Retrofit.

### Backend

El backend está organizado de la siguiente forma:

- **Controller:** gestión de las peticiones HTTP.
- **Service:** lógica de negocio.
- **Repository:** acceso a la base de datos.
- **Entity:** representación de las entidades de la base de datos.
- **DTO:** transferencia de datos.
- **Exception:** gestión de excepciones.

### Estructura del repositorio

El proyecto se divide en tres carpetas principales:

- android: aplicación móvil desarrollada en Kotlin.
- backend: API REST desarrollada con Spring Boot.
- database: script SQL para la creación de la base de datos y la carga de los datos iniciales.
  

## Requisitos previos

Para ejecutar el proyecto es necesario disponer de:

- Java JDK 17.
- MySQL Server.
- Android Studio.
- Android SDK (API 37).
- Emulador de Android o dispositivo físico con Android 7.0 (API 24) o superior.
- MySQL Workbench.


## Instalación y configuración

### 1. Base de datos

- Abrir MySQL Workbench y conectarse al servidor MySQL.
- Abrir el archivo: database/clap_db.sql.
- Ejecutar el script SQL completo.

El script crea la base de datos clap_db, las tablas, sus relaciones y los datos iniciales de negocios y categorías.

### 2. Backend

- Abrir la carpeta backend en Visual Studio Code.
- Crear el archivo application.properties en src/main/resources con la siguiente configuración:

```properties
spring.application.name=clap
spring.datasource.url=jdbc:mysql://localhost:3306/clap_db
spring.datasource.username=root
spring.datasource.password=TU_CONTRASENA
spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
```

- Configurar las credenciales de MySQL.
- Iniciar el backend desde la terminal:

En Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

### 3. Aplicación Android

- Abrir la carpeta android en Android Studio.
- Sincronizar Gradle.
- Iniciar un emulador con API 24 o superior.
- Ejecutar el siguiente comando para establecer la conexión con el backend:

```bash
adb reverse tcp:8080 tcp:8080
```

Para ejecutar este comando, ADB debe estar disponible en el PATH o ejecutarse desde la carpeta platform-tools del Android SDK.

- Ejecutar la aplicación (Run).

La aplicación se conectará al backend mediante
http://127.0.0.1:8080.


## Futuras mejoras

- Registro e inicio de sesión de usuarios.
- Gestión de negocios favoritos.
- Consulta de negocios por categorías.
- Visualización de negocios en un mapa.
- Incorporación de imágenes de los negocios.
- Publicación de noticias, promociones y ofertas.
