package com.example.proyecto_corpaliv.data.remote

import com.example.proyecto_corpaliv.data.remote.dto.TasasCambioDto
import com.example.proyecto_corpaliv.data.remote.dto.WikiResumenDto
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers

interface WikiApiService {

    @Headers("User-Agent: CorpalivApp/1.0")
    @GET("api/rest_v1/page/summary/Inclusi%C3%B3n_social")
    suspend fun getResumenInclusion(): Response<WikiResumenDto>

    companion object {

        val instance: WikiApiService by lazy {
            Retrofit.Builder()
                .baseUrl("https://es.wikipedia.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WikiApiService::class.java)
        }
    }
}

interface MonedaApiService {

    @GET("v6/latest/CLP")
    suspend fun getTasasCLP(): Response<TasasCambioDto>

    companion object {

        val instance: MonedaApiService by lazy {
            Retrofit.Builder()
                .baseUrl("https://open.er-api.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(MonedaApiService::class.java)

        }
    }
}