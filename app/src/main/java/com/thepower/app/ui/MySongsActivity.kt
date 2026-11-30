package com.thepower.app.ui

import android.os.Bundle
import android.content.Intent
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.thepower.app.data.Cancion
import com.thepower.app.databinding.ActivityMySongsBinding

class MySongsActivity : BaseActivity() {
    private val vm: PowerViewModel by viewModels();
    private lateinit var b: ActivityMySongsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); b =
            ActivityMySongsBinding.inflate(layoutInflater); setContentView(b.root); setupSecondaryNav(
            b.navigation,
            com.thepower.app.R.id.nav_mine
        )
        val adapter = CancionAdapter(
            edit = { form(it.idCancion) },
            delete = { s ->
                AlertDialog.Builder(this).setTitle("Eliminar canción")
                    .setMessage("¿Eliminar ${s.titulo}?").setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar") { _, _ -> vm.run { borrar(s.idCancion); propias() } }
                    .show()
            }); b.list.layoutManager = LinearLayoutManager(this); b.list.adapter = adapter
        observe(vm,
            { b.add.isEnabled = !it; b.status.text = if (it) "Cargando…" else "" }) {
            val songs =
                (it as List<*>).filterIsInstance<Cancion>(); adapter.submitList(songs); b.status.text =
            if (songs.isEmpty()) "Todavía no tienes canciones" else "${songs.size} canciones"
        }; b.add.setOnClickListener { form(null) }
    }

    private fun form(id: Int?) {
        startActivity(
            Intent(
                this,
                SongFormActivity::class.java
            ).apply { if (id != null) putExtra("id", id) })
    }

    override fun onResume() {
        super.onResume(); vm.run { propias() }
    }
}
