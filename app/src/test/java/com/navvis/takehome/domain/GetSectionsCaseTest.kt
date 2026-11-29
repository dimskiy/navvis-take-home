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
    fun `section_1 item_2 flag_show WHEN number is 132`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(
            Result.success(
                listOf(132)
            )
        )

        val result = getSectionsCase().toList().first()

        assertTrue("Expected no major flow errors", result.isSuccess)
        assertEquals(DataReadingModel.Section.SECTION_1, result.getOrNull()?.section)
        assertEquals(DataReadingModel.SectionItem.ITEM_2, result.getOrNull()?.item)
        assertTrue("Expected show flag 'TRUE'", result.getOrNull()?.showInput == true)
    }

    @Test
    fun `section_2 item_null flag_not_show WHEN number is 65`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(
            Result.success(
                listOf(65)
            )
        )

        val result = getSectionsCase().toList().first()

        assertTrue("Expected no major flow errors", result.isSuccess)
        assertEquals(DataReadingModel.Section.SECTION_2, result.getOrNull()?.section)
        assertEquals(null, result.getOrNull()?.item)
        assertTrue("Expected show flag 'FALSE'", result.getOrNull()?.showInput == false)
    }

    @Test
    fun `null section WHEN number is greater than 255`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(Result.success(listOf(300)))

        val result = getSectionsCase().toList().first()

        assertTrue("Expected no major flow errors", result.isSuccess)
        assertNull(result.getOrNull()?.section)
    }

    @Test
    fun `empty WHEN repository returns empty list`() = runTest {
        coEvery { dataRepository.observeNumbers() } returns flowOf(Result.success(emptyList()))

        val results = getSectionsCase().toList()

        assertTrue(results.isEmpty())
    }

    @Test
    fun `failure WHEN repository returns failure`() = runTest {
        val exception = RuntimeException("Numbers error")
        coEvery { dataRepository.observeNumbers() } returns flowOf(Result.failure(exception))

        val result = getSectionsCase().toList().first()

        assertTrue("Flow failure expected", result.isFailure)
        assertTrue(
            "Wrapped exception should has same message",
            result.exceptionOrNull()?.message?.contains(exception.message.toString()) == true
        )
    }
}
