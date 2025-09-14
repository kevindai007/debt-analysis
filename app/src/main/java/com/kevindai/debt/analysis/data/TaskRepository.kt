package com.kevindai.debt.analysis.data

import android.content.Context
import android.widget.Toast
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.kevindai.debt.analysis.model.MonthRange
import com.kevindai.debt.analysis.model.MonthYMT
import com.kevindai.debt.analysis.model.Task
import com.kevindai.debt.analysis.model.TaskStatus
import com.kevindai.debt.analysis.model.Progress
import com.kevindai.debt.analysis.worker.SmsCollectUploadWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class TaskRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("tasks", Context.MODE_PRIVATE)
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    init { load() }

    private fun load() {
        val s = prefs.getString(KEY, null) ?: return
        _tasks.value = runCatching { decodeTasks(JSONArray(s)) }.getOrDefault(emptyList())
    }

    private fun persist() {
        prefs.edit().putString(KEY, encodeTasks(_tasks.value).toString()).apply()
    }

    fun get(taskId: String): Task? = _tasks.value.firstOrNull { it.taskId == taskId }

    fun createTask(range: MonthRange): Task {
        val taskId = UUID.randomUUID().toString()
        val months = monthsBetween(range)
        val now = System.currentTimeMillis()
        val task = Task(
            taskId = taskId,
            range = range,
            title = "SMS ${range.start} ~ ${range.end}",
            status = TaskStatus.QUEUED,
            createdAt = now,
            updatedAt = now,
            progress = Progress(currentMonthIndex = 0, totalMonths = months.size)
        )
        _tasks.update { it + task }
        persist()
        return task
    }

    fun update(task: Task) {
        _tasks.update { list -> list.map { if (it.taskId == task.taskId) task.copy(updatedAt = System.currentTimeMillis()) else it } }
        persist()
    }

    fun setStatus(taskId: String, status: TaskStatus) {
        _tasks.update { list -> list.map { if (it.taskId == taskId) it.copy(status = status, updatedAt = System.currentTimeMillis()) else it } }
        persist()
    }

    fun enqueue(task: Task) {
        val wm = WorkManager.getInstance(context)
        val input = Data.Builder()
            .putString(SmsCollectUploadWorker.KEY_TASK_ID, task.taskId)
            .putString(SmsCollectUploadWorker.KEY_START, task.range.start.toString())
            .putString(SmsCollectUploadWorker.KEY_END, task.range.end.toString())
            .build()
        val req = OneTimeWorkRequestBuilder<SmsCollectUploadWorker>()
            .setInputData(input)
            .addTag(tagForTask(task.taskId))
            .build()
        wm.enqueueUniqueWork(tagForTask(task.taskId), ExistingWorkPolicy.REPLACE, req)
        Toast.makeText(context, "已开始在后台采集与上传", Toast.LENGTH_SHORT).show()
    }

    fun cancel(taskId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(tagForTask(taskId))
        setStatus(taskId, TaskStatus.CANCELLED)
    }

    fun pause(taskId: String) {
        // WorkManager has no direct pause; mark status and cancel; resume can re-enqueue from progress
        WorkManager.getInstance(context).cancelUniqueWork(tagForTask(taskId))
        setStatus(taskId, TaskStatus.PAUSED)
    }

    private fun monthsBetween(range: MonthRange): List<MonthYMT> {
        val list = mutableListOf<MonthYMT>()
        var y = range.start.year
        var m = range.start.month
        while (y < range.end.year || (y == range.end.year && m <= range.end.month)) {
            list += MonthYMT(y, m)
            m++
            if (m > 12) { m = 1; y++ }
        }
        return list
    }

    companion object { private const val KEY = "tasks_json" }
}

fun tagForTask(taskId: String) = "sms_task_$taskId"

private fun encodeTasks(tasks: List<Task>): JSONArray = JSONArray().apply {
    tasks.forEach { t ->
        put(JSONObject().apply {
            put("taskId", t.taskId)
            put("start", t.range.start.toString())
            put("end", t.range.end.toString())
            put("title", t.title)
            put("status", t.status.name)
            put("createdAt", t.createdAt)
            put("updatedAt", t.updatedAt)
            put("progress", JSONObject().apply {
                put("cm", t.progress.currentMonthIndex)
                put("tm", t.progress.totalMonths)
                put("cb", t.progress.currentBatchIndex)
                put("tb", t.progress.totalBatchesForMonth)
            })
        })
    }
}

private fun decodeTasks(arr: JSONArray): List<Task> {
    val list = mutableListOf<Task>()
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val start = parseYm(o.getString("start"))
        val end = parseYm(o.getString("end"))
        val p = o.getJSONObject("progress")
        val progress = Progress(
            currentMonthIndex = p.optInt("cm", 0),
            totalMonths = p.optInt("tm", 0),
            currentBatchIndex = p.optInt("cb", 0),
            totalBatchesForMonth = p.optInt("tb", 0)
        )
        list += Task(
            taskId = o.getString("taskId"),
            range = com.kevindai.debt.analysis.model.MonthRange(start, end),
            title = o.getString("title"),
            status = TaskStatus.valueOf(o.getString("status")),
            createdAt = o.getLong("createdAt"),
            updatedAt = o.getLong("updatedAt"),
            progress = progress,
        )
    }
    return list
}

private fun parseYm(s: String): MonthYMT {
    val parts = s.split("-")
    return MonthYMT(parts[0].toInt(), parts[1].toInt())
}
