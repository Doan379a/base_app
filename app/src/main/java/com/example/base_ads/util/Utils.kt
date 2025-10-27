package com.example.base_ads.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object Utils {
    const val notifyPermission = Manifest.permission.POST_NOTIFICATIONS

    fun isCheckPermissionNotify(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                notifyPermission
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isCheckPermissionCamera(context: Context): Boolean {
        return (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED)
    }
    fun isCheckPermissionCallPhone(context: Context): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isCheckPermissionStorage(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            return true
        } else {
            return (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
                    )
        }

    }
    fun isCheckPermissionFRSERVICE(context: Context): Boolean {
        if (Build.VERSION.SDK_INT > 29) {
            return (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.FOREGROUND_SERVICE
            ) == PackageManager.PERMISSION_GRANTED)
        } else {
            return true
        }
    }
}