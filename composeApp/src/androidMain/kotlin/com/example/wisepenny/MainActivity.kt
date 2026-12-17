package com.example.wisepenny

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wisepenny.App
import com.wisepenny.data.local.DatabaseDriverFactory
import com.wisepenny.di.initKoin
import org.koin.dsl.module

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // The app is always dark, so ask for light system icons explicitly: the
        // default follows the phone's theme and draws black icons in light mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        initKoin(
            module { single { DatabaseDriverFactory(applicationContext) } },
        )

        setContent {
            App()
        }
    }
}