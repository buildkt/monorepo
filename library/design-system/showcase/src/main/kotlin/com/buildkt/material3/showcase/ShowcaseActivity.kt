package com.buildkt.material3.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.showcase.pane.ButtonShowcasePane
import com.buildkt.material3.showcase.pane.CardShowcasePane
import com.buildkt.material3.showcase.pane.FeedbackStatesShowcasePane
import com.buildkt.material3.showcase.pane.ListItemShowcasePane
import com.buildkt.material3.showcase.pane.ScreenScaffoldShowcasePane
import com.buildkt.material3.showcase.pane.ShowcaseHomePane
import com.buildkt.material3.showcase.pane.TextFieldShowcasePane
import com.buildkt.material3.showcase.pane.TypographyShowcasePane

class ShowcaseActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExtendedMaterialTheme {
                var currentScreen by remember { mutableStateOf(ShowcasePane.Home) }

                if (currentScreen != ShowcasePane.Home) {
                    BackHandler { currentScreen = ShowcasePane.Home }
                }

                when (currentScreen) {
                    ShowcasePane.Home -> ShowcaseHomePane(
                        onNavigateToScreen = { currentScreen = it }
                    )
                    ShowcasePane.Buttons -> ButtonShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                    ShowcasePane.TextFields -> TextFieldShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                    ShowcasePane.Cards -> CardShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                    ShowcasePane.Typography -> TypographyShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                    ShowcasePane.ListItems -> ListItemShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                    ShowcasePane.FeedbackStates -> FeedbackStatesShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                    ShowcasePane.ScreenScaffold -> ScreenScaffoldShowcasePane(
                        onBackClicked = { currentScreen = ShowcasePane.Home }
                    )
                }
            }
        }
    }
}
