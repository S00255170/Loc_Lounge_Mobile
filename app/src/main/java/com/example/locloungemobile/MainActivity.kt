package com.example.locloungemobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.locloungemobile.navigation.LocLoungeApp
import com.example.locloungemobile.ui.theme.LocLoungeMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocLoungeMobileTheme {
                LocLoungeApp()
            }
        }
    }
}
