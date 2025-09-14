package com.kevindai.debt.analysis.worker

import android.content.Context
import android.database.Cursor
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kevindai.debt.analysis.data.ServiceLocator
import com.kevindai.debt.analysis.model.MonthYMT
import com.kevindai.debt.analysis.model.TaskStatus
import com.kevindai.debt.analysis.util.SmsCols
import com.kevindai.debt.analysis.util.monthEndExclusiveMillis
import com.kevindai.debt.analysis.util.monthStartMillis
import kotlinx.coroutines.delay

class SmsCollectUploadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = ServiceLocator.taskRepository(applicationContext)
        val taskId = inputData.getString(KEY_TASK_ID) ?: return Result.failure()
        val start = inputData.getString(KEY_START)?.let { parseYm(it) }
        val end = inputData.getString(KEY_END)?.let { parseYm(it) }
        if (start == null || end == null) return Result.failure()

        val task = repo.get(taskId) ?: return Result.failure()
        repo.setStatus(taskId, TaskStatus.RUNNING_COLLECTING)

        val months = monthsBetweenInclusive(start, end)
        var currentMonthIndex = 0
        months.forEachIndexed { index, ym ->
            currentMonthIndex = index
            repo.update(task.copy(
                status = TaskStatus.RUNNING_COLLECTING,
                progress = task.progress.copy(
                    currentMonthIndex = index,
                    totalMonths = months.size,
                    currentBatchIndex = 0,
                    totalBatchesForMonth = 0
                )
            ))

            val startMs = monthStartMillis(ym)
            val endMs = monthEndExclusiveMillis(ym)
            val batches = querySmsBatches(ym, startMs, endMs, batchSize = 1000)
            repo.update(task.copy(
                status = TaskStatus.RUNNING_UPLOADING,
                progress = task.progress.copy(
                    currentMonthIndex = index,
                    totalMonths = months.size,
                    currentBatchIndex = 0,
                    totalBatchesForMonth = batches.size
                )
            ))

            // Upload sequentially with retry (simplified)
            var batchIndex = 0
            for (batch in batches) {
                // Placeholder upload
                val ok = uploadBatch(taskId, ym, batchIndex, batch)
                if (!ok) {
                    repo.setStatus(taskId, TaskStatus.FAILED)
                    return Result.retry()
                }
                repo.update(task.copy(
                    status = TaskStatus.RUNNING_UPLOADING,
                    progress = task.progress.copy(
                        currentMonthIndex = index,
                        totalMonths = months.size,
                        currentBatchIndex = batchIndex + 1,
                        totalBatchesForMonth = batches.size
                    )
                ))
                batchIndex++
            }

            // Mark month complete (placeholder)
            notifyMonthComplete(taskId, ym)
        }

        // Mark task complete (placeholder)
        notifyTaskComplete(taskId)
        repo.setStatus(taskId, TaskStatus.COMPLETED)
        return Result.success()
    }

    private fun monthsBetweenInclusive(start: MonthYMT, end: MonthYMT): List<MonthYMT> {
        val list = mutableListOf<MonthYMT>()
        var y = start.year
        var m = start.month
        while (y < end.year || (y == end.year && m <= end.month)) {
            list += MonthYMT(y, m)
            m++
            if (m > 12) { m = 1; y++ }
        }
        return list
    }

    private fun querySmsBatches(ym: MonthYMT, startMs: Long, endMs: Long, batchSize: Int): List<List<Map<String, Any?>>> {
        val batches = mutableListOf<MutableList<Map<String, Any?>>>()
        val resolver = applicationContext.contentResolver
        val sel = "${SmsCols.DATE} >= ? AND ${SmsCols.DATE} < ?"
        val args = arrayOf(startMs.toString(), endMs.toString())
        val cols = arrayOf(
            SmsCols.ID, SmsCols.ADDRESS, SmsCols.DATE, SmsCols.DATE_SENT,
            SmsCols.BODY, SmsCols.TYPE, SmsCols.THREAD_ID, SmsCols.SUBSCRIPTION_ID
        )
        val cursor: Cursor? = resolver.query(SmsCols.URI, cols, sel, args, "${SmsCols.DATE} ASC")
        cursor?.use { c ->
            var current = mutableListOf<Map<String, Any?>>()
            while (c.moveToNext()) {
                val row = mapOf(
                    "id" to c.getLong(0),
                    "address" to c.getString(1),
                    "date" to c.getLong(2),
                    "date_sent" to c.getLong(3),
                    "body" to c.getString(4),
                    "type" to c.getInt(5),
                    "thread_id" to c.getLong(6),
                    "subscription_id" to c.getString(7)
                )
                current.add(row)
                if (current.size >= batchSize) {
                    batches.add(current)
                    current = mutableListOf()
                }
            }
            if (current.isNotEmpty()) batches.add(current)
        }
        return batches
    }

    private suspend fun uploadBatch(taskId: String, ym: MonthYMT, index: Int, batch: List<Map<String, Any?>>): Boolean {
        // Placeholder backend upload: simulate network delay and success
        delay(200)
        return true
    }

    private suspend fun notifyMonthComplete(taskId: String, ym: MonthYMT) {
        delay(50)
    }

    private suspend fun notifyTaskComplete(taskId: String) { delay(50) }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_START = "start"
        const val KEY_END = "end"
    }

    private fun parseYm(s: String): MonthYMT {
        val p = s.split("-")
        return MonthYMT(p[0].toInt(), p[1].toInt())
    }
}
