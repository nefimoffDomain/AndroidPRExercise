package com.example.catfact

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.catfact.ui.CatFactScreen

// BAD: ViewModel is created manually here and passed down rather than using
// the standard viewModel() delegate inside the composable, meaning the same
// VM instance could get duplicated if the composable tree is re-entered.
// Actually here it's created correctly via viewModel() in the Composable, but
// the activity is also holding on to it unnecessarily via direct field reference.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CatFactScreen()
            }
        }
    }
}