package com.buildkt.material3.showcase

import androidx.compose.runtime.Composable
import com.buildkt.material3.showcase.pane.ButtonShowcasePane
import com.buildkt.material3.showcase.pane.CardShowcasePane
import com.buildkt.material3.showcase.pane.FeedbackStatesShowcasePane
import com.buildkt.material3.showcase.pane.ListItemShowcasePane
import com.buildkt.material3.showcase.pane.ScreenScaffoldShowcasePane
import com.buildkt.material3.showcase.pane.ShowcaseHomePane
import com.buildkt.material3.showcase.pane.TextFieldShowcasePane
import com.buildkt.material3.showcase.pane.TypographyShowcasePane

/**
 * Shows [pane]. With [showBack], every pane but [ShowcasePane.Home] has a back button to it; a window that lists the
 * panes next to the current one doesn't need it.
 */
@Composable
fun ShowcaseContent(
    pane: ShowcasePane,
    onNavigate: (ShowcasePane) -> Unit,
    showBack: Boolean = true,
) {
    val onBackClicked: (() -> Unit)? = if (showBack) ({ onNavigate(ShowcasePane.Home) }) else null

    when (pane) {
        ShowcasePane.Home -> ShowcaseHomePane(onNavigateToScreen = onNavigate)
        ShowcasePane.Buttons -> ButtonShowcasePane(onBackClicked = onBackClicked)
        ShowcasePane.TextFields -> TextFieldShowcasePane(onBackClicked = onBackClicked)
        ShowcasePane.Cards -> CardShowcasePane(onBackClicked = onBackClicked)
        ShowcasePane.Typography -> TypographyShowcasePane(onBackClicked = onBackClicked)
        ShowcasePane.ListItems -> ListItemShowcasePane(onBackClicked = onBackClicked)
        ShowcasePane.FeedbackStates -> FeedbackStatesShowcasePane(onBackClicked = onBackClicked)
        ShowcasePane.ScreenScaffold -> ScreenScaffoldShowcasePane(onBackClicked = onBackClicked)
    }
}
