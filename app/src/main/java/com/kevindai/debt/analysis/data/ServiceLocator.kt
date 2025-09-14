package com.kevindai.debt.analysis.data

import android.content.Context

object ServiceLocator {
    @Volatile private var repo: TaskRepository? = null

    fun taskRepository(context: Context): TaskRepository = repo ?: synchronized(this) {
        repo ?: TaskRepository(context.applicationContext).also { repo = it }
    }
}

