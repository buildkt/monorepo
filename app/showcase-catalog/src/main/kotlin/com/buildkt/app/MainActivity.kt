package com.buildkt.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.app.ui.pane.preview.FlowPreviewRoute
import com.buildkt.app.ui.pane.preview.previewsScreen
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.feature.address.addressScreen
import com.buildkt.form.billinginfo.billingInfoFlow
import com.buildkt.form.card.ui.pane.cardForm
import com.buildkt.flow.account.accountFlow
import com.buildkt.form.account.defaults.defaultAccountConfiguration
import com.buildkt.feature.address.presentation.defaultAddressConfiguration
import com.buildkt.feature.billinginfo.defaultBillingInfoConfiguration
import com.buildkt.form.review.ReviewViewModel
import com.buildkt.form.review.reviewForm
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent { ExtendedMaterialTheme { MainScreen() } }
    }
}

@Composable
private fun MainScreen(modifier: Modifier = Modifier) {
    val insets = WindowInsets.systemBars.asPaddingValues()
    val navController = rememberNavController()
    val activity = LocalActivity.current as Activity

    NavHost(
        navController = navController,
        modifier = modifier.padding(insets),
        startDestination = FlowPreviewRoute
    ) {
        accountFlow(navController, configuration = defaultAccountConfiguration(activity))
        addressScreen(navController, configuration = defaultAddressConfiguration(activity))
        billingInfoFlow(navController, configuration = defaultBillingInfoConfiguration(activity))
        cardForm(navController)
        previewsScreen(navController)
        reviewForm(navController) { parentEntry -> hiltViewModel<ReviewViewModel>(parentEntry) }
    }
}