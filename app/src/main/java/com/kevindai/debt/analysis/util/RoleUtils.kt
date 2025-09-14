package com.kevindai.debt.analysis.util

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build

fun isDefaultSmsApp(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val rm = context.getSystemService(RoleManager::class.java)
        return rm?.isRoleAvailable(RoleManager.ROLE_SMS) == true &&
            rm.isRoleHeld(RoleManager.ROLE_SMS)
    }
    // Prior to Q, checking default SMS is different; for brevity assume not held
    return false
}

fun createRequestDefaultSmsIntent(context: Context): Intent? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val rm = context.getSystemService(RoleManager::class.java)
        if (rm?.isRoleAvailable(RoleManager.ROLE_SMS) == true) {
            rm.createRequestRoleIntent(RoleManager.ROLE_SMS)
        } else null
    } else null
}

