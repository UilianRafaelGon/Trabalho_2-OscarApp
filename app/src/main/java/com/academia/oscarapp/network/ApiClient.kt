package com.academia.oscarapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    const val URL_FILMES = "http://200.236.3.97/filme.json"
    const val URL_DIRETORES = "http://200.236.3.97/diretor.json"

    private var cachedBaseUrl: String? = null
    private var cachedService: ApiService? = null

    val apiService: ApiService
        get() {
            val url = BackendConfig.getBaseUrl()
            if (cachedBaseUrl != url || cachedService == null) {
                cachedBaseUrl = url
                cachedService = Retrofit.Builder()
                    .baseUrl(url)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService::class.java)
            }
            return cachedService!!
        }
}
