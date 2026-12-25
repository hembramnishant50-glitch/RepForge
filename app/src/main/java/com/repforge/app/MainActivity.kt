package com.repforge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.repforge.app.ui.navigation.RepForgeAppRoot
import com.repforge.app.ui.state.RepForgeViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RepForgeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RepForgeAppRoot(viewModel = viewModel)
        }
    }
}
