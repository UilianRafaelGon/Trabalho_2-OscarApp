package com.academia.oscarapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.academia.oscarapp.R
import com.academia.oscarapp.model.LoginRequest
import com.academia.oscarapp.model.LoginResponse
import com.academia.oscarapp.network.ApiClient
import com.academia.oscarapp.network.BackendConfig
import com.academia.oscarapp.session.SessaoUsuario
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : BaseActivity() {

    private lateinit var etLogin: EditText
    private lateinit var etSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvConfigurarServidor: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        setupToolbarAndInsets(showBackButton = false, title = getString(R.string.app_name))

        etLogin = findViewById(R.id.etLogin)
        etSenha = findViewById(R.id.etSenha)
        btnEntrar = findViewById(R.id.btnEntrar)
        progressBar = findViewById(R.id.progressBarLogin)
        tvConfigurarServidor = findViewById(R.id.tvConfigurarServidor)

        btnEntrar.setOnClickListener {
            realizarLogin()
        }

        tvConfigurarServidor.setOnClickListener {
            mostrarDialogoConfiguracao()
        }
    }

    private fun mostrarDialogoConfiguracao() {
        val etUrl = EditText(this).apply {
            setText(BackendConfig.getBaseUrl())
            setSelection(text.length)
            hint = "http://IP_DO_NOTEBOOK:3000/"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_URI
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
            addView(etUrl)
        }

        AlertDialog.Builder(this)
            .setTitle("Configurar Servidor")
            .setMessage("Informe o endereço do backend (ex: http://192.168.0.10:3000/).\n\nNo emulador use 10.0.2.2; no celular use o IP do notebook na mesma rede.")
            .setView(container)
            .setPositiveButton("Salvar") { _, _ ->
                val url = etUrl.text.toString().trim()
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    BackendConfig.setBaseUrl(url)
                    Toast.makeText(this, "Servidor configurado: ${BackendConfig.getBaseUrl()}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "URL inválida. Use http:// ou https://", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun realizarLogin() {
        val login = etLogin.text.toString().trim()
        val senha = etSenha.text.toString().trim()

        if (login.isEmpty()) {
            etLogin.error = "Informe o login"
            etLogin.requestFocus()
            return
        }

        if (senha.isEmpty()) {
            etSenha.error = "Informe a senha"
            etSenha.requestFocus()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnEntrar.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiClient.apiService.login(LoginRequest(login, senha))
                }

                if (response.isSuccessful && response.body()?.sucesso == true) {
                    val body = response.body()!!
                    SessaoUsuario.limpar()
                    SessaoUsuario.usuarioId = body.usuarioId
                    SessaoUsuario.login = body.login ?: login
                    SessaoUsuario.token = body.token
                    SessaoUsuario.jaVotou = body.jaVotou
                    if (body.jaVotou) {
                        SessaoUsuario.filmeId = body.filmeId
                        SessaoUsuario.filmeNome = body.filmeVotado
                        SessaoUsuario.diretorId = body.diretorId
                        SessaoUsuario.diretorNome = body.diretorVotado
                    }

                    startActivity(Intent(this@LoginActivity, WelcomeActivity::class.java))
                    finish()
                } else {
                    val erroMsg = extrairMensagemErro(response.errorBody()?.string())
                        ?: "Login ou senha inválidos."
                    Toast.makeText(this@LoginActivity, erroMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Erro de conexão com o servidor: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                progressBar.visibility = View.GONE
                btnEntrar.isEnabled = true
            }
        }
    }

    private fun extrairMensagemErro(errorJson: String?): String? {
        if (errorJson.isNullOrBlank()) return null
        return try {
            Gson().fromJson(errorJson, LoginResponse::class.java)?.mensagem
        } catch (e: Exception) {
            null
        }
    }
}
