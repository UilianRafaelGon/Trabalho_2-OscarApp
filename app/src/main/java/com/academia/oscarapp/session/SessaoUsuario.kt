package com.academia.oscarapp.session

object SessaoUsuario {
    var usuarioId: Int = 0
    var login: String = ""
    var token: Int = -1
    var jaVotou: Boolean = false

    var filmeId: String? = null
    var filmeNome: String? = null

    var diretorId: String? = null
    var diretorNome: String? = null

    fun limpar() {
        usuarioId = 0
        login = ""
        token = -1
        jaVotou = false
        filmeId = null
        filmeNome = null
        diretorId = null
        diretorNome = null
    }
}
