package com.buildkt.habittrack.composition.presentation.content

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Today
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.buildkt.habittrack.composition.R
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.NavigationBarItem

/** The app's three tabs. */
@Composable
internal fun MainBottomBar(selectedTab: MainTab, onTabSelected: (MainTab) -> Unit, modifier: Modifier = Modifier) {
    BottomNavigationBar(
        navigationBarItem1 = {
            NavigationBarItem(
                onClick = { onTabSelected(MainTab.TODAY) },
                label = stringResource(id = R.string.habittrack_app_navigation_tab_today_label),
                icon = Icons.Outlined.Today,
                selected = selectedTab == MainTab.TODAY,
            )
        },
        navigationBarItem2 = {
            NavigationBarItem(
                onClick = { onTabSelected(MainTab.PROGRESS) },
                label = stringResource(id = R.string.habittrack_app_navigation_tab_progress_label),
                icon = Icons.Outlined.BarChart,
                selected = selectedTab == MainTab.PROGRESS,
            )
        },
        navigationBarItem3 = {
            NavigationBarItem(
                onClick = { onTabSelected(MainTab.HABITS) },
                label = stringResource(id = R.string.habittrack_app_navigation_tab_habits_label),
                icon = Icons.Outlined.Checklist,
                selected = selectedTab == MainTab.HABITS,
            )
        },
        modifier = modifier,
    )
}
