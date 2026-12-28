package com.buildkt.material3.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A themed, opinionated wrapper around Material 3 [ModalBottomSheet].
 *
 * This component uses expressive shapes (20dp corner radius) for the bottom sheet container.
 *
 * @param onDismissRequest called when the user taps outside the bottom sheet to dismiss it.
 * @param modifier [Modifier] to be applied to the bottom sheet.
 * @param sheetState the state of the bottom sheet.
 * @param content the content of the bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        content = content
    )
}
