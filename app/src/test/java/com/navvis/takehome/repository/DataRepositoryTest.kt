package com.navvis.takehome.repository

import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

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

        assertEquals(1, results.size)
        assertEquals(Result.success(listOf(4, 150)), results[0])
    }

    @Test
    fun `test observeInputs emits inputs WHEN API returns valid data`() = runTest {
        coEvery { apiProvider.getInputs() } returnsMany listOf(listOf(10, 25), emptyList())

        val results = repository.observeInputs().toList()

        assertEquals(1, results.size)
        assertEquals(Result.success(listOf(10, 25)), results[0])
    }

    @Test
    fun `test observeNumbers preserves null values WHEN API returns null items`() = runTest {
        coEvery { apiProvider.getNumbers() } returnsMany listOf(listOf(13, null, 146), emptyList())

        val results = repository.observeNumbers().toList()

        assertEquals(1, results.size)
        assertEquals(Result.success(listOf(13, null, 146)), results[0])
    }

    @Test
    fun `test observeNumbers exits stream WHEN pack is empty`() = runTest {
        coEvery { apiProvider.getNumbers() } returns emptyList()

        val results = repository.observeNumbers().toList()

        assertTrue(results.isEmpty())
    }

    @Test
    fun `test observeNumbers emits failure Result WHEN API fails`() = runTest {
        coEvery { apiProvider.getNumbers() } throws RuntimeException("Persistent error")

        val results = repository.observeNumbers().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isFailure)
    }

    @Test
    fun `test observeInputs emits failure Result WHEN API fails`() = runTest {
        coEvery { apiProvider.getInputs() } throws RuntimeException("Inputs error")

        val results = repository.observeInputs().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isFailure)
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
            assertEquals(Result.success(listOf(1, 2)), results[0])
            assertEquals(Result.success(listOf(3, 4)), results[1])
        }
}
