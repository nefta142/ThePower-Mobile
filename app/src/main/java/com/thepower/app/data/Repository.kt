package com.thepower.app.data

import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

class Repository(private val api: ApiService = Network.api) {
    suspend fun session(): Usuario? = try {
        api.me()
    } catch (e: HttpException) {
        if (e.code() in listOf(401, 403)) null else throw e
    }

    suspend fun favoritos(): List<Int> =
        api.favoritos().map { it.idCancion }
    suspend fun favorito(id: Int, liked: Boolean) {
        if (liked) api.addFavorito(id, csrf()) else api.removeFavorito(id, csrf())
    }

    private suspend fun csrf() = api.csrf().let { mapOf(it.headerName to it.token) }
    suspend fun login(email: String, pass: String): Usuario {
        SessionCookies.clear(); return api.login(Login(email, pass))
    }

    suspend fun registro(r: Registro) = api.registro(r)
    suspend fun me() = api.me()
    suspend fun perfil(p: Perfil) = api.perfil(csrf(), p)
    suspend fun password(p: Password) = api.password(csrf(), p)
    suspend fun logout() {
        api.logout(csrf()); SessionCookies.clear()
    }

    suspend fun cuenta(pass: String) {
        api.cuenta(csrf(), Eliminar(pass)); SessionCookies.clear()
    }

    suspend fun generos() = api.generos()
    suspend fun canciones(texto: String?, genero: Int?) = api.canciones(texto, genero)
    suspend fun cancion(id: Int) = api.cancion(id)
    suspend fun propias(): List<Cancion> {
        val id = api.me().idUsuario; return try {
            api.propias(id)
        } catch (e: HttpException) {
            if (e.code() == 404) emptyList() else throw e
        }
    }

    suspend fun borrar(id: Int) = api.borrar(id, csrf())
    suspend fun guardar(
        id: Int?,
        titulo: String,
        genero: Int,
        audio: MultipartBody.Part?,
        imagen: MultipartBody.Part?
    ): Cancion {
        val t = titulo.trim().toRequestBody("text/plain".toMediaType());
        val g = genero.toString().toRequestBody("text/plain".toMediaType());
        val token = csrf()
        return if (id == null) api.crear(
            token,
            t,
            g,
            requireNotNull(audio),
            requireNotNull(imagen)
        ) else api.editar(id, token, t, g, audio, imagen)
    }
}
