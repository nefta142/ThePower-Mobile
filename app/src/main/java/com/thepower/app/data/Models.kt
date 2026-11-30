package com.thepower.app.data

data class Cancion(
    val idCancion: Int,
    val titulo: String,
    val imagen: String?,
    val audio: String?,
    val idGenero: Int,
    val genero: String
)

data class Genero(val idGenero: Int, val tipo: String) {
    override fun toString() = tipo
}

data class Usuario(
    val idUsuario: Int,
    val nombreUsuario: String,
    val email: String,
    val nombre: String,
    val apellido1: String,
    val apellido2: String?,
    val avatar: String?
)

data class Login(val email: String, val contrasena: String)
data class Perfil(
    val nombreUsuario: String,
    val email: String,
    val nombre: String,
    val apellido1: String,
    val apellido2: String
)

data class Registro(
    val nombreUsuario: String,
    val email: String,
    val contrasena: String,
    val nombre: String,
    val apellido1: String,
    val apellido2: String
)

data class Password(val contrasenaActual: String, val contrasenaNueva: String)
data class Eliminar(val contrasena: String)
data class Csrf(val token: String, val headerName: String)
