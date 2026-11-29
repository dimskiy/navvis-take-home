package com.navvis.takehome.apiprovider

import com.navvis.takehome.repository.ApiProvider
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import javax.inject.Inject

private const val BASE_URL = "https://navvis.com/"

class ApiProviderImpl @Inject constructor() : ApiProvider {
    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Timber.tag("OkHttp").d(message)
    }.apply {
        level = HttpLoggingInterceptor.Level.HEADERS
    }

    private val okhttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val api: NavVisApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okhttpClient)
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