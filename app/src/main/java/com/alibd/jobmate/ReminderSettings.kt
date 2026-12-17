package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

object ReminderSettings {
    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + context.packageName))
        }
        try { context.startActivity(intent) } catch (_: Exception) { }
    }
}
