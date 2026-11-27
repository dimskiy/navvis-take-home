package com.navvis.takehome.repository

interface ApiProvider {

    suspend fun getNumbers(): List<Int?>

    suspend fun getInputs(): List<Int?>

}