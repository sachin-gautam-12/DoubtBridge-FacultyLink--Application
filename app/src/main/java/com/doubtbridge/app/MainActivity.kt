package com.doubtbridge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.doubtbridge.app.navigation.AppNavGraph
import com.doubtbridge.app.ui.theme.DoubtBridgeAppBackground
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme

/**
 * Single-activity entry point. The persisted dark-theme flag drives the theme, so the
 * Settings toggle changes the whole app instantly.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as DoubtBridgeApplication).container

        setContent {
            val darkTheme by container.userPreferences.darkTheme.collectAsStateWithLifecycle()

            DoubtBridgeTheme(darkTheme = darkTheme) {
                DoubtBridgeAppBackground(darkTheme = darkTheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize().imePadding(),
                        color = Color.Transparent
                    ) {
                        AppNavGraph()
                    }
                }
            }
        }
    }
}
