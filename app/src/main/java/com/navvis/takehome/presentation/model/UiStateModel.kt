package com.navvis.takehome.presentation.model

import com.navvis.takehome.domain.model.DataReadingModel

data class UiStateModel(
    val items: List<Pair<DataReadingModel.Section, List<DataReadingModel.ItemAndValue>>>
)