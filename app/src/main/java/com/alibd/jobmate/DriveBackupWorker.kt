package com.alibd.jobmate

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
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
    const val RETAIN_BACKUPS = 7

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
            prefs.edit().putBoolean("backup_pending_until_drive_selected", true)
                .putString("backup_status", "waiting_for_folder").apply()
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
            prefs.edit().putBoolean("backup_pending_until_drive_selected", true)
                .putString("backup_status", "waiting_for_folder").apply()
            return Result.success()
        }
        prefs.edit().putString("backup_status", "running").remove("backup_last_error").apply()
        return try {
            val treeUri = Uri.parse(rawTreeUri)
            val documentId = DocumentsContract.getTreeDocumentId(treeUri)
            val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
            val stamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US).format(java.util.Date())
            val fileUri = DocumentsContract.createDocument(
                applicationContext.contentResolver,
                parent,
                "application/zip",
                "JobMate_AutoBackup_$stamp.zip"
            ) ?: error("Could not create backup file in selected folder")
            try {
                BackupArchive.export(applicationContext, fileUri)
            } catch (error: Exception) {
                try { DocumentsContract.deleteDocument(applicationContext.contentResolver, fileUri) } catch (_: Exception) {}
                throw error
            }
            prefs.edit().putLong("last_auto_backup_at", System.currentTimeMillis())
                .putString("backup_status", "success").remove("backup_last_error").apply()

            // Retain only the seven newest Job Mate automatic archives in the selected folder.
            try {
                val deleted = pruneOldBackups(treeUri)
                prefs.edit().putInt("backup_last_pruned_count", deleted).apply()
            } catch (cleanupError: Exception) {
                prefs.edit().putString("backup_cleanup_status", "failed").apply()
            }
            Result.success()
        } catch (error: SecurityException) {
            prefs.edit().putString("backup_status", "failed")
                .putString("backup_last_error", "Drive folder permission expired").apply()
            Result.failure()
        } catch (error: Exception) {
            prefs.edit().putString("backup_status", "failed")
                .putString("backup_last_error", error.message ?: "Backup failed").apply()
            if (runAttemptCount < 5) Result.retry() else Result.failure()
        }
    }

    private fun pruneOldBackups(treeUri: Uri): Int {
        val resolver = applicationContext.contentResolver
        val parentId = DocumentsContract.getTreeDocumentId(treeUri)
        val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        val projection = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE)
        val backups = mutableListOf<Pair<String, String>>()
        resolver.query(children, projection, null, null, null)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_DOCUMENT_ID)
            val nameColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
            val mimeColumn = cursor.getColumnIndexOrThrow(Document.COLUMN_MIME_TYPE)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameColumn) ?: continue
                val mime = cursor.getString(mimeColumn) ?: ""
                if (mime == "application/zip" && name.startsWith("JobMate_AutoBackup_") && name.endsWith(".zip")) {
                    backups.add(name to cursor.getString(idColumn))
                }
            }
        } ?: error("Could not list backup folder contents")
        val obsolete = backups.sortedByDescending { it.first }.drop(BackupScheduler.RETAIN_BACKUPS)
        var deleted = 0
        obsolete.forEach { (_, id) ->
            val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
            if (DocumentsContract.deleteDocument(resolver, uri)) deleted++
        }
        return deleted
    }
}
