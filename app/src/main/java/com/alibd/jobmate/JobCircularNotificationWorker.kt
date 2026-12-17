package com.alibd.jobmate

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * Periodically checks published circulars. The first successful run stores a baseline;
 * later runs notify only for URLs that were not seen before.
 */
class JobCircularNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {

    override fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, true)) return Result.success()

        return try {
            val (jobs, errors) = LiveJobRepository.fetchAll()
            if (jobs.isEmpty() && errors.isNotEmpty()) return Result.retry()

            val cachedUrls = LiveJobRepository.getCached(applicationContext).first.map { it.url }.toSet()
            val hasBaseline = prefs.getBoolean(KEY_BASELINE, false)
            val seen = prefs.getStringSet(KEY_SEEN_URLS, emptySet())?.toMutableSet() ?: mutableSetOf()

            if (!hasBaseline) {
                seen.addAll(cachedUrls)
                seen.addAll(jobs.map { it.url })
                prefs.edit().putStringSet(KEY_SEEN_URLS, seen.toList().takeLast(MAX_SEEN).toSet())
                    .putBoolean(KEY_BASELINE, true).apply()
                return Result.success()
            }

            val fresh = jobs.filter { it.url !in seen && it.endDate?.let { end -> end >= System.currentTimeMillis() } != false }
            fresh.take(MAX_NOTIFICATIONS_PER_RUN).forEachIndexed { index, job ->
                showNotification(applicationContext, job, index)
            }
            seen.addAll(jobs.map { it.url })
            prefs.edit().putStringSet(KEY_SEEN_URLS, seen.toList().takeLast(MAX_SEEN).toSet()).apply()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(context: Context, job: LiveJob, index: Int) {
        createChannel(context)
        val openJobs = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_OPEN_JOBS, true)
        }
        val pending = PendingIntent.getActivity(
            context, job.url.hashCode(), openJobs,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.job_mate_logo)
            .setContentTitle("নতুন চাকরির সার্কুলার")
            .setContentText(job.title)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${job.title}\n${job.organization}"))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(job.url.hashCode(), notification)
        } catch (_: SecurityException) {
            // Android 13+ notification permission has not been granted.
        }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "নতুন চাকরির সার্কুলার", NotificationManager.IMPORTANCE_DEFAULT).apply {
                        description = "নতুন চাকরির বিজ্ঞপ্তি প্রকাশ হলে সতর্ক করবে"
                        enableVibration(true)
                    }
                )
            }
        }
    }

    companion object {
        const val PREFS = "jobmate_job_alerts"
        const val KEY_ENABLED = "enabled"
        private const val KEY_BASELINE = "baseline_created"
        private const val KEY_SEEN_URLS = "seen_job_urls"
        private const val CHANNEL_ID = "new_job_circulars"
        private const val MAX_NOTIFICATIONS_PER_RUN = 5
        private const val MAX_SEEN = 1000
    }
}
