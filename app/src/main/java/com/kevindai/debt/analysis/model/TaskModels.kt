package com.kevindai.debt.analysis.model

data class MonthYMT(
    val year: Int,
    val month: Int, // 1..12
) {
    override fun toString(): String = "%04d-%02d".format(year, month)
}

data class MonthRange(
    val start: MonthYMT,
    val end: MonthYMT,
)

enum class TaskStatus {
    QUEUED,
    RUNNING_COLLECTING,
    RUNNING_UPLOADING,
    COMPLETED,
    PROCESSING,
    FAILED,
    PAUSED,
    CANCELLED,
}

data class Task(
    val taskId: String,
    val range: MonthRange,
    val title: String,
    val status: TaskStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val progress: Progress = Progress(),
)

data class Progress(
    val currentMonthIndex: Int = 0, // 0-based
    val totalMonths: Int = 0,
    val currentBatchIndex: Int = 0,
    val totalBatchesForMonth: Int = 0,
)
