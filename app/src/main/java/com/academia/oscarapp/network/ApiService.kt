package com.academia.oscarapp.network

import com.academia.oscarapp.model.Diretor
import com.academia.oscarapp.model.Filme
import com.academia.oscarapp.model.LoginRequest
import com.academia.oscarapp.model.LoginResponse
import com.academia.oscarapp.model.VotoRequest
import com.academia.oscarapp.model.VotoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("votar")
    suspend fun votar(@Body request: VotoRequest): Response<VotoResponse>

    @GET
    suspend fun listarFilmes(@Url url: String): Response<List<Filme>>

    @GET
    suspend fun listarDiretores(@Url url: String): Response<List<Diretor>>
}
