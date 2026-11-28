package com.navvis.takehome.repository

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class DataRepositoryTest {

    private lateinit var apiProvider: ApiProvider
    private lateinit var repository: DataRepository

    @Before
    fun setUp() {
        apiProvider = mockk()
        repository = DataRepository(apiProvider)
    }

    @Test
    fun `test observeData emits numbers and inputs WHEN API returns valid data`() = runTest {
        coEvery { apiProvider.getNumbers() } returnsMany listOf(listOf(4, 150), emptyList())
        coEvery { apiProvider.getInputs() } returnsMany listOf(listOf(10, 25), emptyList())

        val results = repository.observeData().toList()

        assertTrue(results.contains(StreamingModel.Numbers(listOf(4, 150))))
        assertTrue(results.contains(StreamingModel.Inputs(listOf(10, 25))))
    }

    @Test
    fun `test observeData preserves null values in streams WHEN API returns null items`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returnsMany listOf(
                listOf(13, null, 146),
                emptyList()
            )
            coEvery { apiProvider.getInputs() } returnsMany listOf(listOf(100, null), emptyList())

            val results = repository.observeData().toList()

            assertTrue(results.contains(StreamingModel.Numbers(listOf(13, null, 146))))
            assertTrue(results.contains(StreamingModel.Inputs(listOf(100, null))))
        }

    @Test
    fun `test observeData completes without emissions WHEN API returns empty lists initially`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returns emptyList()
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertTrue(results.isEmpty())
        }

    @Test
    fun `test observeData retries and recovers WHEN API fails temporarily before succeeding`() =
        runTest {
            var numbersAttempts = 0
            coEvery { apiProvider.getNumbers() } answers {
                numbersAttempts++
                when (numbersAttempts) {
                    1 -> throw RuntimeException("Temporary network error")
                    2 -> listOf(42)
                    else -> emptyList()
                }
            }
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(listOf(StreamingModel.Numbers(listOf(42))), results)
        }

    @Test
    fun `test observeData throws exception WHEN API fails consistently exceeding retry limit`() =
        runTest {
            coEvery { apiProvider.getNumbers() } throws RuntimeException("Persistent server error")
            coEvery { apiProvider.getInputs() } returns emptyList()

            var exceptionThrown = false
            try {
                repository.observeData().toList()
            } catch (_: Exception) {
                exceptionThrown = true
            }

            assertTrue(exceptionThrown)
        }

    @Test
    fun `test observeData retries on timeout WHEN API response takes longer than timeout limit`() =
        runTest {
            var attempts = 0
            coEvery { apiProvider.getNumbers() } coAnswers {
                attempts++
                when (attempts) {
                    1 -> {
                        delay(10.seconds)
                        listOf(1)
                    }

                    2 -> listOf(99)
                    else -> emptyList()
                }
            }
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(listOf(StreamingModel.Numbers(listOf(99))), results)
        }

    @Test
    fun `test observeData streams multiple sequential data packs WHEN API returns consecutive non-empty packs`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returnsMany listOf(
                listOf(1, 2),
                listOf(3, 4),
                emptyList()
            )
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(2, results.size)
            assertEquals(StreamingModel.Numbers(listOf(1, 2)), results[0])
            assertEquals(StreamingModel.Numbers(listOf(3, 4)), results[1])
        }
}
