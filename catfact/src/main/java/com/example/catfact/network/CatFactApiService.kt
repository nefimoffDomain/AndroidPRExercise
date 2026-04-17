package com.example.catfact.network

import com.example.catfact.model.CatFact
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface CatFactApiService {
    @GET("fact")
    suspend fun getFact(): CatFact
}

object RetrofitClient {
    val catFactApi: CatFactApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://catfact.ninja/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatFactApiService::class.java)
    }
}
