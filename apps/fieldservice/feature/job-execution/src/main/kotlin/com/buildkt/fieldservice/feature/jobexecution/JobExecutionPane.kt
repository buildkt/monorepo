package com.buildkt.fieldservice.feature.jobexecution

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.SavedStateHandle
import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.ChecklistItem
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

@Composable
@MviScreen(uiState = JobExecutionUiState::class, intent = JobExecutionIntent::class)
fun JobExecutionPane(
    state: JobExecutionUiState,
    onIntent: (JobExecutionIntent) -> Unit,
    savedStateHandle: SavedStateHandle,
    @NavArgument jobId: String,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(key1 = jobId) {
        onIntent(JobExecutionIntent.LoadJob(jobId))
    }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(R.string.fieldservice_job_execution_screen_title),
        isLoading = state.isLoading,
        onBackClicked = { /* Handled in navigation */ },
        bottomBar = {
            ExecutionActions(
                canComplete = state.canComplete,
                isSaving = state.isSaving,
                onSaveDraft = { onIntent(JobExecutionIntent.SaveDraft) },
                onComplete = { onIntent(JobExecutionIntent.CompleteJob) }
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
        ) {
            item {
                Text(
                    text = stringResource(R.string.fieldservice_job_execution_checklist_header),
                    style = TextStyle.Title
                )
            }

            items(state.checklist) { item ->
                ChecklistItemRow(
                    item = item,
                    onToggle = { onIntent(JobExecutionIntent.ToggleChecklistItem(item.id)) }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.fieldservice_job_execution_notes_label),
                    style = TextStyle.Title,
                    modifier = Modifier.padding(top = MaterialTheme.spacers.small)
                )
                TextField(
                    value = state.notes,
                    onValueChange = { onIntent(JobExecutionIntent.UpdateNotes(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving,
                    singleLine = false,
                    minLines = 3
                )
            }
        }
    }
}

@Composable
private fun ChecklistItemRow(
    item: ChecklistItem,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
        ) {
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggle() }
            )
            Text(
                text = item.description,
                style = TextStyle.Body
            )
        }
    }
}

@Composable
private fun ExecutionActions(
    canComplete: Boolean,
    isSaving: Boolean,
    onSaveDraft: () -> Unit,
    onComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
    ) {
        Button(
            text = stringResource(R.string.fieldservice_job_execution_save_draft_action),
            onClick = onSaveDraft,
            modifier = Modifier.fillMaxWidth(),
            isLoading = isSaving && !canComplete, // Rough approximation
            enabled = !isSaving
        )
        Button(
            text = stringResource(R.string.fieldservice_job_execution_complete_action),
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth(),
            isLoading = isSaving && canComplete,
            enabled = canComplete && !isSaving
        )
    }
}

@PreviewLightDark
@Composable
private fun JobExecutionPanePreview() {
    ExtendedMaterialTheme {
        JobExecutionPane(
            state = JobExecutionUiState(
                checklist = listOf(
                    ChecklistItem("1", "Check power supply", true, com.buildkt.fieldservice.domain.ItemType.BOOLEAN),
                    ChecklistItem("2", "Test connectivity", false, com.buildkt.fieldservice.domain.ItemType.BOOLEAN)
                ),
                notes = "Initial findings look good."
            ),
            onIntent = {},
            savedStateHandle = SavedStateHandle(),
            jobId = "1"
        )
    }
}
