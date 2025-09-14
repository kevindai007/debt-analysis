package com.kevindai.debt.analysis.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kevindai.debt.analysis.data.ServiceLocator
import com.kevindai.debt.analysis.model.MonthRange
import com.kevindai.debt.analysis.model.MonthYMT
import com.kevindai.debt.analysis.ui.components.MonthRangePicker
import com.kevindai.debt.analysis.util.createRequestDefaultSmsIntent
import com.kevindai.debt.analysis.util.hasNetwork
import com.kevindai.debt.analysis.util.isDefaultSmsApp

@Composable
fun CollectScreen(
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = ServiceLocator.taskRepository(ctx)
    var start by remember { mutableStateOf(MonthYMT(2024, 1)) }
    var end by remember { mutableStateOf(MonthYMT(2024, 1)) }
    var isDefault by remember { mutableStateOf(isDefaultSmsApp(ctx)) }
    var devOverride by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
        isDefault = isDefaultSmsApp(ctx)
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("数据采集页")
        MonthRangePicker(start = start, end = end, onStartChange = { start = it }, onEndChange = { end = it })
        val monthValid = end.year > start.year || (end.year == start.year && end.month >= start.month)
        Text(if (isDefault) "已为默认短信应用" else "当前不是默认短信应用")
        if (!isDefault) {
            OutlinedButton(onClick = {
                val intent = createRequestDefaultSmsIntent(ctx)
                if (intent != null) launcher.launch(intent)
                else Toast.makeText(ctx, "无法申请默认短信应用（缺少角色候选组件）", Toast.LENGTH_LONG).show()
            }) { Text("去设置默认短信应用") }
            HorizontalDivider()
            RowWithSwitch(
                label = "开发者覆盖默认短信应用检查",
                checked = devOverride,
                onCheckedChange = { devOverride = it }
            )
            Text("说明：当前工程未实现默认短信应用所需组件，请使用开发者覆盖以继续功能调试。")
        }
        Button(
            enabled = monthValid && (isDefault || devOverride),
            onClick = {
                if (!hasNetwork(ctx)) {
                    Toast.makeText(ctx, "网络不可用", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val task = repo.createTask(MonthRange(start, end))
                repo.enqueue(task)
                Toast.makeText(ctx, "已开始在后台采集与上传，可关闭当前页面", Toast.LENGTH_LONG).show()
                onFinished()
            }
        ) { Text("开始采集与上传") }

        OutlinedButton(
            enabled = monthValid && (isDefault || devOverride),
            onClick = {
                val task = repo.createTask(MonthRange(start, end))
                repo.enqueue(task)
                Toast.makeText(ctx, "已开始在后台采集与上传，可关闭当前页面", Toast.LENGTH_LONG).show()
                onFinished()
            }
        ) { Text("仅创建任务，稍后自动后台上传") }
    }
}

@Composable
private fun RowWithSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
