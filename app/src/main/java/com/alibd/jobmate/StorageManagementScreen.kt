package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import java.io.File

class StorageManagementScreen(
    private val context: Context,
    private val onClose: () -> Unit
) {
    private var content: LinearLayout? = null

    fun create(): View {
        val english = AppPreferences.isEnglish(context)
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context,
            if (english) "Storage & Cache" else "স্টোরেজ ও ক্যাশ",
            if (english) "Review app storage and safely clear temporary files" else "অ্যাপের স্টোরেজ দেখুন এবং নিরাপদে অস্থায়ী ফাইল মুছুন"))
        UiKit.addGap(page, 12)
        content = page
        renderSummary(page, english)
        UiKit.addGap(page, 12)
        page.addView(UiKit.actionRow(context,
            if (english) "Clear Cache" else "ক্যাশ পরিষ্কার করুন",
            if (english) "Remove temporary files only; profile and saved information stay" else "শুধু অস্থায়ী ফাইল মুছবে; প্রোফাইল ও সংরক্ষিত তথ্য থাকবে",
            "⌫") { clearCache() })
        UiKit.addGap(page, 10)
        page.addView(UiKit.actionRow(context,
            if (english) "Android Storage Settings" else "Android স্টোরেজ সেটিংস",
            if (english) "View full app storage controls provided by Android" else "Android-এর দেওয়া অ্যাপ স্টোরেজ নিয়ন্ত্রণ দেখুন",
            "⚙") { openSystemStorage() })
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(context,
            if (english) "Cache clearing does not erase profile details, saved jobs or reminders. Avoid using Android “Clear storage / Clear data” unless you intend to reset the app."
            else "ক্যাশ পরিষ্কার করলে প্রোফাইলের তথ্য, সংরক্ষিত চাকরি বা রিমাইন্ডার মুছে যাবে না। অ্যাপ নতুন করে শুরু করতে না চাইলে Android-এর “Clear storage / Clear data” ব্যবহার করবেন না।",
            10f, AppColors.muted))
        UiKit.addGap(page, 14)
        page.addView(UiKit.actionRow(context, if (english) "Done" else "সম্পন্ন", "", "✓", onClose))
        return UiKit.scroll(context, page)
    }

    private fun renderSummary(page: LinearLayout, english: Boolean) {
        val total = directorySize(File(context.applicationInfo.dataDir))
        val cache = cacheSize()
        val other = (total - cache).coerceAtLeast(0L)
        val summary = UiKit.card(context, 14)
        summary.addView(UiKit.text(context, if (english) "App storage used" else "অ্যাপের ব্যবহৃত স্টোরেজ", 12f, AppColors.muted))
        UiKit.addGap(summary, 3)
        summary.addView(UiKit.text(context, formatSize(total), 26f, AppColors.ink, true))
        UiKit.addGap(summary, 12)
        addMetric(summary, if (english) "App data" else "অ্যাপ ডেটা", formatSize(other), AppColors.primary)
        UiKit.addGap(summary, 7)
        addMetric(summary, if (english) "Cache" else "ক্যাশ", formatSize(cache), AppColors.muted)
        page.addView(summary, if (page.childCount >= 1) 1 else 0)
    }

    private fun addMetric(parent: LinearLayout, label: String, value: String, color: Int) {
        val row = UiKit.horizontal(context)
        row.addView(UiKit.text(context, "●", 12f, color, true))
        row.addView(UiKit.text(context, label, 12f, AppColors.muted).apply { setPadding(UiKit.dp(context, 8), UiKit.dp(context, 0), UiKit.dp(context, 0), UiKit.dp(context, 0)) },
            LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(UiKit.text(context, value, 12f, AppColors.ink, true))
        parent.addView(row)
    }

    private fun clearCache() {
        val removed = deleteChildren(context.cacheDir) + (context.externalCacheDir?.let { deleteChildren(it) } ?: 0L)
        Toast.makeText(context,
            if (AppPreferences.isEnglish(context)) "Temporary cache cleared (${formatSize(removed)})" else "অস্থায়ী ক্যাশ পরিষ্কার হয়েছে (${formatSize(removed)})",
            Toast.LENGTH_LONG).show()
        content?.let { page ->
            if (page.childCount > 1) page.removeViewAt(1)
            renderSummary(page, AppPreferences.isEnglish(context))
        }
    }

    private fun openSystemStorage() {
        try {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(android.net.Uri.parse("package:" + context.packageName)))
        } catch (_: Exception) {
            Toast.makeText(context, if (AppPreferences.isEnglish(context)) "Could not open Android settings" else "Android Settings খোলা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cacheSize(): Long =
        directorySize(context.cacheDir) + (context.externalCacheDir?.let { directorySize(it) } ?: 0L)

    private fun directorySize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { directorySize(it) } ?: 0L
    }

    private fun deleteChildren(directory: File): Long {
        var deleted = 0L
        directory.listFiles()?.forEach { file ->
            val size = directorySize(file)
            if (file.isDirectory) deleteRecursively(file) else file.delete()
            deleted += size
        }
        return deleted
    }

    private fun deleteRecursively(file: File) {
        file.listFiles()?.forEach { child ->
            if (child.isDirectory) deleteRecursively(child) else child.delete()
        }
        file.delete()
    }

    private fun formatSize(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(java.util.Locale.US, "%.1f KB", kb)
        return String.format(java.util.Locale.US, "%.1f MB", kb / 1024.0)
    }
}
