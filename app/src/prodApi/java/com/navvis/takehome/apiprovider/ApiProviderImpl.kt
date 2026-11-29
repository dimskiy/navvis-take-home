package com.navvis.takehome.apiprovider

import com.navvis.takehome.repository.ApiProvider
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject

private const val BASE_URL = "https://navvis.com/"

class ApiProviderImpl @Inject constructor() : ApiProvider {

    private val api: NavVisApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NavVisApi::class.java)
    }

    override suspend fun getNumbers(): List<Int?> {
        val dto = api.getNumbers()
        return dto.numbers
    }

    override suspend fun getInputs(): List<Int?> {
        val dto = api.getInputs()
        return dto.inputs
    }
}