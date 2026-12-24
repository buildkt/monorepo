package com.buildkt.material3.showcase.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.showcase.ShowcaseContent
import com.buildkt.material3.showcase.ShowcasePane

class ShowcaseActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExtendedMaterialTheme {
                var currentScreen by remember { mutableStateOf(ShowcasePane.Home) }

                if (currentScreen != ShowcasePane.Home) {
                    BackHandler { currentScreen = ShowcasePane.Home }
                }

                ShowcaseContent(pane = currentScreen, onNavigate = { currentScreen = it })
            }
        }
    }
}
