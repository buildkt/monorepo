package com.fabrik.playground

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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.fabrik.design.theme.BlueprintTheme
import com.fabrik.feature.auth.presentation.SignUpRoute
import com.fabrik.feature.auth.presentation.defaultSignUpConfiguration
import com.fabrik.feature.signup.signupPane
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent { BlueprintTheme { MainScreen() } }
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
        startDestination = SignUpRoute
    ) {
        signupPane(navController, configuration = defaultSignUpConfiguration())
    }
}
