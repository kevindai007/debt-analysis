package com.kevindai.debt.analysis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.kevindai.debt.analysis.data.ServiceLocator
import com.kevindai.debt.analysis.model.Task
import com.kevindai.debt.analysis.model.TaskStatus

@Composable
fun TaskListScreen(
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    val ctx = LocalContext.current
    val repo = ServiceLocator.taskRepository(ctx)
    val tasks = repo.tasks.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Text("历史任务/分析", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
        Divider()
        LazyColumn(Modifier.fillMaxSize()) {
            items(tasks.value) { task ->
                TaskRow(task = task, onClick = { onOpenDetail(task.taskId) })
                Divider()
            }
        }
    }
}

@Composable
private fun TaskRow(task: Task, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(task.title, style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("taskId: ${task.taskId.take(8)}…")
            Text("状态: ${task.status}")
        }
        Text("范围: ${task.range.start} ~ ${task.range.end}")
    }
}

