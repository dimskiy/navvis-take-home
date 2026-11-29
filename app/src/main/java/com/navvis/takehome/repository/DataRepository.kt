package com.navvis.takehome.repository

import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/**
 * This class created without interface implementation for simplicity: chances we will have different
 * repositories with the same interface are low here, and it is 100% local dependency isolated from
 * undesired breaking changes. Tests will be handled with mocking framework that support this scenario.
 */

private val API_RETRY_DELAY = 3.seconds
private val API_AWAIT_TIMEOUT = 5.seconds
private val STREAM_ITERATION_DELAY = 1.seconds
private val API_RETRY_COUT = 2

class DataRepository @Inject constructor(
    private val apiProvider: ApiProvider
) {

    fun observeNumbers(): Flow<Result<List<Int?>>> = channelFlow {
        Timber.d(">>>\n>>> Starting stream of numbers...")
        receiveStream {
            fetchApi { apiProvider.getNumbers() }
        }
        Timber.d("<<<\n<<< Stream of numbers completed")
    }

    fun observeInputs(): Flow<Result<List<Int?>>> = channelFlow {
        Timber.d(">>>\n>>> Starting stream of inputs...")
        receiveStream {
            fetchApi { apiProvider.getInputs() }
        }
        Timber.d("<<<\n<<< Stream of inputs completed")
    }

    private fun ProducerScope<Result<List<Int?>>>.receiveStream(
        getStreamPack: suspend () -> Result<List<Int?>>
    ) {
        launch {
            while (true) {
                val pack = getStreamPack()

                if (pack.isFailure) {
                    Timber.w(":: stream pack error (${pack.exceptionOrNull()?.message}), skipping")
                    send(Result.failure(Exception(pack.exceptionOrNull())))
                    break
                } else if (pack.getOrNull()?.isEmpty() == true) {
                    Timber.w(":: stream pack empty, exiting")
                    break
                }

                pack.getOrNull()?.let {
                    Timber.d(":: stream model ($it), sending")
                    send(Result.success(it))
                } ?: Timber.w(":: empty stream model received, skipping")

                delay(STREAM_ITERATION_DELAY)
            }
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