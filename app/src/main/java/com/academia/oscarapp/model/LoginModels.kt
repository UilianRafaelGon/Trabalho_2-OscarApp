package com.academia.oscarapp.model

data class LoginRequest(
    val login: String,
    val senha: String
)

data class LoginResponse(
    val sucesso: Boolean,
    val mensagem: String? = null,
    val usuarioId: Int = 0,
    val login: String? = null,
    val token: Int = -1,
    val jaVotou: Boolean = false,
    val filmeId: String? = null,
    val filmeVotado: String? = null,
    val diretorId: String? = null,
    val diretorVotado: String? = null
)
