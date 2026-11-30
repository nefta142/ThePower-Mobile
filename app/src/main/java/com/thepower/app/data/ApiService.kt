package com.thepower.app.data

import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface ApiService {
    @GET("api/usuarios/me/favoritos")
    suspend fun favoritos(): List<Cancion>

    @POST("api/canciones/{id}/favorito")
    suspend fun addFavorito(
        @Path("id") id: Int,
        @HeaderMap csrf: Map<String, String>
    ): Unit

    @DELETE("api/canciones/{id}/favorito")
    suspend fun removeFavorito(
        @Path("id") id: Int,
        @HeaderMap csrf: Map<String, String>
    ): Unit
    @GET("api/usuarios/csrf")
    suspend fun csrf(): Csrf
    @POST("api/usuarios/login")
    suspend fun login(@Body body: Login): Usuario
    @POST("api/usuarios/registro")
    suspend fun registro(@Body body: Registro): Map<String, String>
    @GET("api/usuarios/me")
    suspend fun me(): Usuario
    @PUT("api/usuarios/me")
    suspend fun perfil(@HeaderMap csrf: Map<String, String>, @Body body: Perfil): Usuario
    @PUT("api/usuarios/me/contrasena")
    suspend fun password(
        @HeaderMap csrf: Map<String, String>,
        @Body body: Password
    ): Map<String, String>

    @HTTP(method = "DELETE", path = "api/usuarios/me", hasBody = true)
    suspend fun cuenta(@HeaderMap csrf: Map<String, String>, @Body body: Eliminar): Unit
    @POST("api/usuarios/logout")
    suspend fun logout(@HeaderMap csrf: Map<String, String>): Unit
    @GET("api/generos")
    suspend fun generos(): List<Genero>
    @GET("api/canciones")
    suspend fun canciones(
        @Query("texto") texto: String?,
        @Query("genero") genero: Int?
    ): List<Cancion>

    @GET("api/canciones/{id}")
    suspend fun cancion(@Path("id") id: Int): Cancion
    @GET("api/artistas/{id}/canciones")
    suspend fun propias(@Path("id") id: Int): List<Cancion>
    @Multipart
    @POST("api/canciones")
    suspend fun crear(
        @HeaderMap csrf: Map<String, String>,
        @Part("titulo") titulo: RequestBody,
        @Part("idGenero") genero: RequestBody,
        @Part audio: MultipartBody.Part,
        @Part imagen: MultipartBody.Part
    ): Cancion

    @Multipart
    @PUT("api/canciones/{id}")
    suspend fun editar(
        @Path("id") id: Int,
        @HeaderMap csrf: Map<String, String>,
        @Part("titulo") titulo: RequestBody,
        @Part("idGenero") genero: RequestBody,
        @Part audio: MultipartBody.Part?,
        @Part imagen: MultipartBody.Part?
    ): Cancion

    @DELETE("api/canciones/{id}")
    suspend fun borrar(@Path("id") id: Int, @HeaderMap csrf: Map<String, String>): Unit
}
