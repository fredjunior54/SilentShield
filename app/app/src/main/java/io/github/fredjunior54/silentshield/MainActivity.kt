package io.github.fredjunior54.silentshield

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.fredjunior54.silentshield.screening.BlockingPreferences
import io.github.fredjunior54.silentshield.ui.ScreeningControls
import io.github.fredjunior54.silentshield.ui.theme.SilentShieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val preferences = BlockingPreferences(this)
        setContent { SilentShieldTheme { ScreeningControls(preferences) } }
    }
}
