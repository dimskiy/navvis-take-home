package com.navvis.takehome.repository

import com.navvis.takehome.domain.DataReading
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import java.util.Stack
import javax.inject.Inject
import kotlin.collections.forEach
import kotlin.contracts.Returns
import kotlin.coroutines.suspendCoroutine
import kotlin.time.Duration.Companion.seconds

/**
 * This class created without interface implementation for simplicity: chances we will have different
 * repositories with the same interface are low here, and it is 100% local dependency isolated from
 * undesired breaking changes. Tests will be handled with mocking framework that support this scenario.
 */

private val API_RETRY_DELAY = 5.seconds
private val API_AWAIT_TIMEOUT = 5.seconds
private val API_RETRY_COUT = 3

class DataRepository @Inject constructor(
    private val apiProvider: ApiProvider
) {

    fun observeData(): Flow<StreamingModel> = flow {
        var numbersDone = false
        var inputsDone = false

        while (true) {
            if (!numbersDone) {
                val numbersPack = fetchApi { apiProvider.getNumbers() }
                if (numbersPack.isFailure) {
                    throw Exception(numbersPack.exceptionOrNull())
                } else if (numbersPack.getOrNull()?.isEmpty() == true) {
                    numbersDone = true
                }
                numbersPack.getOrNull()?.let {
                    emit(StreamingModel.Numbers(it))
                }
            }

            if (!inputsDone) {
                val inputsPack = fetchApi { apiProvider.getInputs() }
                if (inputsPack.isFailure) {
                    throw Exception(inputsPack.exceptionOrNull())
                } else if (inputsPack.getOrNull()?.isEmpty() == true) {
                    inputsDone = true
                }
                inputsPack.getOrNull()?.let {
                    emit(StreamingModel.Inputs(it))
                }
            }

            if (numbersDone && inputsDone) break
        }
    }

    private suspend fun <T> fetchApi(call: suspend () -> T): Result<T> {
        var retryCount = API_RETRY_COUT
        var lastException: Exception? = null

        while (retryCount-- > 0) {
            try {
                return withTimeout(API_AWAIT_TIMEOUT) {
                    Result.success(call())
                }
            } catch (e: Exception) {
                // Better to have specific exception here, but im cutting corners as task description suggests
                lastException = e
                delay(API_RETRY_DELAY)
                continue;
            }
        }

        return Result.failure(Exception(lastException?.message))
    }
}