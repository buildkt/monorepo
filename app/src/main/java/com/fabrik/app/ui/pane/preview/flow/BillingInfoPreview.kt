package com.fabrik.app.ui.pane.preview.flow

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fabrik.app.R
import com.fabrik.design.theme.Theme
import com.fabrik.form.billinginfo.BillingInfoPane
import com.fabrik.form.billinginfo.BillingInfoUiState

@Composable
fun BillingInfoPreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.billing_info_preview_title),
        shortDescription = stringResource(R.string.billing_info_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier.fillMaxSize(),
    ) {
        Theme(colorScheme) {
            BillingInfoPane(
                state = BillingInfoUiState(),
                onIntent = { },
                onSaved = { },
            )
        }
    }
}