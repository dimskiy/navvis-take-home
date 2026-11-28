package com.navvis.takehome.presentation.model

sealed class UserAction {
    data object Refresh : UserAction()
}