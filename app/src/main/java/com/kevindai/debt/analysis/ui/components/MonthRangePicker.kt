package com.kevindai.debt.analysis.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kevindai.debt.analysis.model.MonthYMT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthRangePicker(
    start: MonthYMT,
    end: MonthYMT,
    onStartChange: (MonthYMT) -> Unit,
    onEndChange: (MonthYMT) -> Unit,
    years: List<Int> = (2018..2030).toList()
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("开始月份")
        MonthPicker(
            labelPrefix = "开始",
            value = start,
            onChange = onStartChange,
            years = years
        )
        Text("结束月份")
        MonthPicker(
            labelPrefix = "结束",
            value = end,
            onChange = onEndChange,
            years = years
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthPicker(
    labelPrefix: String,
    value: MonthYMT,
    onChange: (MonthYMT) -> Unit,
    years: List<Int>
) {
    var yearExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Year selector
        ExposedDropdownMenuBox(
            expanded = yearExpanded,
            onExpandedChange = { yearExpanded = !yearExpanded }) {
            OutlinedTextField(
                readOnly = true,
                value = value.year.toString(),
                onValueChange = {},
                label = { Text("$labelPrefix 年") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = yearExpanded,
                onDismissRequest = { yearExpanded = false }) {
                years.forEach { y ->
                    DropdownMenuItem(text = { Text(y.toString()) }, onClick = {
                        yearExpanded = false
                        onChange(value.copy(year = y))
                    })
                }
            }
        }

        // Month selector
        ExposedDropdownMenuBox(
            expanded = monthExpanded,
            onExpandedChange = { monthExpanded = !monthExpanded }) {
            OutlinedTextField(
                readOnly = true,
                value = "%02d".format(value.month),
                onValueChange = {},
                label = { Text("$labelPrefix 月") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = monthExpanded,
                onDismissRequest = { monthExpanded = false }) {
                (1..12).forEach { m ->
                    DropdownMenuItem(text = { Text("%02d".format(m)) }, onClick = {
                        monthExpanded = false
                        onChange(value.copy(month = m))
                    })
                }
            }
        }
    }
}
