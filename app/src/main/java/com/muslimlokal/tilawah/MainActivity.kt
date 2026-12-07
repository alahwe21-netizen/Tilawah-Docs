package com.muslimlokal.tilawah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.muslimlokal.tilawah.core.designsystem.theme.TilawahTheme
import com.muslimlokal.tilawah.presentation.navigation.TilawahNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TilawahTheme {
                TilawahNavHost()
            }
        }
    }
}
