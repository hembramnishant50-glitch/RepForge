package com.repforge.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.repforge.app.ui.navigation.RepForgeAppRoot
import com.repforge.app.ui.state.RepForgeViewModel
import com.repforge.app.widget.RepForgeWidgetProvider

class MainActivity : ComponentActivity() {

    private val viewModel: RepForgeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleLaunchIntent(intent)
        setContent {
            RepForgeAppRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        val action = intent?.getStringExtra(RepForgeWidgetProvider.EXTRA_LAUNCH_ACTION) ?: return
        viewModel.queueLaunchAction(action)
    }
}
