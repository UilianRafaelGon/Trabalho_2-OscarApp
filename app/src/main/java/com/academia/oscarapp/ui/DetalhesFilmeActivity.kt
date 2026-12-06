package com.academia.oscarapp.ui

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.academia.oscarapp.R
import com.academia.oscarapp.session.SessaoUsuario
import com.squareup.picasso.Picasso

class DetalhesFilmeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_filme)
        setupToolbarAndInsets(showBackButton = true)

        val ivPoster: ImageView = findViewById(R.id.ivDetalhesPoster)
        val tvNome: TextView = findViewById(R.id.tvDetalhesNome)
        val tvGenero: TextView = findViewById(R.id.tvDetalhesGenero)
        val btnVotar: Button = findViewById(R.id.btnVotarNesteFilme)

        val filmeId = intent.getStringExtra("filme_id") ?: ""
        val filmeNome = intent.getStringExtra("filme_nome") ?: ""
        val filmeGenero = intent.getStringExtra("filme_genero") ?: ""
        val filmeFoto = intent.getStringExtra("filme_foto") ?: ""

        tvNome.text = filmeNome
        tvGenero.text = filmeGenero

        if (filmeFoto.isNotBlank()) {
            Picasso.get()
                .load(filmeFoto)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .into(ivPoster)
        } else {
            ivPoster.setImageResource(R.drawable.ic_poster_placeholder)
        }

        if (SessaoUsuario.jaVotou) {
            btnVotar.isEnabled = false
            btnVotar.alpha = 0.5f
            btnVotar.text = "Voto já confirmado"
        }

        btnVotar.setOnClickListener {
            SessaoUsuario.filmeId = filmeId
            SessaoUsuario.filmeNome = filmeNome
            Toast.makeText(
                this,
                "Filme \"$filmeNome\" selecionado localmente!",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }
}
