package com.navvis.takehome.apiprovider

import com.navvis.takehome.repository.ApiProvider
import kotlinx.coroutines.delay
import kotlin.concurrent.atomics.AtomicInt
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.fetchAndIncrement
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * This is mock API provider that simulates network delays and delivers 2 data streams with
 * some null-states inside and proper end sequence. Repeating fetch of the API after end sequence
 * will trigger unconditional error to test UI error handling
 */
@OptIn(ExperimentalAtomicApi::class)
class ApiProviderImpl : ApiProvider {

    private val numbers = listOf(
        listOf(4, 150, 12, 21, 136, 16),
        listOf(13, null, 146, 254),
        listOf<Int>()
    )
    private val inputs = listOf(
        listOf(10, 25, 17, 39, 1, 76, 4123),
        listOf(100, 250, null),
        listOf<Int>()
    )

    private val numbersSetCounter = AtomicInt(0);
    private val inputsSetCounter = AtomicInt(0);
    private val simulatedBaseDelay = 500.milliseconds


    override suspend fun getNumbers(): Result<List<Int?>> {
        val dataSetNum = numbersSetCounter.fetchAndIncrement()

        return if (dataSetNum <= numbers.size) {
            delay((simulatedBaseDelay.inWholeMilliseconds * dataSetNum).milliseconds)
            Result.success(numbers[dataSetNum])
        } else {
            Result.failure(Exception("No more numbers in mocks provider"))
        }
    }

    override suspend fun getInputs(): Result<List<Int?>> {
        val dataSetNum = inputsSetCounter.fetchAndIncrement()

        return if (dataSetNum <= inputs.size) {
            delay((simulatedBaseDelay.inWholeMilliseconds * 0.7 * dataSetNum).milliseconds)
            Result.success(inputs[dataSetNum])
        } else {
            Result.failure(Exception("No more inputs in mocks provider"))
        }
    }
}