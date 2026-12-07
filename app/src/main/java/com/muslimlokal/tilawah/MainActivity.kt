package com.muslimlokal.tilawah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppPlaceholder()
        }
    }
}

/**
 * Konten sementara sebelum design system (task 1.5) dan navigasi (task 1.6) tersedia.
 */
@Composable
private fun AppPlaceholder() {
    Text(text = stringResource(R.string.app_name))
}
