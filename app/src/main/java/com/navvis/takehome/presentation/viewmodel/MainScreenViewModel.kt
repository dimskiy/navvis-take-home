package com.navvis.takehome.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.navvis.takehome.domain.model.DataReadingModel
import com.navvis.takehome.domain.model.DataReadingModel.*
import com.navvis.takehome.domain.model.StreamingModel
import com.navvis.takehome.presentation.model.UiErrorsModel
import com.navvis.takehome.presentation.model.UiStateModel
import com.navvis.takehome.presentation.model.UserAction
import com.navvis.takehome.repository.DataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.internal.ChannelFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.apply
import kotlin.plus

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val repository: DataRepository
) : ViewModel() {
    private val numbersChannel = Channel<Int?>(capacity = Channel.UNLIMITED)
    private val inputsChannel = Channel<Int?>(capacity = Channel.UNLIMITED)

    private val uiErrorsState_ = MutableStateFlow<List<UiErrorsModel>>(emptyList())
    val uiErrorsState: StateFlow<List<UiErrorsModel>> = uiErrorsState_

    private val sections: Flow<MutableMap<Section, List<ItemAndValue>>> = numbersChannel
        .receiveAsFlow()
        .zip(inputsChannel.receiveAsFlow()) { number, input -> number to input }
        .map { (number, input) ->
            if (number == null) uiErrorsState_.update {
                it.plus(UiErrorsModel("[NULL] number with [$input] input"))
            }
            val section = getSection(number!!)
            if (section == null) uiErrorsState_.update {
                it.plus(
                    UiErrorsModel(
                        "Section index wrong in [$number] number with [$input] input"
                    )
                )
            }
            section to getItemWithValue(number, input)
        }
        .filter { (section, _) -> section != null }
        .scan(mutableMapOf()) { map, (section, itemAndValue) ->
            map.apply {
                // '!!' is safe here cose we filtered out NULLs on the previous step
                this[section!!] = this[section].orEmpty().plus(itemAndValue)
            }
        }

    val uiState: StateFlow<UiStateModel> = sections.map { sectionsMap ->
        sectionsMap.mapValues { (_, itemsList) ->
            itemsList.sortedWith(
                compareBy(
                    { it.item.number },
                    { it.value }
                )
            )
        }.toList().sortedBy { (section, _) -> section.number }
    }.map { sectionsSorted ->
        UiStateModel(sectionsSorted)
    }.stateIn(
        viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UiStateModel(emptyList())
    )

    private var fetchJob: Job = Job()
        set(value) {
            field.cancel()
            field = value
        }

    private fun getSection(number: Int): Section? {
        val sectionIndex = number and 0b11

        return sectionIndex.takeIf {
            it < Section.entries.size
        }?.let { Section.entries[it] }
    }

    private fun getItemWithValue(number: Int, value: Int?): ItemAndValue {

    }

    private fun fetchStreamData() {
        fetchJob = viewModelScope.launch {
            repository.observeData().collect { batch ->
                when (batch) {
                    is StreamingModel.Numbers -> batch.numbers.forEach {
                        numbersChannel.send(it)
                    }

                    is StreamingModel.Inputs -> batch.inputs.forEach {
                        numbersChannel.send(it)
                    }
                }
            }
        }
    }

    fun onUserAction(action: UserAction) {
        when (action) {
            is UserAction.Refresh -> fetchStreamData()
        }
    }
}