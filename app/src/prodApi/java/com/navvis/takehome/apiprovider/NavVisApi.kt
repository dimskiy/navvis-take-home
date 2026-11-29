package com.navvis.takehome.apiprovider

import retrofit2.http.GET

interface NavVisApi {

    @GET("numbers")
    suspend fun getNumbers(): NumbersApiDto

    @GET("computation_inputs")
    suspend fun getInputs(): InputsApiDto
}