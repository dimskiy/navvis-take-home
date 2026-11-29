package com.navvis.takehome.presentation.viewmodel

import com.navvis.takehome.domain.GetInputsCase
import com.navvis.takehome.domain.GetNewIdCase
import com.navvis.takehome.domain.GetSectionsCase
import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.domain.model.DataReadingModel.Section
import com.navvis.takehome.domain.model.DataReadingModel.SectionItem
import com.navvis.takehome.presentation.model.UiErrorsModel
import com.navvis.takehome.presentation.model.UserAction
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {

    private lateinit var viewModel: MainScreenViewModel

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var getSections: GetSectionsCase
    private lateinit var getInputs: GetInputsCase
    private lateinit var idGenerator: GetNewIdCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getSections = mockk()
        getInputs = mockk()
        idGenerator = GetNewIdCase()

        viewModel = MainScreenViewModel(
            getSections = getSections,
            getInputs = getInputs,
            idGenerator = idGenerator,
            ioDispatcher = testDispatcher,
            offloadDispatcher = testDispatcher
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test uiContent displays parsed sections and items WHEN cases return valid streams`() =
        runTest {
            val reading = DataReadingModel(
                section = Section.SECTION_1,
                item = SectionItem.ITEM_1,
                showInput = true
            )
            coEvery { getSections() } returns flowOf(Result.success(reading))
            coEvery { getInputs() } returns flowOf(Result.success(25))

            viewModel.onUserAction(UserAction.Refresh)

            val content = viewModel.uiContent.first { it.items.isNotEmpty() }

            assertEquals(1, content.items.size)
            val (section, items) = content.items[0]
            assertEquals(Section.SECTION_1, section)
            assertEquals(1, items.size)
            assertEquals(SectionItem.ITEM_1, items[0].item)
            assertEquals(25, items[0].value)
            assertTrue("First item should be set as 'show == True'", items[0].show)
        }

    @Test
    fun `test uiContent sorts sections and items in order WHEN multiple items emitted`() = runTest {
        val reading1 = DataReadingModel(Section.SECTION_2, SectionItem.ITEM_2, showInput = true)
        val reading2 = DataReadingModel(Section.SECTION_1, SectionItem.ITEM_1, showInput = true)
        coEvery { getSections() } returns flowOf(Result.success(reading1), Result.success(reading2))
        coEvery { getInputs() } returns flowOf(Result.success(10), Result.success(20))

        viewModel.onUserAction(UserAction.Refresh)
        val content = viewModel.uiContent.first { it.items.size == 2 }

        assertEquals(2, content.items.size)
        assertEquals(Section.SECTION_1, content.items[0].first)
        assertEquals(Section.SECTION_2, content.items[1].first)
    }

    @Test
    fun `test uiErrorState emits error WHEN section is null`() = runTest(testDispatcher) {
        val invalidReading = DataReadingModel(section = null, item = null, showInput = false)
        coEvery { getSections() } returns flowOf(Result.success(invalidReading))
        coEvery { getInputs() } returns flowOf(Result.success(15))

        var errors = mutableListOf<UiErrorsModel?>()
        val job = launch(testDispatcher) {
            viewModel.uiErrorState.collect(errors::add)
        }
        viewModel.onUserAction(UserAction.Refresh)
        advanceUntilIdle()

        assertTrue(
            "UiErrorState should contain section error",
            viewModel.uiErrorState.value != null
        )
        job.cancel()
    }

    @Test
    fun `test uiErrorState emits error WHEN section case returns failure`() =
        runTest(testDispatcher) {
            coEvery { getSections() } returns flowOf(Result.failure(Exception("HTTP 500 Server Error")))
            coEvery { getInputs() } returns flowOf(Result.success(15))

            var errors = mutableListOf<UiErrorsModel?>()
            val job = launch(testDispatcher) {
                viewModel.uiErrorState.collect(errors::add)
            }
            viewModel.onUserAction(UserAction.Refresh)
            advanceUntilIdle()

            assertEquals("HTTP 500 Server Error", viewModel.uiErrorState.value?.errorMessage)
        job.cancel()
    }

    @Test
    fun `test onUserAction Refresh restarts fetching streams WHEN triggered`() = runTest {
        coEvery { getSections() } returns flowOf()
        coEvery { getInputs() } returns flowOf()

        viewModel.onUserAction(UserAction.Refresh)

        assertTrue(
            "UiContent items should be cleared before new fetch",
            viewModel.uiContent.value.items.isEmpty()
        )
    }
}
