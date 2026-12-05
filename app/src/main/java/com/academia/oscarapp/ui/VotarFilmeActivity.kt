package com.academia.oscarapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.academia.oscarapp.R
import com.academia.oscarapp.adapter.FilmeAdapter
import com.academia.oscarapp.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VotarFilmeActivity : AppCompatActivity() {

    private lateinit var recyclerFilmes: RecyclerView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_votar_filme)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        recyclerFilmes = findViewById(R.id.recyclerFilmes)
        progressBar = findViewById(R.id.progressBarFilmes)

        recyclerFilmes.layoutManager = LinearLayoutManager(this)
        carregarFilmes()
    }

    private fun carregarFilmes() {
        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.listarFilmes(ApiClient.URL_FILMES)
                }

                if (response.isSuccessful && response.body() != null) {
                    val listaFilmes = response.body()!!
                    recyclerFilmes.adapter = FilmeAdapter(listaFilmes) { filme ->
                        val intent = Intent(this@VotarFilmeActivity, DetalhesFilmeActivity::class.java)
                        intent.putExtra("filme_id", filme.id)
                        intent.putExtra("filme_nome", filme.nome)
                        intent.putExtra("filme_genero", filme.genero)
                        intent.putExtra("filme_foto", filme.foto)
                        startActivity(intent)
                    }
                } else {
                    Toast.makeText(
                        this@VotarFilmeActivity,
                        "Não foi possível carregar os filmes.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@VotarFilmeActivity,
                    "Erro ao buscar filmes: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
}
