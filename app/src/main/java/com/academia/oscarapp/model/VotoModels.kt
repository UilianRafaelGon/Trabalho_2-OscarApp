package com.academia.oscarapp.model

data class VotoRequest(
    val usuarioId: Int,
    val token: Int,
    val filmeId: String,
    val filmeNome: String,
    val diretorId: String,
    val diretorNome: String
)

data class VotoResponse(
    val sucesso: Boolean,
    val mensagem: String? = null
)
