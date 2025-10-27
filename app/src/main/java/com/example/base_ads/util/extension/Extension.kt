package com.example.base_ads.util.extension

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

fun showActivity(context: Context, activity: Class<*>, bundle: Bundle? = null) {
    val intent = Intent(context, activity)
    intent.putExtras(bundle ?: Bundle())
    context.startActivity(intent)
}

fun ComponentActivity.startPermissionMonitor(
    checkGranted: () -> Boolean,
    onGranted: () -> Unit
): Job {
    return lifecycleScope.launch(Dispatchers.Main) {
        while (isActive) {
            if (checkGranted()) {
                onGranted()
                break
            }
            delay(500)
        }
    }
}