package com.buildkt.fieldservice.feature.jobs

import androidx.compose.runtime.Immutable
import com.buildkt.fieldservice.domain.AppError
import com.buildkt.fieldservice.domain.Job
import com.buildkt.fieldservice.domain.JobStatus
import com.buildkt.fieldservice.domain.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Immutable
data class JobsListUiState(
    val jobs: Flow<List<JobUiState>> = emptyFlow(),
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val userRole: UserRole? = null,
    val searchQuery: String = "",
    val filterStatus: JobStatus? = null
)

@Immutable
data class JobUiState(
    val id: String,
    val title: String,
    val status: JobStatus,
    val scheduledTime: String?,
    val clientName: String?, // We might need to fetch this or include in Job model
    val address: String?
) {
    companion object {
        private val formatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm")
            .withZone(ZoneId.systemDefault())

        operator fun invoke(job: Job) = JobUiState(
            id = job.id,
            title = job.title,
            status = job.status,
            scheduledTime = job.scheduledAt?.let { formatter.format(it) },
            clientName = null, // Placeholder, usually joined in DAO
            address = null // Placeholder
        )
    }
}
