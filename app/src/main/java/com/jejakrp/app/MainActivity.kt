package com.jejakrp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jejakrp.app.navigation.JejakRpNavHost
import com.jejakrp.app.ui.theme.JejakRpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JejakRpTheme {
                JejakRpNavHost()
            }
        }
    }
}
