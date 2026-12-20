package com.snapbite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.snapbite.app.ui.SnapBiteApp
import com.snapbite.app.ui.theme.SnapBiteTheme
import com.snapbite.app.viewmodel.SnapBiteViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: SnapBiteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnapBiteTheme {
                SnapBiteApp(viewModel = viewModel)
            }
        }
    }
}
