package com.navvis.takehome.presentation.model

import com.navvis.takehome.domain.model.DataReadingModel

sealed class UiStateModel {
    data class Ready(
        val items: List<Pair<DataReadingModel.Section, List<DataReadingModel.ItemAndValue>>>
    ) : UiStateModel() {}

    data object Loading : UiStateModel()
    data class Error(val errorMessage: String?) : UiStateModel()
    data object Empty : UiStateModel()
}