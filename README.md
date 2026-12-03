# The Power – Android

## Descripción

The Power es una aplicación móvil de música desarrollada en Kotlin mediante Android Studio. Permite consultar, buscar y reproducir canciones, gestionar favoritos, publicar canciones propias y administrar la cuenta de usuario.

La aplicación forma parte del proyecto interdisciplinar y se conecta a una API REST desarrollada en Java con Spring Boot, compartiendo la base de datos con la aplicación web.

## Funcionalidades

### Inicio

- Visualización de las canciones disponibles sin necesidad de iniciar sesión.
- Búsqueda de canciones por texto.
- Filtrado de canciones por género musical.
- Visualización de las portadas y los datos de las canciones.
- Reproducción, pausa y control del progreso del audio.

### Usuarios

- Registro de nuevos usuarios.
- Inicio y cierre de sesión.
- Consulta y modificación del perfil.
- Cambio de contraseña.
- Eliminación de cuenta.

### Favoritos

- Añadir canciones a favoritos mediante el botón de me gusta.
- Eliminar canciones de favoritos.
- Consultar las canciones favoritas del usuario.
- Almacenamiento de los favoritos en la base de datos.

Para utilizar esta funcionalidad es necesario iniciar sesión.

### Gestión de canciones

- Publicación de nuevas canciones.
- Consulta de las canciones propias.
- Modificación de canciones.
- Eliminación de canciones.
- Selección de archivos de audio y portadas.

### Navegación

La aplicación dispone de una barra de navegación inferior con cuatro apartados:

- Inicio.
- Favoritos.
- Mis canciones.
- Perfil.

## Tecnologías utilizadas

| Tecnología      | Utilización                                   |
| --------------- | --------------------------------------------- |
| Kotlin          | Lenguaje de programación                      |
| Android Studio  | Entorno de desarrollo                         |
| XML Views       | Diseño de interfaces                          |
| Jetpack Compose | Formulario de creación y edición de canciones |
| Retrofit        | Comunicación con la API REST                  |
| OkHttp          | Gestión de peticiones HTTP y sesiones         |
| Corrutinas      | Operaciones asíncronas                        |
| Coil            | Carga de imágenes                             |
| MediaPlayer     | Reproducción de audio                         |
| Gradle          | Gestión de dependencias                       |

## Arquitectura

La aplicación utiliza el patrón arquitectónico **MVVM (Model-View-ViewModel)** junto con el patrón Repository.

- **Model:** representa los datos recibidos y enviados a la API.
- **View:** contiene las actividades y las interfaces gráficas.
- **ViewModel:** gestiona el estado y la lógica de presentación.
- **Repository:** centraliza el acceso a los datos.
- **API Service:** define los endpoints utilizados para comunicarse con el servidor.

Esta arquitectura permite separar responsabilidades y facilita el mantenimiento y la ampliación de la aplicación.

## Actividades

| Actividad        | Interfaz        | Función                                     |
| ---------------- | --------------- | ------------------------------------------- |
| MainActivity     | XML Views       | Listado, búsqueda, reproducción y favoritos |
| LoginActivity    | XML Views       | Inicio de sesión                            |
| RegisterActivity | XML Views       | Registro de usuarios                        |
| MySongsActivity  | XML Views       | Gestión de canciones propias                |
| ProfileActivity  | XML Views       | Gestión de la cuenta                        |
| SongFormActivity | Jetpack Compose | Creación y edición de canciones             |

## Operaciones CRUD

La aplicación permite realizar operaciones CRUD sobre las entidades Usuario y Canción.

| Operación | Usuario            | Canción             |
| --------- | ------------------ | ------------------- |
| CREATE    | Registro de cuenta | Publicar canción    |
| READ      | Consultar perfil   | Consultar canciones |
| UPDATE    | Modificar perfil   | Editar canción      |
| DELETE    | Eliminar cuenta    | Eliminar canción    |

También permite gestionar la relación de favoritos entre usuarios y canciones.

## Comunicación con la API

La comunicación con el servidor se realiza mediante Retrofit, utilizando los métodos HTTP GET, POST, PUT y DELETE.

La autenticación se realiza mediante sesiones de Spring Security, utilizando cookies JSESSIONID y tokens CSRF para proteger las operaciones que modifican datos.

Los endpoints de favoritos utilizados son:

| Método | Endpoint                       |
| ------ | ------------------------------ |
| GET    | `/api/usuarios/me/favoritos`   |
| POST   | `/api/canciones/{id}/favorito` |
| DELETE | `/api/canciones/{id}/favorito` |

## Estructura del proyecto

```text
app/src/main/
├── java/com/thepower/app/
│   ├── data/
│   │   ├── Models.kt
│   │   ├── ApiService.kt
│   │   ├── Network.kt
│   │   └── Repository.kt
│   └── ui/
│       ├── BaseActivity.kt
│       ├── MainActivity.kt
│       ├── LoginActivity.kt
│       ├── RegisterActivity.kt
│       ├── MySongsActivity.kt
│       ├── ProfileActivity.kt
│       ├── SongFormActivity.kt
│       ├── PowerViewModel.kt
│       └── CancionAdapter.kt
├── res/
│   ├── drawable/
│   ├── layout/
│   ├── menu/
│   └── values/
└── AndroidManifest.xml
```

## Instalación y ejecución

1. Clonar o descargar el repositorio.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Iniciar la base de datos.
5. Ejecutar la API REST de Spring Boot.
6. Iniciar un emulador Android.
7. Ejecutar la aplicación desde Android Studio.

La dirección de conexión con la API desde el emulador es:

```text
http://10.0.2.2:8080/
```

## Diseño

La aplicación utiliza una interfaz oscura con tonalidades moradas y negras, manteniendo la identidad visual de The Power.

Se combinan interfaces tradicionales mediante XML Views con Jetpack Compose, facilitando una navegación sencilla e intuitiva.

## Cumplimiento de los requisitos PGL

- Desarrollo mediante Android Studio.
- Uso del lenguaje Kotlin.
- Implementación de seis actividades.
- Uso de XML Views.
- Implementación de una actividad con Jetpack Compose.
- Operaciones CRUD sobre usuarios y canciones.
- Uso del patrón arquitectónico MVVM.
- Organización del código por responsabilidades.
- Conexión con una API REST.
- Validación de formularios y gestión de errores.
- Diseño personalizado.
