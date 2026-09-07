package com.buildkt.fieldservice.feature.jobs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import kotlinx.coroutines.flow.flowOf

@Composable
@MviScreen(uiState = JobsListUiState::class, intent = JobsListIntent::class)
fun JobsListPane(
    state: JobsListUiState,
    onIntent: (JobsListIntent) -> Unit,
    savedStateHandle: SavedStateHandle,
    modifier: Modifier = Modifier
) {
    val jobs by state.jobs.collectAsStateWithLifecycle(initialValue = emptyList())

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(R.string.fieldservice_jobs_list_screen_title),
        isLoading = state.isLoading,
        actions = {
            IconButton(onClick = { onIntent(JobsListIntent.Refresh) }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.fieldservice_jobs_list_refresh_content_description)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Search Bar Placeholder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacers.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Text(
                    text = if (state.searchQuery.isEmpty()) {
                        stringResource(R.string.fieldservice_jobs_list_search_placeholder)
                    } else {
                        state.searchQuery
                    },
                    modifier = Modifier.padding(start = MaterialTheme.spacers.small),
                    style = TextStyle.BodySubtle
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
            ) {
                items(jobs) { job ->
                    JobCard(
                        job = job,
                        onClick = { onIntent(JobsListIntent.JobSelected(job.id)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun JobCard(
    job: JobUiState,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.title,
                    style = TextStyle.Title
                )
                StatusBadge(status = job.status)
            }

            if (job.scheduledTime != null) {
                Text(
                    text = job.scheduledTime,
                    style = TextStyle.BodySubtle
                )
            }

            if (job.address != null) {
                Text(
                    text = job.address,
                    style = TextStyle.Label
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(status: JobStatus) {
    val color = when (status) {
        JobStatus.SCHEDULED -> MaterialTheme.colorScheme.secondaryContainer
        JobStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primaryContainer
        JobStatus.DRAFT -> MaterialTheme.colorScheme.tertiaryContainer
        JobStatus.COMPLETED -> MaterialTheme.colorScheme.surfaceVariant
        JobStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer
    }

    val textColor = when (status) {
        JobStatus.SCHEDULED -> MaterialTheme.colorScheme.onSecondaryContainer
        JobStatus.IN_PROGRESS -> MaterialTheme.colorScheme.onPrimaryContainer
        JobStatus.DRAFT -> MaterialTheme.colorScheme.onTertiaryContainer
        JobStatus.COMPLETED -> MaterialTheme.colorScheme.onSurfaceVariant
        JobStatus.CANCELLED -> MaterialTheme.colorScheme.onErrorContainer
    }

    val statusText = when (status) {
        JobStatus.SCHEDULED -> stringResource(R.string.fieldservice_jobs_list_status_scheduled)
        JobStatus.IN_PROGRESS -> stringResource(R.string.fieldservice_jobs_list_status_in_progress)
        JobStatus.DRAFT -> stringResource(R.string.fieldservice_jobs_list_status_draft)
        JobStatus.COMPLETED -> stringResource(R.string.fieldservice_jobs_list_status_completed)
        JobStatus.CANCELLED -> stringResource(R.string.fieldservice_jobs_list_status_cancelled)
    }

    androidx.compose.material3.Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = statusText,
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacers.small,
                vertical = MaterialTheme.spacers.extraSmall
            ),
            style = TextStyle.Label,
            color = textColor
        )
    }
}

@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> stringResource(R.string.fieldservice_jobs_list_error_network)
    is AppError.Data.Local -> stringResource(R.string.fieldservice_jobs_list_error_local)
    is AppError.ValidationError -> stringResource(R.string.fieldservice_jobs_list_error_validation)
    is AppError.Unknown -> stringResource(R.string.fieldservice_jobs_list_error_unknown)
}

@PreviewLightDark
@Composable
private fun JobsListPanePreview() {
    ExtendedMaterialTheme {
        JobsListPane(
            state = JobsListUiState(
                jobs = flowOf(
                    listOf(
                        JobUiState(
                            id = "1",
                            title = "Repair AC",
                            status = JobStatus.SCHEDULED,
                            scheduledTime = "Oct 10, 10:00",
                            clientName = "John Doe",
                            address = "123 Main St"
                        ),
                        JobUiState(
                            id = "2",
                            title = "Check Wiring",
                            status = JobStatus.IN_PROGRESS,
                            scheduledTime = "Oct 10, 14:00",
                            clientName = "Jane Smith",
                            address = "456 Oak Ave"
                        )
                    )
                )
            ),
            onIntent = {},
            savedStateHandle = SavedStateHandle()
        )
    }
}

@PreviewLightDark
@Composable
private fun JobsListPaneLoadingPreview() {
    ExtendedMaterialTheme {
        JobsListPane(
            state = JobsListUiState(isLoading = true),
            onIntent = {},
            savedStateHandle = SavedStateHandle()
        )
    }
}

@PreviewLightDark
@Composable
private fun JobsListPaneErrorPreview() {
    ExtendedMaterialTheme {
        JobsListPane(
            state = JobsListUiState(error = AppError.Data.Network(AppError.Data.NetworkType.NO_INTERNET)),
            onIntent = {},
            savedStateHandle = SavedStateHandle()
        )
    }
}
