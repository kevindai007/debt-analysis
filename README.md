# Debt Analysis (Android)

Target: implement SMS collection by user-selected month range and upload to a backend, running reliably in background, with task lifecycle UI for history and details.

## Product Goals
- Month-range selection: user selects a start month and end month (inclusive) as Year-Month.
- Default SMS app gate: require the app to be the system default SMS app before collection; otherwise guide user to set it via RoleManager.
- Background execution: collection and upload continue in background after leaving the screen, via WorkManager.
- Task model: each user-triggered collection/upload creates a Task with a unique taskId (from backend) and the chosen month range.
- Task list: show taskId, month range, human-readable title, status, created time, last updated time.
- Task detail: show task info, progress (by month/batch), and actions per status (pause/cancel, retry, refresh, view results).
- Backend state: after upload completion, periodically poll backend for analysis readiness and surface a “View analysis” action when ready.

## Android-Side Interaction Flow

### Data Collection Page
- MonthRangePicker: two dropdowns (start month, end month) with validation end >= start.
- Permission status: live indicator of whether app is default SMS app; show “Set as default SMS app” button if not.
- Actions: “Start Collect & Upload” (enabled only when valid and default), optional alt label “Create Task, upload in background”.
- On start: validate default-SMS status and network; enqueue a WorkManager job; toast that it runs in background; close the page.

### Task List Page
- Items show: taskId, month range, title, status, createdAt, updatedAt. Statuses: QUEUED/RUNNING, COMPLETED, PROCESSING, FAILED, PAUSED/CANCELLED.
- Tap to open Task Detail.

### Task Detail Page
- Sections: task info, progress (Collect → Upload → Verify → Done), contextual actions.
- Actions: RUNNING → Pause/Cancel; FAILED → Retry remaining/Restart; COMPLETED/PROCESSING → Refresh/See analysis.
- Analysis readiness: when COMPLETED locally, periodically query backend; when ready, show “View analysis” (display only).

### Permission Guide
- If not default SMS app: explain why and provide a button to request RoleManager ROLE_SMS.

## Background Task Pipeline (WorkManager)
1) Slice months in the selected range.
2) For each month, query SMS via ContentResolver (`content://sms`) with date ∈ [monthStart, monthEnd), types both inbox/outbox.
3) Batch packaging: split into memory-friendly batches (e.g., 1000 per batch), serialize and compress (placeholder gzip step for now).
4) Upload batches sequentially; persist last successful batch index for resume.
5) Month completion marker: after a month’s batches succeed, notify backend for that month (logical marker only).
6) Task completion marker: after all months succeed, notify backend for the task; set local status COMPLETED.

State machine (local):
- QUEUED → RUNNING_COLLECTING → RUNNING_UPLOADING → COMPLETED
- Error: any failure → FAILED (actions: resume remaining or restart)
- User: pause → PAUSED; cancel → CANCELLED

## Notes & Constraints
- ROLE_SMS requirement: Becoming the default SMS app requires additional platform components (SMS/MMS receive, provider, etc.). This starter implements the UI flow and RoleManager request, but will not be granted ROLE_SMS until those components are implemented. For development, you can toggle a “dev override” in code to bypass this gate. Reading SMS generally requires `READ_SMS`; production policies may be stricter.
- Backend API: request/response formats are not defined here; a `BackendService` interface is provided as a seam to integrate with your backend.
- Privacy/Security: hooks exist to add redaction/encryption before upload; disabled by default.

## Build & Run
- Requires Android Studio Hedgehog or newer, JDK 11+, Gradle per wrapper.
- First build needs network access to resolve dependencies.

## Next Steps
- Integrate real backend endpoints in `BackendService`.
- Add notifications for foreground work and user-visible progress.
- Add Room or other persistence if scaling beyond the current lightweight repository.
- Implement full default-SMS role components if strictly required.

