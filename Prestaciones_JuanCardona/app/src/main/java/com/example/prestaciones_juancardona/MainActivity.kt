package com.example.prestaciones_juancardona

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.prestaciones_juancardona.ui.PrestacionesScreen
import com.example.prestaciones_juancardona.ui.theme.Prestaciones_JuanCardonaTheme
import com.example.prestaciones_juancardona.viewmodel.PrestacionesViewModel

class MainActivity : ComponentActivity() {
    private val prestacionesViewModel: PrestacionesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Prestaciones_JuanCardonaTheme {
                PrestacionesScreen(viewModel = prestacionesViewModel)
            }
        }
    }
}