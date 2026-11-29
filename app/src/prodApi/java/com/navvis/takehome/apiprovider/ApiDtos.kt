package com.navvis.takehome.apiprovider

import kotlinx.serialization.SerialName

data class NumbersApiDto(
    @SerialName("numbers")
    val numbers: List<Int?>
)

data class InputsApiDto(
    @SerialName("computation_input")
    val inputs: List<Int?>
)