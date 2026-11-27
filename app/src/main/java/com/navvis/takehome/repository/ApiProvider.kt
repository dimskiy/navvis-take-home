package com.navvis.takehome.repository

interface ApiProvider {

    suspend fun getNumbers(): Result<List<Int?>>

    suspend fun getInputs(): Result<List<Int?>>

}