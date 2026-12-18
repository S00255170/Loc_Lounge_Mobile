package com.example.locloungemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locloungemobile.data.ClientProfile
import com.example.locloungemobile.navigation.LocLoungeApp
import com.example.locloungemobile.navigation.Routes
import com.example.locloungemobile.ui.AppViewModelProvider
import com.example.locloungemobile.ui.MainViewModel
import com.example.locloungemobile.ui.StartState
import com.example.locloungemobile.ui.theme.LocLoungeMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel(factory = AppViewModelProvider.Factory)
            val startState by mainViewModel.startState.collectAsStateWithLifecycle()
            val profile = (startState as? StartState.Ready)?.profile

            val darkTheme = when (profile?.themeMode) {
                ClientProfile.THEME_LIGHT -> false
                ClientProfile.THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }

            LocLoungeMobileTheme(darkTheme = darkTheme) {
                if (startState is StartState.Ready) {
                    // Welcome only shows on first launch, before a profile exists
                    val start = remember { if (profile == null) Routes.WELCOME else Routes.SERVICES }
                    LocLoungeApp(startDestination = start)
                } else {
                    Surface(Modifier.fillMaxSize()) {}
                }
            }
        }
    }
}
