package com.thepower.app.ui

import android.os.Bundle
import android.net.Uri
import android.content.Context
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.thepower.app.data.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okio.BufferedSink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SongFormActivity : ComponentActivity() {
    private val vm: PowerViewModel by viewModels()

    data class Initial(val genres: List<Genero>, val song: Cancion?)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        val id = intent.getIntExtra("id", -1).takeIf { it > 0 }; setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFC5A3FF),
                    onPrimary = Color(0xFF29104A),
                    background = Color(0xFF15121B),
                    surface = Color(0xFF282232)
                )
            ) { Surface(modifier = Modifier.fillMaxSize()) { SongForm(id) } }
        }
    }

    @Composable
    private fun SongForm(id: Int?) {
        val state by vm.state.collectAsState();
        var loaded by remember { mutableStateOf(false) };
        var genres by remember { mutableStateOf(emptyList<Genero>()) };
        var titulo by rememberSaveable { mutableStateOf("") };
        var genero by rememberSaveable { mutableIntStateOf(0) };
        var initialized by rememberSaveable { mutableStateOf(false) };
        var audio by rememberSaveable { mutableStateOf<String?>(null) };
        var image by rememberSaveable { mutableStateOf<String?>(null) };
        var menu by remember { mutableStateOf(false) };
        var error by rememberSaveable { mutableStateOf("") }
        val pickAudio =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    runCatching {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }; audio = uri.toString()
                }
            }
        val pickImage =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    runCatching {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }; image = uri.toString()
                }
            }

        fun load() {
            vm.run { Initial(generos(), id?.let { cancion(it) }) }
        }
        LaunchedEffect(Unit) { if (state == Estado.Idle) load() }
        LaunchedEffect(state) {
            when (val s = state) {
                is Estado.Ok -> {
                    when (val v = s.value) {
                        is Initial -> {
                            genres = v.genres; if (!initialized) {
                                titulo = v.song?.titulo.orEmpty(); genero =
                                    v.song?.idGenero ?: 0; initialized = true
                            }; loaded = true; vm.consume()
                        }; is Cancion -> {
                        vm.consume(); setResult(RESULT_OK); finish()
                    }
                    }
                }; is Estado.Error -> {
                error = s.message; vm.consume()
            }; else -> Unit
            }
        }
        val busy = state == Estado.Loading
        Column(
            Modifier
             .fillMaxSize()
             .verticalScroll(rememberScrollState())
             .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (id == null) "Nueva canción" else "Editar canción",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
            if (!loaded) {
                Button(
                    onClick = { error = ""; load() },
                    enabled = !busy
                ) { Text("Cargar formulario") }
            }
            OutlinedTextField(
                value = titulo,
                onValueChange = { if (it.length <= 150) titulo = it },
                label = { Text("Título") },
                singleLine = true,
                enabled = loaded && !busy,
                modifier = Modifier.fillMaxWidth()
            )
            Box {
                OutlinedButton(
                    onClick = { menu = true },
                    enabled = loaded && !busy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        genres.firstOrNull { it.idGenero == genero }?.tipo ?: "Seleccionar género"
                    )
                }; DropdownMenu(
                expanded = menu,
                onDismissRequest = { menu = false }) {
                genres.forEach { g ->
                    DropdownMenuItem(
                        text = { Text(g.tipo) },
                        onClick = { genero = g.idGenero; menu = false })
                }
            }
            }
            OutlinedButton(
                onClick = { pickAudio.launch(arrayOf("audio/mpeg", "audio/mp3")) },
                enabled = loaded && !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (audio != null) "Audio seleccionado" else "Seleccionar audio MP3") }
            OutlinedButton(
                onClick = { pickImage.launch(arrayOf("image/jpeg", "image/png")) },
                enabled = loaded && !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (image != null) "Portada seleccionada" else "Seleccionar portada JPG / PNG") }
            if (id != null) Text("Si no eliges archivos nuevos, se mantienen los anteriores.")
            Button(
                onClick = {
                    error =
                        ""; if (titulo.isBlank() || genero == 0 || (id == null && (audio == null || image == null))) {
                    error = "Completa el título, el género y los archivos obligatorios."
                } else {
                    val t = titulo;
                    val g = genero;
                    val a = audio;
                    val i = image;
                    val ctx = applicationContext; vm.run {
                        val parts = withContext(Dispatchers.IO) {
                            a?.let {
                                part(
                                    ctx,
                                    Uri.parse(it),
                                    "audio"
                                )
                            } to i?.let { part(ctx, Uri.parse(it), "imagen") }
                        }; guardar(id, t, g, parts.first, parts.second)
                    }
                }
                },
                enabled = loaded && !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar canción") }
            TextButton(onClick = { finish() }, enabled = !busy) { Text("Cancelar") }
        }
    }

    private fun part(context: Context, uri: Uri, field: String): MultipartBody.Part {
        val resolver = context.contentResolver;
        val mime = resolver.getType(uri);
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: field;
        val body = object : RequestBody() {
            override fun contentType() = mime?.toMediaTypeOrNull();
            override fun writeTo(sink: BufferedSink) {
                val stream = resolver.openInputStream(uri)
                    ?: throw java.io.IOException("No se puede abrir $name"); stream.use { input ->
                    val buffer = ByteArray(8192); while (true) {
                    val n = input.read(buffer); if (n < 0) break; sink.write(buffer, 0, n)
                }
                }
            }
        }; return MultipartBody.Part.createFormData(field, name, body)
    }
}
