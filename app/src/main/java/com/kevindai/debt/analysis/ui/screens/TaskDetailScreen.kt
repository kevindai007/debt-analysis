package com.kevindai.debt.analysis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kevindai.debt.analysis.data.ServiceLocator
import com.kevindai.debt.analysis.model.TaskStatus

@Composable
fun TaskDetailScreen(
    taskId: String,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = ServiceLocator.taskRepository(ctx)
    var forceRerender by remember { mutableStateOf(0) }
    val task = remember(forceRerender) { repo.get(taskId) }

    LaunchedEffect(Unit) {
        // This is a lightweight screen; in a real app use flows
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("任务详情")
        if (task == null) {
            Text("任务不存在")
            return@Column
        }
        Text("taskId: ${task.taskId}")
        Text("范围: ${task.range.start} ~ ${task.range.end}")
        Text("状态: ${task.status}")
        val p = task.progress
        Text("进度: 月 ${p.currentMonthIndex + 1}/${p.totalMonths}，批次 ${p.currentBatchIndex}/${p.totalBatchesForMonth}")

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (task.status) {
                TaskStatus.RUNNING_COLLECTING, TaskStatus.RUNNING_UPLOADING -> {
                    OutlinedButton(onClick = { repo.pause(task.taskId); forceRerender++ }) { Text("暂停") }
                    OutlinedButton(onClick = { repo.cancel(task.taskId); forceRerender++ }) { Text("取消") }
                }
                TaskStatus.FAILED -> {
                    Button(onClick = { repo.enqueue(task); forceRerender++ }) { Text("重试剩余批次") }
                    OutlinedButton(onClick = {
                        // Restart: reset status and progress then enqueue
                        repo.update(task.copy(status = TaskStatus.QUEUED))
                        repo.enqueue(task)
                        forceRerender++
                    }) { Text("重新开始") }
                }
                TaskStatus.COMPLETED, TaskStatus.PROCESSING -> {
                    OutlinedButton(onClick = { /* TODO: refresh backend status */ }) { Text("刷新状态") }
                    Button(onClick = { /* TODO: navigate to analysis results */ }) { Text("查看分析结果") }
                }
                TaskStatus.PAUSED -> {
                    Button(onClick = { repo.enqueue(task); forceRerender++ }) { Text("继续") }
                    OutlinedButton(onClick = { repo.cancel(task.taskId); forceRerender++ }) { Text("取消") }
                }
                else -> { }
            }
        }
    }
}

