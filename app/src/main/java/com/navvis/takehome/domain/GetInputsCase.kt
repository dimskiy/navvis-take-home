package com.navvis.takehome.domain

import com.navvis.takehome.repository.DataRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.math.abs

class GetInputsCase @Inject constructor(
    private val repository: DataRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<Result<Int?>> = repository.observeInputs()
        .flatMapConcat { result ->
            if (result.isSuccess) {
                result.getOrNull()?.asFlow()?.map { inputRaw ->
                    val model = inputRaw?.let { abs(it) % 100 }
                    Result.success(model)
                } ?: flowOf(Result.success(null))
            } else {
                flowOf(Result.failure<Int?>(Exception(result.exceptionOrNull())))
            }
        }
}