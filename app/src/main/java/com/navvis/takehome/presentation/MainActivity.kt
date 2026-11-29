package com.navvis.takehome.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.navvis.takehome.presentation.screens.MainScreen
import com.navvis.takehome.ui.theme.NavVisTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NavVisTheme {
                MainScreen()
            }
        }
    }
}