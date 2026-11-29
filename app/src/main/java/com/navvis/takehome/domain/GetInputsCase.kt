package com.navvis.takehome.domain

import com.navvis.takehome.repository.DataRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.math.abs

class GetInputsCase @Inject constructor(
    private val repository: DataRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Int?> = repository.observeInputs()
        .flatMapConcat(List<Int?>::asFlow)
        .map { inputRaw ->
            inputRaw?.let { abs(it) % 100 }
        }
}