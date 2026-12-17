package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class AppUpdateScreen(private val context: Context, private val onClose: () -> Unit) {
    private lateinit var status: TextView
    private lateinit var version: TextView
    private lateinit var checkButton: TextView
    private lateinit var progress: ProgressBar
    private lateinit var updateButton: TextView
    private var downloadUrl: String? = null
    private var checking = false

    fun create(): View {
        val page = UiKit.vertical(context).apply {
            setPadding(UiKit.dp(context, 20), UiKit.dp(context, 22), UiKit.dp(context, 20), UiKit.dp(context, 20))
        }
        val top = UiKit.horizontal(context)
        val heading = UiKit.vertical(context)
        heading.addView(UiKit.text(context, "Apps Update Now", 21f, AppColors.ink, true))
        heading.addView(UiKit.text(context, "Ali Jobmate-এর সর্বশেষ ভার্সন ব্যবহার করুন", 11f, AppColors.muted))
        top.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(UiKit.text(context, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { onClose() }
        }, LinearLayout.LayoutParams(42, 42))
        page.addView(top)
        UiKit.addGap(page, 22)

        val card = UiKit.card(context, 18)
        val icon = UiKit.text(context, "↓", 34f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 22)
        }
        card.addView(icon, LinearLayout.LayoutParams(64, 64))
        UiKit.addGap(card, 14)
        card.addView(UiKit.text(context, "Check for Updates", 18f, AppColors.ink, true))
        card.addView(UiKit.text(context, "নতুন ভার্সন থাকলে এখানে আপডেটের তথ্য দেখানো হবে।", 11f, AppColors.muted))
        UiKit.addGap(card, 16)
        version = UiKit.text(context, "Current Version  •  ${currentVersion()}", 12f, AppColors.ink, true)
        card.addView(version)
        UiKit.addGap(card, 12)
        status = UiKit.text(context, "আপডেট চেক করতে নিচের বাটনে চাপ দিন।", 12f, AppColors.muted)
        card.addView(status)
        progress = ProgressBar(context).apply { visibility = View.GONE }
        card.addView(progress, LinearLayout.LayoutParams(32, 32).apply { topMargin = 10 })
        UiKit.addGap(card, 14)
        checkButton = button("Check for Updates", AppColors.primary, AppColors.white) { checkForUpdates() }
        card.addView(checkButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 46))
        UiKit.addGap(card, 8)
        updateButton = button("Download Update", AppColors.primaryLight, AppColors.primary) {
            downloadUrl?.let {
                try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) }
                catch (_: Exception) { Toast.makeText(context, "Download link খোলা যায়নি", Toast.LENGTH_SHORT).show() }
            }
        }
        updateButton.visibility = View.GONE
        card.addView(updateButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 44))
        page.addView(card)
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(context, "Update তথ্য GitHub-এর official release থেকে যাচাই করা হবে।", 10f, AppColors.muted))
        return UiKit.scroll(context, page)
    }

    private fun currentVersion(): String = try {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
    } catch (_: Exception) { "1.0" }

    private fun button(label: String, backgroundColor: Int, textColor: Int, action: () -> Unit): TextView =
        UiKit.text(context, label, 13f, textColor, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(backgroundColor, 13)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

    private fun checkForUpdates() {
        if (checking) return
        checking = true
        checkButton.isEnabled = false
        checkButton.alpha = 0.6f
        progress.visibility = View.VISIBLE
        status.text = "সর্বশেষ ভার্সন খোঁজা হচ্ছে…"
        thread {
            var resultText = "কোনো প্রকাশিত update পাওয়া যায়নি।"
            var foundUrl: String? = null
            var isUpdate = false
            var error = false
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("https://api.github.com/repos/alibd011/-Job-Mate/releases/latest").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10000
                    readTimeout = 10000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Ali-Jobmate-Android")
                }
                if (connection.responseCode == 200) {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val release = JSONObject(body)
                    val latest = release.optString("tag_name", "").removePrefix("v")
                    val pageUrl = release.optString("html_url", "")
                    val assets = release.optJSONArray("assets")
                    if (assets != null) {
                        for (i in 0 until assets.length()) {
                            val asset = assets.optJSONObject(i) ?: continue
                            val name = asset.optString("name", "")
                            if (name.endsWith(".apk", true)) {
                                foundUrl = asset.optString("browser_download_url", pageUrl)
                                break
                            }
                        }
                    }
                    isUpdate = latest.isNotBlank() && compareVersions(latest, currentVersion()) > 0
                    resultText = when {
                        isUpdate -> "নতুন ভার্সন পাওয়া গেছে: $latest"
                        latest.isNotBlank() -> "আপনার অ্যাপ সর্বশেষ ভার্সনেই আছে ($latest)।"
                        else -> "Release version পাওয়া যায়নি।"
                    }
                    if (isUpdate && foundUrl == null && pageUrl.isNotBlank()) foundUrl = pageUrl
                } else if (connection.responseCode == 404) {
                    resultText = "এখনো কোনো নতুন অ্যাপ Release প্রকাশ করা হয়নি।"
                } else {
                    error = true
                    resultText = "এখন update যাচাই করা যাচ্ছে না। পরে আবার চেষ্টা করুন।"
                }
            } catch (_: Exception) {
                error = true
                resultText = "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
            } finally {
                connection?.disconnect()
            }
            val finalText = resultText
            val finalUrl = foundUrl
            val finalUpdate = isUpdate
            val finalError = error
            context as? android.app.Activity
            (context as? android.app.Activity)?.runOnUiThread {
                checking = false
                progress.visibility = View.GONE
                checkButton.isEnabled = true
                checkButton.alpha = 1f
                status.text = finalText
                status.setTextColor(if (finalUpdate) AppColors.primary else AppColors.muted)
                downloadUrl = finalUrl
                updateButton.visibility = if (finalUpdate && finalUrl != null) View.VISIBLE else View.GONE
                checkButton.text = "Check Again"
            }
        }
    }

    private fun compareVersions(first: String, second: String): Int {
        val a = first.split(".", "-", "_").map { it.toIntOrNull() ?: 0 }
        val b = second.split(".", "-", "_").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val diff = (a.getOrElse(i) { 0 }).compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }
}
