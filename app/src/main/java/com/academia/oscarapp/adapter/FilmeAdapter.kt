package com.academia.oscarapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.academia.oscarapp.R
import com.academia.oscarapp.model.Filme
import com.squareup.picasso.Picasso

class FilmeAdapter(
    private val filmes: List<Filme>,
    private val onItemClick: (Filme) -> Unit
) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>() {

    class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPoster: ImageView = itemView.findViewById(R.id.ivItemPoster)
        val tvNome: TextView = itemView.findViewById(R.id.tvItemNome)
        val tvGenero: TextView = itemView.findViewById(R.id.tvItemGenero)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        val filme = filmes[position]
        holder.tvNome.text = filme.nome
        holder.tvGenero.text = filme.genero

        val fotoUrl = filme.foto?.trim()
        if (!fotoUrl.isNullOrEmpty()) {
            Picasso.get()
                .load(fotoUrl)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .into(holder.ivPoster)
        } else {
            holder.ivPoster.setImageResource(R.drawable.ic_poster_placeholder)
        }

        holder.itemView.setOnClickListener {
            onItemClick(filme)
        }
    }

    override fun getItemCount(): Int = filmes.size
}
