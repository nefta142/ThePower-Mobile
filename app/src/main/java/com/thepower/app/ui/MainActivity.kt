package com.thepower.app.ui

import android.os.Bundle
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.media.MediaPlayer
import android.media.AudioAttributes
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.thepower.app.R
import com.thepower.app.data.*
import com.thepower.app.databinding.ActivityMainBinding

class MainActivity : BaseActivity() {
    private val vm: PowerViewModel by viewModels()
    private lateinit var b: ActivityMainBinding
    private lateinit var adapter: CancionAdapter
    private var player: MediaPlayer? = null
    private var prepared = false
    private var playingId: Int? = null
    private var user: Usuario? = null
    private var likes: Set<Int> = emptySet()
    private var favorites = false
    private var pendingTab: Int? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val p = player; if (prepared && p != null) {
                b.progress.max = p.duration.coerceAtLeast(0); b.progress.progress =
                    p.currentPosition; b.time.text =
                    "${clock(p.currentPosition)} / ${clock(p.duration)}"
            }; handler.postDelayed(this, 500)
        }
    }

    data class Home(
        val genres: List<Genero>,
        val songs: List<Cancion>,
        val user: Usuario?,
        val likes: Set<Int>,
        val warning: String?
    )

    data class Results(val songs: List<Cancion>, val likes: Set<Int>)
    data class Destination(val tab: Int, val user: Usuario?)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); b =
            ActivityMainBinding.inflate(layoutInflater); setContentView(b.root)
        adapter = CancionAdapter(play = { play(it) }, like = { like(it) }); b.list.layoutManager =
            LinearLayoutManager(this); b.list.adapter = adapter
        pendingTab = intent.getIntExtra("tab", R.id.nav_home).takeIf { it != R.id.nav_home }
        observe(vm,
            { busy ->
                b.filter.isEnabled = !busy; b.navigation.menu.let { m ->
                for (i in 0 until m.size()) m.getItem(i).isEnabled = !busy
            }
            }) { v ->
            when (v) {
                is Home -> {
                    user = v.user; likes = v.likes; adapter.setLiked(likes); b.genre.adapter =
                        ArrayAdapter(
                            this,
                            android.R.layout.simple_spinner_dropdown_item,
                            listOf(Genero(0, "Todos los géneros")) + v.genres
                        ); show(v.songs); v.warning?.let { toast(it) }; pendingTab?.let {
                        pendingTab = null; select(it)
                    }
                }

                is Results -> {
                    likes = v.likes; adapter.setLiked(likes); show(v.songs)
                }

                is Destination -> {
                    user = v.user; if (user == null) {
                        go(LoginActivity::class.java)
                    } else when (v.tab) {
                        R.id.nav_mine -> go(MySongsActivity::class.java); R.id.nav_profile -> go(
                            ProfileActivity::class.java
                        ); R.id.nav_favorites -> {
                            favorites =
                                true; b.navigation.menu.findItem(R.id.nav_favorites).isChecked =
                                true; refresh()
                        }
                    }
                }
            }
        }
        b.navigation.setOnItemSelectedListener { item ->
            if (vm.state.value == Estado.Loading) false else {
                select(item.itemId); item.itemId == R.id.nav_home || (item.itemId == R.id.nav_favorites && favorites)
            }
        }
        b.filter.setOnClickListener { refresh() }; b.toggle.setOnClickListener { toggle() }
        b.progress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && prepared) player?.seekTo(progress)
            };
            override fun onStartTrackingTouch(s: SeekBar?) {};
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent); setIntent(intent); pendingTab =
            intent.getIntExtra("tab", R.id.nav_home).takeIf { it != R.id.nav_home }; favorites =
            false; b.navigation.menu.findItem(R.id.nav_home).isChecked = true
    }

    override fun onResume() {
        super.onResume(); handler.removeCallbacks(tick); handler.post(tick); vm.run {
            val u = session();
            var warning: String? = null;
            val ids = if (u == null) emptySet() else try {
                favoritos().toSet()
            } catch (e: retrofit2.HttpException) {
                warning = "No se pudieron cargar los favoritos (HTTP ${e.code()})"; emptySet()
            }; Home(generos(), canciones(null, null), u, ids, warning)
        }
    }

    private fun select(tab: Int) {
        if (tab == R.id.nav_home) {
            favorites = false; refresh(); return
        }; if (tab == R.id.nav_favorites && user != null) {
            favorites = true; refresh(); return
        }; vm.run { Destination(tab, session()) }
    }

    private fun refresh() {
        val g = (b.genre.selectedItem as? Genero)?.idGenero?.takeIf { it != 0 };
        val t = b.search.text.toString().trim().ifBlank { null };
        val signed = user != null; vm.run {
            Results(
                canciones(t, g),
                if (signed) favoritos().toSet() else emptySet()
            )
        }
    }

    private fun show(songs: List<Cancion>) {
        val visible =
            if (favorites) songs.filter { it.idCancion in likes } else songs; adapter.submitList(
            visible
        ); b.status.text =
            if (favorites) "Favoritos · ${visible.size} canciones" else "${visible.size} canciones"
    }

    private fun like(s: Cancion) {
        if (user == null) {
            toast("Inicia sesión para guardar favoritos"); go(LoginActivity::class.java); return
        };
        val next = s.idCancion !in likes;
        val g = (b.genre.selectedItem as? Genero)?.idGenero?.takeIf { it != 0 };
        val t = b.search.text.toString().trim().ifBlank { null }; vm.run {
            favorito(
                s.idCancion,
                next
            ); Results(canciones(t, g), favoritos().toSet())
        }
    }

    private fun clock(ms: Int) =
        "%d:%02d".format(ms.coerceAtLeast(0) / 60000, ms.coerceAtLeast(0) / 1000 % 60)

    private fun play(s: Cancion) {
        if (playingId == s.idCancion && prepared) {
            toggle(); return
        };
        val url = Network.url(s.audio)
            ?: run { toast("Esta canción no tiene audio"); return }; release(); b.player.isVisible =
            true; b.nowPlaying.text = s.titulo; b.time.text =
            "Cargando audio…"; b.toggle.isEnabled = false
        try {
            val p = MediaPlayer(); player = p; playingId = s.idCancion; p.setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
            ); p.setDataSource(url); p.setOnPreparedListener {
                if (player === it) {
                    prepared = true; it.start(); b.toggle.isEnabled = true; b.toggle.text = "Pausar"
                }
            }; p.setOnCompletionListener {
                if (player === it) {
                    b.toggle.text = "Reproducir"
                }
            }; p.setOnErrorListener { _, _, _ -> release(); toast("No se pudo reproducir el audio"); true }; p.prepareAsync()
        } catch (e: Exception) {
            release(); toast("No se pudo reproducir el audio")
        }
    }

    private fun toggle() {
        val p = player ?: return; if (!prepared) return; if (p.isPlaying) {
            p.pause(); b.toggle.text = "Reanudar"
        } else {
            p.start(); b.toggle.text = "Pausar"
        }
    }

    private fun release() {
        prepared = false; playingId = null; player?.release(); player = null; b.player.isVisible =
            false; b.progress.progress = 0
    }

    override fun onStop() {
        handler.removeCallbacks(tick); release(); super.onStop()
    }
}
