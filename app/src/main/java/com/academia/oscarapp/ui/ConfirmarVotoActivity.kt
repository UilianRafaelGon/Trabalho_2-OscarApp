package com.academia.oscarapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.academia.oscarapp.R
import com.academia.oscarapp.model.VotoRequest
import com.academia.oscarapp.model.VotoResponse
import com.academia.oscarapp.network.ApiClient
import com.academia.oscarapp.session.SessaoUsuario
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConfirmarVotoActivity : AppCompatActivity() {

    private lateinit var tvResumoFilme: TextView
    private lateinit var tvResumoDiretor: TextView
    private lateinit var tvStatusBloqueio: TextView
    private lateinit var etToken: EditText
    private lateinit var btnEnviarVoto: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmar_voto)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        tvResumoFilme = findViewById(R.id.tvResumoFilme)
        tvResumoDiretor = findViewById(R.id.tvResumoDiretor)
        tvStatusBloqueio = findViewById(R.id.tvStatusBloqueio)
        etToken = findViewById(R.id.etTokenConfirmacao)
        btnEnviarVoto = findViewById(R.id.btnEnviarVoto)
        progressBar = findViewById(R.id.progressBarConfirmar)

        atualizarResumo()
        aplicarBloqueioSeVotou()

        btnEnviarVoto.setOnClickListener {
            enviarVoto()
        }
    }

    private fun atualizarResumo() {
        tvResumoFilme.text = SessaoUsuario.filmeNome ?: "Nenhum filme selecionado"
        tvResumoDiretor.text = SessaoUsuario.diretorNome ?: "Nenhum diretor selecionado"
    }

    private fun aplicarBloqueioSeVotou() {
        if (SessaoUsuario.jaVotou) {
            tvStatusBloqueio.visibility = View.VISIBLE
            etToken.isEnabled = false
            btnEnviarVoto.isEnabled = false
            btnEnviarVoto.alpha = 0.5f
            btnEnviarVoto.text = "Voto Confirmado"
        }
    }

    private fun enviarVoto() {
        val filmeId = SessaoUsuario.filmeId
        val filmeNome = SessaoUsuario.filmeNome
        val diretorId = SessaoUsuario.diretorId
        val diretorNome = SessaoUsuario.diretorNome

        if (filmeId.isNullOrBlank() || filmeNome.isNullOrBlank()) {
            mostrarDialogo("Atenção", "Escolha um filme antes de confirmar o voto.")
            return
        }

        if (diretorId.isNullOrBlank() || diretorNome.isNullOrBlank()) {
            mostrarDialogo("Atenção", "Escolha um diretor antes de confirmar o voto.")
            return
        }

        val tokenTexto = etToken.text.toString().trim()
        if (tokenTexto.isEmpty()) {
            etToken.error = "Informe o token de votação"
            etToken.requestFocus()
            return
        }

        val tokenInformado = tokenTexto.toIntOrNull()
        if (tokenInformado == null) {
            etToken.error = "Token inválido"
            etToken.requestFocus()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnEnviarVoto.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = VotoRequest(
                    usuarioId = SessaoUsuario.usuarioId,
                    token = tokenInformado,
                    filmeId = filmeId,
                    filmeNome = filmeNome,
                    diretorId = diretorId,
                    diretorNome = diretorNome
                )

                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.votar(request)
                }

                if (response.isSuccessful && response.body()?.sucesso == true) {
                    SessaoUsuario.jaVotou = true
                    aplicarBloqueioSeVotou()
                    mostrarDialogo(
                        "Sucesso",
                        response.body()?.mensagem ?: "Voto registrado com sucesso!"
                    )
                } else {
                    val msgErro = extrairMensagemErro(response.errorBody()?.string())
                        ?: "Não foi possível confirmar o voto."
                    btnEnviarVoto.isEnabled = true
                    mostrarDialogo("Falha na Confirmação", msgErro)
                }
            } catch (e: Exception) {
                btnEnviarVoto.isEnabled = true
                mostrarDialogo(
                    "Erro de Conexão",
                    "Não foi possível conectar ao servidor: ${e.localizedMessage}"
                )
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun extrairMensagemErro(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            Gson().fromJson(errorJson, VotoResponse::class.java)?.mensagem
        } catch (e: Exception) {
            null
        }
    }

    private fun mostrarDialogo(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }
}
