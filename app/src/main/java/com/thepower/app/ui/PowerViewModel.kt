package com.thepower.app.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thepower.app.data.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import org.json.JSONObject
import java.io.IOException
sealed interface Estado<out T> { data object Idle:Estado<Nothing>; data object Loading:Estado<Nothing>; data class Ok<T>(val value:T):Estado<T>; data class Error(val message:String):Estado<Nothing> }
class PowerViewModel:ViewModel(){
 private val repo=Repository()
 private val _state=MutableStateFlow<Estado<Any>>(Estado.Idle)
 val state=_state.asStateFlow()
 fun run(block:suspend Repository.()->Any){ if(_state.value==Estado.Loading)return; _state.value=Estado.Loading; viewModelScope.launch { try{_state.value=Estado.Ok(repo.block())}catch(e:CancellationException){throw e}catch(e:Exception){_state.value=Estado.Error(message(e))} } }
 fun consume(){_state.value=Estado.Idle}
 private fun message(e:Exception):String = when(e){ is HttpException -> { val raw=e.response()?.errorBody()?.string(); val detail=runCatching{JSONObject(raw.orEmpty()).optString("message")}.getOrNull(); if(!detail.isNullOrBlank())detail else when(e.code()){400->"Revisa los datos introducidos";401->"Credenciales incorrectas o sesión caducada";403->"Acceso denegado o sesión caducada";409->"Conflicto: comprueba duplicados o colaboradores";413->"Archivo demasiado grande";else->"Error HTTP ${e.code()}"} }; is IOException->"No se pudo conectar con la API";else->e.message?:"Error inesperado" }
}
