# VITAIROS-M

Aplicación móvil Android desarrollada en Kotlin y Jetpack Compose, conectada a un microservicio backend en Spring Boot para la gestión de registros.

## Stack y herramientas
* **Frontend:** Android (Kotlin, Jetpack Compose, Retrofit)
* **Backend:** Spring Boot (puerto `8080`, endpoint `/api/registros`, H2)
* **Pruebas unitarias:** JUnit y MockK (`RegistroRemotoDtoTest`)
* **Empaquetado:** variante `release` firmada mediante almacén de claves local (no incluido en el repositorio)

## Conexión en desarrollo
* Desde el emulador Android se utiliza `http://10.0.2.2:8080/` para apuntar al backend local en el puerto `8080`.
* En `AndroidManifest.xml` están habilitados los permisos de red y el tráfico local (`usesCleartextTraffic`) para pruebas en entorno de desarrollo.

## Autor
* **chi24724** (`bastia.figueroa@duocuc.cl`)
