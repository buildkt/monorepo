package com.buildkt.pricetrack.composition.presentation.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.pricetrack.composition.R
import com.buildkt.pricetrack.composition.presentation.content.MainTab

@Composable
fun BottomNavigationBar(
    selectedTab: MainTab,
    tabSelected: (MainTab) -> Unit,
    isUserAuthenticated: Boolean,
) {
    if (isUserAuthenticated) {
        BottomNavigationBar(
            navigationBarItem1 = {
                NavigationBarItem(
                    onClick = { tabSelected(MainTab.Products) },
                    label = stringResource(id = R.string.pricetrack_app_navigation_tab_products_label),
                    icon = Icons.Outlined.Home,
                    selected = selectedTab == MainTab.Products
                )
            },
            navigationBarItem2 = {
                NavigationBarItem(
                    onClick = { tabSelected(MainTab.Account) },
                    label = stringResource(id = R.string.pricetrack_app_navigation_tab_account_label),
                    icon = Icons.Outlined.Person,
                    selected = selectedTab == MainTab.Account
                )
            },
            navigationBarItem3 = {}
        )
    }
}
