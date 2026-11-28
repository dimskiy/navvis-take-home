package com.navvis.takehome.domain.model

sealed class StreamingModel {
    data class Numbers(val numbers: List<Int?>) : StreamingModel()
    data class Inputs(val inputs: List<Int?>) : StreamingModel()
}