package com.navvis.takehome.repository

import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.merge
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

private val API_RETRY_DELAY = 5.seconds
private val API_AWAIT_TIMEOUT = 5.seconds
private val STREAM_ITERATION_DELAY = 1.seconds
private val API_RETRY_COUT = 3

class DataRepository @Inject constructor(
    private val apiProvider: ApiProvider
) {

    fun observeData(): Flow<StreamingModel> = channelFlow {
        Timber.d(">>>\n>>> Starting stream of numbers and inputs...")
        receiveStream(
            { fetchApi { apiProvider.getNumbers() } },
            { StreamingModel.Numbers(it) }
        )

        receiveStream(
            { fetchApi { apiProvider.getInputs() } },
            { StreamingModel.Inputs(it) }
        )

        Timber.d("<<<\n<<< Stream completed")
    }

    private fun <T : StreamingModel> ProducerScope<T>.receiveStream(
        getStreamPack: suspend () -> Result<List<Int?>>,
        streamModelMapper: (List<Int?>) -> T
    ) {
        launch {
            while (true) {
                val pack = getStreamPack()

                if (pack.isFailure) {
                    Timber.e(":: stream pack error (${pack.exceptionOrNull()?.message}), skipping")
                } else if (pack.getOrNull()?.isEmpty() == true) {
                    Timber.e(":: stream pack empty, exiting")
                    break
                }

                pack.getOrNull()?.let {
                    val streamModel = streamModelMapper(it)
                    Timber.d(":: stream model ($streamModel), sending")
                    send(streamModel)
                }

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