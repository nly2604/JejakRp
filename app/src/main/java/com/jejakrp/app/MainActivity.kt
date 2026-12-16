package com.jejakrp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jejakrp.app.navigation.JejakRpNavHost
import com.jejakrp.app.ui.theme.JejakRpTheme
import com.jejakrp.app.ui.theme.UiStylePreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var uiStyle by remember { mutableStateOf(UiStylePreferences.load(this)) }
            JejakRpTheme(uiStyle = uiStyle) {
                JejakRpNavHost(
                    currentUiStyle = uiStyle,
                    onChangeUiStyle = { nextStyle ->
                        uiStyle = nextStyle
                        UiStylePreferences.save(this, nextStyle)
                    }
                )
            }
        }
    }
}
