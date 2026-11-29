package com.navvis.takehome.presentation.model

import com.navvis.takehome.domain.model.DataReadingModel

data class UiContentModel(
    val items: List<Pair<DataReadingModel.Section, List<DataReadingModel.ItemAndValue>>>
)