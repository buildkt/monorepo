package com.buildkt.delivery

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.material3.ExtendedMaterialTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent { ExtendedMaterialTheme { MainContent() } }
    }
}

@Composable
private fun MainContent(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val activity = LocalActivity.current as Activity

    NavHost(
        navController = navController,
        startDestination = DeliveryAppRoute,
        builder = { deliveryAppNavigation(activity, navController) },
        modifier = modifier
    )
}
