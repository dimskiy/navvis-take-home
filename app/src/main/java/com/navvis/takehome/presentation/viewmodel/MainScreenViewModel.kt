package com.navvis.takehome.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navvis.takehome.domain.GetInputsCase
import com.navvis.takehome.domain.GetNewIdCase
import com.navvis.takehome.domain.GetSectionsCase
import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.domain.model.DataReadingModel.ItemAndValue
import com.navvis.takehome.domain.model.DataReadingModel.Section
import com.navvis.takehome.presentation.di.PresentationModule
import com.navvis.takehome.presentation.model.UiContentModel
import com.navvis.takehome.presentation.model.UiErrorsModel
import com.navvis.takehome.presentation.model.UserAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val getSections: GetSectionsCase,
    private val getInputs: GetInputsCase,
    private val idGenerator: GetNewIdCase,
    @Named(PresentationModule.IO_DISPATCHER_KEY) private val ioDispatcher: CoroutineDispatcher,
    @Named(PresentationModule.OFFLOAD_DISPATCHER_KEY) private val offloadDispatcher: CoroutineDispatcher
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
                Timber.d("Section pair: ${readingModel.section} -> $itemAndValue}")
            }
        }

    private var fetchJob: Job = Job()
        set(value) {
            field.cancel()
            field = value
        }

    val isRefreshing: StateFlow<Boolean>
        field = MutableStateFlow(false)

    val uiContent: StateFlow<UiContentModel> = sections.map { sectionsMap ->
        sectionsMap.mapValues { (_, itemsList) ->
            itemsList.sortedWith(
                compareBy({ it.item.number }, { it.value })
            )
        }.toList().sortedBy { (section, _) -> section.number }
    }.map { items ->
        UiContentModel(items)
    }
        .flowOn(offloadDispatcher)
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiContentModel(emptyList())
        )

    init {
        fetchStreamData()
    }

    private fun fetchStreamData() {
        fetchJob = viewModelScope.launch {
            try {
                isRefreshing.update { true }
                supervisorScope {
                    withContext(ioDispatcher) {
                        launch {
                            getSections().collect { dataReading ->
                                sectionsReadingsChannel.send(dataReading)
                            }
                            Timber.d("NUMS -> exit")
                        }

                        launch {
                            getInputs().collect(inputsChannel::send)
                            Timber.d("SECS -> exit")
                        }
                    }
                }
            } finally {
                isRefreshing.update { false }
            }
        }
    }

    fun onUserAction(action: UserAction) {
        when (action) {
            is UserAction.Refresh -> fetchStreamData()
        }
    }
}