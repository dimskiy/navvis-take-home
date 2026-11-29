package com.navvis.takehome.domain

import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.repository.DataRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetSectionsCaseTest {

    private lateinit var dataRepository: DataRepository
    private lateinit var getSectionsCase: GetSectionsCase

    @Before
    fun setUp() {
        dataRepository = mockk()
        getSectionsCase = GetSectionsCase(dataRepository)
    }

    @Test
    fun `section and item valid WHEN number is 132`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(
            Result.success(
                listOf(
                    132,
                    null
                )
            )
        )

        val results = getSectionsCase().toList()

        assertEquals(2, results.size)
        assertTrue(results[0].isSuccess)
        val model = results[0].getOrNull()
        assertEquals(DataReadingModel.Section.SECTION_1, model?.section)
        assertEquals(DataReadingModel.SectionItem.ITEM_2, model?.item)
        assertTrue(model?.showInput == true)

        assertTrue(results[1].isSuccess)
        assertNull(results[1].getOrNull())
    }

    @Test
    fun `null section WHEN number is greater than 255`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(Result.success(listOf(300)))

        val results = getSectionsCase().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isSuccess)
        val model = results[0].getOrNull()
        assertNull(model?.section)
    }

    @Test
    fun `test invoke emits empty WHEN repository returns empty list`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(Result.success(emptyList()))

        val results = getSectionsCase().toList()

        assertTrue(results.isEmpty())
    }

    @Test
    fun `test invoke emits failure WHEN repository returns failure`() = runTest {
        val exception = RuntimeException("Numbers error")
        coEvery { dataRepository.observeNumbers() } returns flowOf(Result.failure(exception))

        val results = getSectionsCase().toList()

        assertEquals(1, results.size)
        assertTrue(results[0].isFailure)
        assertTrue(results[0].exceptionOrNull()?.message?.contains("Numbers error") == true)
    }
}
