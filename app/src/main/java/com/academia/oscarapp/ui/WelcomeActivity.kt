package com.academia.oscarapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.academia.oscarapp.R
import com.academia.oscarapp.session.SessaoUsuario

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)
        setSupportActionBar(findViewById(R.id.toolbar))

        val tvBoasVindas: TextView = findViewById(R.id.tvBoasVindas)
        val tvToken: TextView = findViewById(R.id.tvToken)
        val btnVotarFilme: Button = findViewById(R.id.btnVotarFilme)
        val btnVotarDiretor: Button = findViewById(R.id.btnVotarDiretor)
        val btnConfirmarVoto: Button = findViewById(R.id.btnConfirmarVoto)
        val btnSair: Button = findViewById(R.id.btnSair)

        tvBoasVindas.text = "Bem-vindo(a), ${SessaoUsuario.login}!"
        tvToken.text = SessaoUsuario.token.toString()

        btnVotarFilme.setOnClickListener {
            startActivity(Intent(this, VotarFilmeActivity::class.java))
        }

        btnVotarDiretor.setOnClickListener {
            startActivity(Intent(this, VotarDiretorActivity::class.java))
        }

        btnConfirmarVoto.setOnClickListener {
            startActivity(Intent(this, ConfirmarVotoActivity::class.java))
        }

        btnSair.setOnClickListener {
            SessaoUsuario.limpar()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
