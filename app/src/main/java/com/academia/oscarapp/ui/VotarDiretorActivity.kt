package com.academia.oscarapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.academia.oscarapp.R
import com.academia.oscarapp.model.Diretor
import com.academia.oscarapp.network.ApiClient
import com.academia.oscarapp.session.SessaoUsuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VotarDiretorActivity : BaseActivity() {

    private lateinit var radioGroup: RadioGroup
    private lateinit var progressBar: ProgressBar
    private lateinit var btnConfirmar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_votar_diretor)
        setupToolbarAndInsets(showBackButton = true)

        radioGroup = findViewById(R.id.radioGroupDiretores)
        progressBar = findViewById(R.id.progressBarDiretores)
        btnConfirmar = findViewById(R.id.btnConfirmarDiretor)

        if (SessaoUsuario.jaVotou) {
            btnConfirmar.isEnabled = false
            btnConfirmar.alpha = 0.5f
            btnConfirmar.text = "Voto já confirmado"
        }

        carregarDiretores()

        btnConfirmar.setOnClickListener {
            val selectedId = radioGroup.checkedRadioButtonId
            if (selectedId == -1) {
                Toast.makeText(this, "Selecione um diretor.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val radioSelecionado = findViewById<RadioButton>(selectedId)
            val diretor = radioSelecionado.tag as? Diretor
            if (diretor != null) {
                SessaoUsuario.diretorId = diretor.id
                SessaoUsuario.diretorNome = diretor.nome
                Toast.makeText(
                    this,
                    "Diretor \"${diretor.nome}\" selecionado localmente!",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }

    private fun carregarDiretores() {
        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.listarDiretores(ApiClient.URL_DIRETORES)
                }

                if (response.isSuccessful && response.body() != null) {
                    val diretores = response.body()!!
                    montarRadioGroup(diretores)
                } else {
                    Toast.makeText(
                        this@VotarDiretorActivity,
                        "Não foi possível carregar os diretores.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@VotarDiretorActivity,
                    "Erro ao buscar diretores: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun montarRadioGroup(diretores: List<Diretor>) {
        radioGroup.removeAllViews()
        for (diretor in diretores) {
            val rb = RadioButton(this).apply {
                id = View.generateViewId()
                text = diretor.nome
                textSize = 17f
                setPadding(12, 20, 12, 20)
                tag = diretor
                isEnabled = !SessaoUsuario.jaVotou
            }
            radioGroup.addView(rb)

            val selecionadoPorId = SessaoUsuario.diretorId != null && SessaoUsuario.diretorId == diretor.id
            val selecionadoPorNome = SessaoUsuario.diretorId == null && SessaoUsuario.diretorNome == diretor.nome
            if (selecionadoPorId || selecionadoPorNome) {
                rb.isChecked = true
            }
        }
    }
}
