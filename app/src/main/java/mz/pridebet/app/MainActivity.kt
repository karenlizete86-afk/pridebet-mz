package mz.pridebet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import mz.pridebet.app.data.AppViewModel
import mz.pridebet.app.data.AppViewModelFactory
import mz.pridebet.app.ui.PrideBetApp
import mz.pridebet.app.ui.theme.BlackBg
import mz.pridebet.app.ui.theme.PrideBetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            PrideBetTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = BlackBg) {
                    val vm: AppViewModel = viewModel(factory = AppViewModelFactory(applicationContext))
                    PrideBetApp(viewModel = vm)
                }
            }
        }
    }
}
