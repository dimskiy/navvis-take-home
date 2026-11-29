package com.navvis.takehome.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navvis.takehome.domain.GetInputsCase
import com.navvis.takehome.domain.GetNewIdCase
import com.navvis.takehome.domain.GetSectionsCase
import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.domain.model.DataReadingModel.ItemAndValue
import com.navvis.takehome.domain.model.DataReadingModel.Section
import com.navvis.takehome.presentation.model.UiErrorsModel
import com.navvis.takehome.presentation.model.UiStateModel
import com.navvis.takehome.presentation.model.UserAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val getSections: GetSectionsCase,
    private val getInputs: GetInputsCase,
    private val idGenerator: GetNewIdCase
) : ViewModel() {
    private val sectionsReadingsChannel = Channel<DataReadingModel?>(capacity = Channel.UNLIMITED)
    private val inputsChannel = Channel<Int?>(capacity = Channel.UNLIMITED)

    val uiErrorState: Flow<UiErrorsModel>
        field = MutableSharedFlow<UiErrorsModel>()

    private val sections: Flow<MutableMap<Section, List<ItemAndValue>>> =
        sectionsReadingsChannel.receiveAsFlow().zip(
            inputsChannel.receiveAsFlow()
        ) { readingModel, input ->
            readingModel to input
        }.mapNotNull { (readingModel, input) ->
            if (readingModel?.section == null) {
                uiErrorState.emit(UiErrorsModel("[NULL] section with [$input] input"))
                null
            } else if (readingModel.item == null) {
                uiErrorState.emit(UiErrorsModel("[NULL] section item in reading model [$readingModel]"))
                null
            } else {
                readingModel to input
            }
            // Below all individual emissions got accumulated and assigned to fixed sections set
        }.scan(mutableMapOf()) { map, (readingModel, input) ->
            // '!!' is safe here cose we filtered out NULLs in the previous step
            map.apply {
                val itemAndValue = ItemAndValue(
                    id = idGenerator(),
                    item = readingModel.item!!,
                    value = input,
                    show = readingModel.showInput
                )
                this[readingModel.section!!] =
                    this[readingModel.section].orEmpty().plus(itemAndValue)
            }
        }

    private var fetchJob: Job = Job()
        set(value) {
            field.cancel()
            field = value
        }

    val uiState: StateFlow<UiStateModel> = sections.map { sectionsMap ->
        sectionsMap.mapValues { (_, itemsList) ->
            itemsList.sortedWith(
                compareBy({ it.item.number }, { it.value })
            )
        }.toList().sortedBy { (section, _) -> section.number }
    }.map {
        UiStateModel(it)
    }.stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UiStateModel(emptyList())
    )

    init {
        fetchStreamData()
    }

    private fun fetchStreamData() {
        fetchJob = viewModelScope.launch {
            launch {
                getSections().collect { dataReading ->
                    sectionsReadingsChannel.send(dataReading)
                }
            }

            launch {
                getInputs().collect(inputsChannel::send)
            }
        }
    }

    fun onUserAction(action: UserAction) {
        when (action) {
            is UserAction.Refresh -> fetchStreamData()
        }
    }
}