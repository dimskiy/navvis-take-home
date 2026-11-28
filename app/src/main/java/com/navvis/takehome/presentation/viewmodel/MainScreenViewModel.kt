package com.navvis.takehome.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.navvis.takehome.presentation.model.UiStateModel
import com.navvis.takehome.presentation.model.UserAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(

) : ViewModel() {
    private val uiState_ = MutableStateFlow<UiStateModel>(UiStateModel.Empty)
    val uiState: StateFlow<UiStateModel> = uiState_

    fun onUserAction(action: UserAction) {

    }
}