package com.kevindai.debt.analysis.navigation

object Routes {
    const val Home = "home"
    const val Collect = "collect"
    const val Tasks = "tasks"
    const val TaskDetail = "taskDetail/{taskId}"

    fun taskDetail(taskId: String) = "taskDetail/$taskId"
}

