# Product Specification: Field Service App

**Status:** Draft
**Target:** `apps/field-service`
**Author / Date:** AI Assistant, 2026-09-04

---

## 🎯 Executive Summary
The Field Service App is a comprehensive mobile solution designed for field technicians to efficiently manage their daily tasks.
The app enables technicians to view assigned jobs, navigate to client locations, perform on-site inspections using checklists,
capture photo evidence, and record notes—all while maintaining full functionality in offline environments.
The core value is to streamline the field workflow, reduce paperwork, and ensure high-quality data collection for both the technician and the back-office.

## 🏗️ Architecture & Scope
- **App/Feature Type:** Full App
- **Module Structure:**
  - `:app`: Main entry point, Hilt wiring, and navigation (Bottom Bar structure).
  - `:domain`: Pure Kotlin business logic, `Job`, `Client`, `Location` entities.
  - `:data`: Room database implementation, Supabase integration (Auth, DB, Storage), Repository, and Synchronization logic.
  - `:feature:jobs`: List of assigned jobs and filtering.
  - `:feature:job-execution`: Active job workflow (Timer, Checklist, Media).
  - `:feature:clients`: Directory of clients and service locations.
  - `:feature:history`: Completed work records.
  - `:feature:admin-dashboard`: Scheduling and assignment interface for coordinators.
- **Offline Strategy:** Offline-first (Room) with Background Sync (WorkManager) and Supabase Realtime/Storage.
- **Authentication:** Supabase Auth (Technician & Admin login).

---

## 👤 User Experience
### Actors
- **Primary:** Field Technician (performs work, updates status, collects data).
- **Secondary:** Service Coordinator/Admin (assigns jobs, reviews history, manages clients and locations).

### User Flows & Stories
1. **Manage Daily Agenda:** Technician logs in → Views prioritized list of "Today's Jobs" → Taps a job to see location and client details.
2. **Execute Work Order:** Technician starts a job → App tracks duration → Completes checklist items (supporting draft saves) → Attaches photos of the completed work.
3. **Admin Scheduling:** Coordinator logs in → Views technician availability → Assigns a new job to a technician → Pushes notification to the technician's device.
4. **Handle Connectivity Gaps:** Technician enters a basement with no signal → Continues to fill out notes and take photos → App automatically syncs all changes to Supabase when signal is restored.
4. **Review History:** Technician looks up a previously completed job at the same location to see past notes.

### Navigation (Bottom Bar)
The app will use a `NavigationBar` to provide quick access to main sections based on the user's role:

- **Technician View:**
  - `Jobs`: Active and upcoming assignments.
  - `Clients`: Client directory and location maps.
  - `History`: Records of completed jobs.
  - `Profile`: User settings and sync status.

- **Admin/Coordinator View:**
  - `Dashboard`: Scheduling and tech availability.
  - `All Jobs`: Overview of all service status.
  - `Clients`: Management of clients and service locations.
  - `Profile`: Admin settings.

### Screens (MVI Panes)
| Screen Name | Route | Purpose | Key UI Components | Primary Intents |
|-------------|-------|---------|-------------------|-----------------|
| `JobsListPane` | `jobs` | Overview of assignments | Filter chips, Job Cards | `SelectJob`, `Refresh` |
| `JobDetailPane` | `job/{id}` | Summary and Actions | Action buttons (Start/Pause), Location link | `StartJob`, `NavigateTo` |
| `JobExecutionPane` | `job/{id}/execute` | Active workflow | Checklist items, Camera FAB, Notes Field | `SaveDraft`, `CompleteTask`, `AddPhoto` |
| `AdminDashboardPane` | `admin` | Scheduling & Assignments | Tech calendar, Pending jobs list | `AssignJob`, `CreateClient` |
| `ClientHistoryPane` | `client/{id}/history` | Past performance | Timeline view, Job summaries | `ViewPastJob` |

---

## 📊 Data & Domain Logic
### Domain Models
```kotlin
data class Job(
    val id: String,
    val title: String,
    val status: JobStatus,
    val clientId: String,
    val locationId: String,
    val scheduledTime: Instant,
    val checklist: List<ChecklistItem>,
    val photos: List<Photo>,
    val notes: String?
)

enum class JobStatus {
    SCHEDULED, IN_PROGRESS, DRAFT, COMPLETED, CANCELLED
}

data class Photo(
    val id: String,
    val localUri: String,
    val remoteUrl: String?,
    val thumbnailRemoteUrl: String?,
    val isFullResUploaded: Boolean
)
```

data class ChecklistItem(
    val id: String,
    val description: String,
    val isCompleted: Boolean,
    val type: ItemType // e.g., BOOLEAN, TEXT, PHOTO
)
```

### Repository Operations
- `observeAssignedJobs(technicianId: String): Flow<List<Job>>`
- `updateJobStatus(jobId: String, status: JobStatus): Result<Unit>`
- `saveJobExecution(jobId: String, checklist: List<ChecklistItem>, notes: String, photos: List<Photo>): Result<Unit>`
- `syncPendingChanges(): Result<SyncReport>`

### Error Handling Strategy
- Use `AppError` (e.g., `AppError.Network`, `AppError.Database`, `AppError.Validation`).
- Offline-first ensures most operations succeed locally. Conflict resolution logic in Data layer.

---

## ✅ Acceptance Criteria
- [ ] App launches and displays a list of jobs even with no internet.
- [ ] Technician can start/stop a timer for a job.
- [ ] Checklist progress is persisted immediately (Draft support).
- [ ] Photos are converted to **WEBP** and uploaded as **Thumbnails** first.
- [ ] Full-resolution photos are uploaded only when **Wi-Fi** is available.
- [ ] Bottom Bar navigation changes dynamically based on user role.
- [ ] UI follows Material 3 Expressive guidelines.

---

## 🚫 Non-Goals & Out of Scope
- Complex route optimization (Google Maps external navigation only).
- Inventory/Stock management (Next phase).

---

## ❓ Open Questions
- > [!IMPORTANT]
  > **Photo Resolution Decision:**
  > - All photos captured are converted to **WEBP** for compression.
  > - Upon capture, a **Thumbnail** is generated and uploaded immediately (even on mobile data).
  > - The **Full-resolution** image is queued and uploaded only when the device is on **Wi-Fi** to save costs and bandwidth.

## 🛠️ Supabase Setup Guide
To integrate with the app, the Supabase project needs:

### 1. Database Schema
Create tables for `profiles`, `clients`, `locations`, `jobs`, `checklist_items`, and `photos`.
- Enable **Row Level Security (RLS)**.
- Technicians should only `SELECT/UPDATE` jobs assigned to them.
- Admins should have `ALL` permissions.

### 2. Storage Buckets
- Create a `job-photos` bucket.
- Set policy to allow authenticated users to upload to folders named by `job_id`.

### 3. Edge Functions (Optional)
- A function to trigger push notifications (FCM) when a job is assigned by an admin.
