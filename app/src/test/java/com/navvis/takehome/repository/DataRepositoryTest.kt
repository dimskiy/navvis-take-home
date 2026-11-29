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
    fun `test observeNumbers emits numbers WHEN API returns valid data`() = runTest {
        coEvery { apiProvider.getNumbers() } returnsMany listOf(listOf(4, 150), emptyList())

        val results = repository.observeNumbers().toList()

        assertEquals(listOf(listOf(4, 150)), results)
    }

    @Test
    fun `test observeInputs emits inputs WHEN API returns valid data`() = runTest {
        coEvery { apiProvider.getInputs() } returnsMany listOf(listOf(10, 25), emptyList())

        val results = repository.observeInputs().toList()

        assertEquals(listOf(listOf(10, 25)), results)
    }

    @Test
    fun `test observeNumbers preserves null values WHEN API returns null items`() = runTest {
        coEvery { apiProvider.getNumbers() } returnsMany listOf(listOf(13, null, 146), emptyList())

        val results = repository.observeNumbers().toList()

        assertEquals(listOf(listOf(13, null, 146)), results)
    }

    @Test
    fun `test observeNumbers exits stream WHEN pack is empty`() = runTest {
        coEvery { apiProvider.getNumbers() } returns emptyList()

        val results = repository.observeNumbers().toList()

        assertTrue(results.isEmpty())
    }

    @Test
    fun `test observeNumbers skips pack WHEN pack is failure`() = runTest {
        var attempts = 0
        coEvery { apiProvider.getNumbers() } coAnswers {
            attempts++
            when (attempts) {
                1, 2, 3 -> throw RuntimeException("Persistent error")
                4 -> listOf(42)
                else -> emptyList()
            }
        }

        val results = repository.observeNumbers().toList()

        assertEquals(listOf(listOf(42)), results)
    }

    @Test
    fun `test observeInputs skips pack WHEN pack is failure`() = runTest {
        var attempts = 0
        coEvery { apiProvider.getInputs() } coAnswers {
            attempts++
            when (attempts) {
                1, 2, 3 -> throw RuntimeException("Inputs error")
                4 -> listOf(50)
                else -> emptyList()
            }
        }

        val results = repository.observeInputs().toList()

        assertEquals(listOf(listOf(50)), results)
    }

    @Test
    fun `test observeNumbers retries and recovers WHEN API fails temporarily before succeeding`() =
        runTest {
            var attempts = 0
            coEvery { apiProvider.getNumbers() } coAnswers {
                attempts++
                when (attempts) {
                    1 -> throw RuntimeException("Temporary network error")
                    2 -> listOf(42)
                    else -> emptyList()
                }
            }

            val results = repository.observeNumbers().toList()

            assertEquals(listOf(listOf(42)), results)
        }

    @Test
    fun `test observeNumbers retries on timeout WHEN API response takes longer than timeout limit`() =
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

            val results = repository.observeNumbers().toList()

            assertEquals(listOf(listOf(99)), results)
        }

    @Test
    fun `test observeNumbers streams multiple sequential data packs WHEN API returns consecutive non-empty packs`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returnsMany listOf(
                listOf(1, 2),
                listOf(3, 4),
                emptyList()
            )

            val results = repository.observeNumbers().toList()

            assertEquals(2, results.size)
            assertEquals(listOf(1, 2), results[0])
            assertEquals(listOf(3, 4), results[1])
        }
}
