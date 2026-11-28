package com.navvis.takehome.repository

import com.navvis.takehome.domain.model.StreamingModel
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
        coEvery { apiProvider.getNumbers() } returns listOf(4, 150) andThen emptyList()
        coEvery { apiProvider.getInputs() } returns listOf(10, 25) andThen emptyList()

        val results = repository.observeData().toList()

        assertTrue(results.contains(StreamingModel.Numbers(listOf(4, 150))))
        assertTrue(results.contains(StreamingModel.Inputs(listOf(10, 25))))
    }

    @Test
    fun `test observeData preserves null values in streams WHEN API returns null items`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returns listOf(13, null, 146) andThen emptyList()
            coEvery { apiProvider.getInputs() } returns listOf(100, null) andThen emptyList()

            val results = repository.observeData().toList()

            assertTrue(results.contains(StreamingModel.Numbers(listOf(13, null, 146))))
            assertTrue(results.contains(StreamingModel.Inputs(listOf(100, null))))
        }

    @Test
    fun `test observeData exits stream WHEN pack is empty`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returns emptyList()
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertTrue(results.isEmpty())
        }

    @Test
    fun `test observeData skips pack WHEN pack is failure on numbers stream`() =
        runTest {
            coEvery { apiProvider.getNumbers() } throws RuntimeException("Persistent error") andThenThrows RuntimeException(
                "Persistent error"
            ) andThenThrows RuntimeException("Persistent error") andThen listOf(42) andThen emptyList()
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(listOf(StreamingModel.Numbers(listOf(42))), results)
        }

    @Test
    fun `test observeData skips pack WHEN pack is failure on inputs stream`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returns emptyList()
            coEvery { apiProvider.getInputs() } throws RuntimeException("Inputs error") andThenThrows RuntimeException(
                "Inputs error"
            ) andThenThrows RuntimeException("Inputs error") andThen listOf(50) andThen emptyList()

            val results = repository.observeData().toList()

            assertEquals(listOf(StreamingModel.Inputs(listOf(50))), results)
        }

    @Test
    fun `test observeData retries and recovers WHEN API fails temporarily before succeeding`() =
        runTest {
            coEvery { apiProvider.getNumbers() } throws RuntimeException("Temporary network error") andThen listOf(
                42
            ) andThen emptyList()
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(listOf(StreamingModel.Numbers(listOf(42))), results)
        }

    @Test
    fun `test observeData retries on timeout WHEN API response takes longer than timeout limit`() =
        runTest {
            coEvery { apiProvider.getNumbers() } coAnswers {
                delay(10.seconds)
                listOf(1)
            } andThen listOf(99) andThen emptyList()
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(listOf(StreamingModel.Numbers(listOf(99))), results)
        }

    @Test
    fun `test observeData streams multiple sequential data packs WHEN API returns consecutive non-empty packs`() =
        runTest {
            coEvery { apiProvider.getNumbers() } returns listOf(1, 2) andThen listOf(
                3,
                4
            ) andThen emptyList()
            coEvery { apiProvider.getInputs() } returns emptyList()

            val results = repository.observeData().toList()

            assertEquals(2, results.size)
            assertEquals(StreamingModel.Numbers(listOf(1, 2)), results[0])
            assertEquals(StreamingModel.Numbers(listOf(3, 4)), results[1])
        }
}
