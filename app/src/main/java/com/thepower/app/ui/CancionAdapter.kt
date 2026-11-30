package com.thepower.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import com.thepower.app.data.*
import com.thepower.app.databinding.ItemCancionBinding
import coil.load

class CancionAdapter(
    private val edit: ((Cancion) -> Unit)? = null,
    private val delete: ((Cancion) -> Unit)? = null,
    private val play: ((Cancion) -> Unit)? = null,
    private val like: ((Cancion) -> Unit)? = null
) : ListAdapter<Cancion, CancionAdapter.Holder>(object : DiffUtil.ItemCallback<Cancion>() {
    override fun areItemsTheSame(a: Cancion, b: Cancion) = a.idCancion == b.idCancion;
    override fun areContentsTheSame(a: Cancion, b: Cancion) = a == b
}) {
    private var liked: Set<Int> = emptySet()
    fun setLiked(ids: Set<Int>) {
        liked = ids; notifyItemRangeChanged(0, itemCount)
    }

    class Holder(val b: ItemCancionBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCancionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val s = getItem(position); with(holder.b) {
            title.text = s.titulo; genre.text =
            s.genero; cover.load(Network.url(s.imagen)); edit.isVisible =
            this@CancionAdapter.edit != null; delete.isVisible =
            this@CancionAdapter.delete != null; edit.setOnClickListener {
            this@CancionAdapter.edit?.invoke(
                s
            )
        }; delete.setOnClickListener { this@CancionAdapter.delete?.invoke(s) }; this.play.isVisible =
            this@CancionAdapter.play != null; this.like.isVisible =
            this@CancionAdapter.like != null; this.play.setOnClickListener {
            this@CancionAdapter.play?.invoke(
                s
            )
        }; this.like.text = if (s.idCancion in liked) "♥" else "♡"; this.like.contentDescription =
            if (s.idCancion in liked) "Quitar de favoritos" else "Añadir a favoritos"; this.like.setOnClickListener {
            this@CancionAdapter.like?.invoke(
                s
            )
        }
        }
    }
}
