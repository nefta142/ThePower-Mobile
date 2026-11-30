# The Power · Android

Cliente Android Kotlin para la API Spring Boot entregada en `thepower(1).zip` (copia exterior). No incluye ni modifica el backend.

## Abrir en Android Studio
1. Extrae este ZIP. Abre la carpeta `ThePowerAndroid` mediante File > Open.
2. Usa JDK 17 (Gradle JDK), Android SDK 35 y Gradle 8.9. El proyecto usa AGP 8.7.3 y Kotlin 2.0.21. No se incluye binario Gradle Wrapper: si Android Studio pide una distribución, selecciona una instalación local de Gradle 8.9 o genera el wrapper con `gradle wrapper --gradle-version 8.9` desde la raíz (requiere Gradle instalado).
3. Sincroniza Gradle y ejecuta la configuración app en un emulador Android API 26 o superior.
4. Arranca tu base de datos y Spring Boot en el ordenador. Comprueba `http://localhost:8080/api/generos` en el navegador.
5. En emulador, debug usa `http://10.0.2.2:8080/`. Para teléfono físico cambia BASE_URL en app/build.gradle.kts a la IP LAN de tu ordenador, abre el puerto 8080 y usa la misma red. La variante release tiene una URL HTTPS de ejemplo que debes sustituir.

## Arquitectura
- data/Models.kt: DTO con nombres exactos del servidor.
- data/ApiService.kt: Retrofit, rutas y cuerpos JSON/multipart.
- data/Network.kt: cliente OkHttp y cookies de sesión en memoria.
- data/Repository.kt: operaciones y CSRF antes de cada mutación protegida.
- ui/PowerViewModel.kt: estado observable y corrutinas.
- ui/: cinco Activities XML con ViewBinding y una Activity Compose, adaptador RecyclerView.

Las sesiones no se guardan en disco. Si Android mata el proceso, vuelve a iniciar sesión. No se utiliza JWT. HTTP solo se permite en debug.

## Pruebas manuales (no ejecutadas en el entorno de generación)
- Registrar usuario, iniciar sesión y comprobar perfil.
- Buscar canciones por texto y género; tocar una canción para reproducirla mientras estás en inicio.
- Abrir Mis canciones con una cuenta nueva: debe quedar vacío (404 de artista se interpreta como lista vacía).
- Crear canción con título, género, audio MP3 y portada JPG/PNG; verificar que aparece en la lista.
- Editar título/género sin reemplazar archivos; después probar reemplazos.
- Eliminar canción confirmando el diálogo. Si tiene otros colaboradores, la API puede responder 409.
- Cambiar perfil y contraseña; cerrar sesión y volver a entrar.
- Eliminar una cuenta de prueba con su contraseña.

## Alcance y limitaciones
No se implementan favoritos, avatares ni gestión de colaboradores en este cliente. Reproducción básica sin servicio en segundo plano. Las operaciones de CRUD de canciones y usuarios sí están implementadas. No se dispone de Android SDK/Gradle ni de la base de datos ejecutándose en el entorno de generación, por lo que falta compilar y realizar pruebas de integración en Android Studio. El ZIP original contiene dos proyectos Java: utiliza el exterior para evitar los controladores duplicados.

## V2
Inicio público, navegación inferior, reproductor en Inicio/Favoritos, favoritos persistentes mediante el parche Java separado. Instalar primero el parche y reiniciar Spring Boot. El audio se detiene al salir de Inicio. No se ha compilado en Android Studio.
