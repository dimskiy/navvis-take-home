package com.navvis.takehome.domain

import com.navvis.takehome.repository.DataRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetInputsCaseTest {

    private lateinit var dataRepository: DataRepository
    private lateinit var getInputsCase: GetInputsCase

    @Before
    fun setUp() {
        dataRepository = mockk()
        getInputsCase = GetInputsCase(dataRepository)
    }

    @Test
    fun `parsed modulo 100 values WHEN repository returns valid list`() = runTest {
        coEvery { dataRepository.observeInputs() } returns flowOf(
            Result.success(
                listOf(
                    125,
                    43,
                    1002,
                    null
                )
            )
        )

        val results = getInputsCase().toList()

        assertEquals(4, results.size)
        assertEquals(Result.success(25), results[0])
        assertEquals(Result.success(43), results[1])
        assertEquals(Result.success(2), results[2])
        assertEquals(Result.success(null), results[3])
    }

    @Test
    fun `empty WHEN repository returns empty list`() = runTest {
        coEvery { dataRepository.observeInputs() } returns flowOf(Result.success(emptyList()))

        val results = getInputsCase().toList()

        assertTrue(results.isEmpty())
    }

    @Test
    fun `failure WHEN repository returns failure`() = runTest {
        val exception = RuntimeException("Input error")
        coEvery { dataRepository.observeInputs() } returns flowOf(Result.failure(exception))

        val results = getInputsCase().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isFailure)
        assertTrue(results[0].exceptionOrNull()?.message?.contains("Input error") == true)
    }
}
