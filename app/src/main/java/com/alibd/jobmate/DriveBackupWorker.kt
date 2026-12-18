package com.alibd.jobmate

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

object BackupScheduler {
    const val PREFS = "jobmate_backup_settings"
    const val DRIVE_TREE_URI = "drive_tree_uri"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<DriveBackupWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "jobmate_daily_drive_backup",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
        enqueueNow(context)
    }

    fun enqueueNow(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString(DRIVE_TREE_URI, null).isNullOrBlank()) {
            prefs.edit().putBoolean("backup_pending_until_drive_selected", true).apply()
            return
        }
        prefs.edit().putBoolean("backup_pending_until_drive_selected", false).apply()
        val request = OneTimeWorkRequestBuilder<DriveBackupWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "jobmate_drive_backup_now",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}

class DriveBackupWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(BackupScheduler.PREFS, Context.MODE_PRIVATE)
        val rawTreeUri = prefs.getString(BackupScheduler.DRIVE_TREE_URI, null) ?: run {
            prefs.edit().putBoolean("backup_pending_until_drive_selected", true).apply()
            return Result.success()
        }
        return try {
            val treeUri = Uri.parse(rawTreeUri)
            val documentId = DocumentsContract.getTreeDocumentId(treeUri)
            val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
            val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmm", java.util.Locale.US).format(java.util.Date())
            val fileUri = DocumentsContract.createDocument(
                applicationContext.contentResolver,
                parent,
                "application/zip",
                "JobMate_AutoBackup_$stamp.zip"
            ) ?: return Result.retry()
            BackupArchive.export(applicationContext, fileUri)
            prefs.edit().putLong("last_auto_backup_at", System.currentTimeMillis()).apply()
            Result.success()
        } catch (_: SecurityException) {
            Result.failure()
        } catch (_: Exception) {
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }
}
