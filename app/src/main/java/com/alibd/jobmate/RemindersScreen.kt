package com.alibd.jobmate

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.pm.PackageManager
import android.content.Intent
import android.provider.Settings
import android.graphics.Typeface
import android.os.Build
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RemindersScreen(private val context: Context) {
    private lateinit var list: LinearLayout
    private lateinit var summary: LinearLayout
    private var filter = "সব"

    fun create(): View {
        requestNotificationPermission()
        val page = UiKit.vertical(context)
        val scroll = ScrollView(context).apply { isFillViewport = true; addView(page) }
        page.setPadding(18, 18, 18, 24)
        val heading = UiKit.horizontal(context)
        heading.addView(UiKit.sectionTitle(context, "রিমাইন্ডার", "গুরুত্বপূর্ণ তারিখ ভুলে যাবেন না"),
            LinearLayout.LayoutParams(0, -2, 1f))
        heading.addView(actionButton("＋ নতুন", AppColors.primary) { showEditor(null) })
        page.addView(heading)
        UiKit.addGap(page, 16)

        summary = UiKit.horizontal(context)
        page.addView(summary)
        UiKit.addGap(page, 18)

        page.addView(UiKit.text(context, "দ্রুত রিমাইন্ডার যোগ", 13f, AppColors.ink, true))
        UiKit.addGap(page, 8)
        val typeShortcuts = UiKit.horizontal(context)
        listOf("আবেদনের শেষ তারিখ", "আবেদন ফি জমা", "পরীক্ষার তারিখ").forEach { type ->
            val shortLabel = when (type) {
                "আবেদনের শেষ তারিখ" -> "শেষ তারিখ"
                "আবেদন ফি জমা" -> "ফি জমা"
                else -> "পরীক্ষা"
            }
            typeShortcuts.addView(actionButton(shortLabel, AppColors.primary) { showEditor(null, type) },
                LinearLayout.LayoutParams(0, 38, 1f).apply { marginEnd = 5 })
        }
        page.addView(typeShortcuts)
        UiKit.addGap(page, 16)

        val titleRow = UiKit.horizontal(context)
        titleRow.addView(UiKit.text(context, "আমার রিমাইন্ডার", 16f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        titleRow.addView(UiKit.text(context, "ফোনে নোটিফিকেশন", 10f, AppColors.muted))
        page.addView(titleRow)
        UiKit.addGap(page, 10)

        val filters = UiKit.horizontal(context)
        listOf("সব", "আসন্ন", "আজ", "সম্পন্ন").forEach { value ->
            val chip = UiKit.text(context, value, 11f,
                if (filter == value) AppColors.white else AppColors.muted, filter == value).apply {
                gravity = Gravity.CENTER
                setPadding(13, 9, 13, 9)
                background = UiKit.rounded(if (filter == value) AppColors.primary else AppColors.white, 18,
                    if (filter == value) AppColors.primary else AppColors.border)
                setOnClickListener { filter = value; renderList() }
            }
            filters.addView(chip, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 5 })
        }
        page.addView(filters)
        UiKit.addGap(page, 12)
        list = UiKit.vertical(context)
        page.addView(list)

        UiKit.addGap(page, 16)
        val info = UiKit.card(context, 14)
        info.addView(UiKit.text(context, "🔔 নোটিফিকেশন সম্পর্কে", 13f, AppColors.primary, true))
        info.addView(UiKit.text(context,
            "নির্ধারিত সময়ে ফোনে নোটিফিকেশন আসবে। Android-এর নোটিফিকেশন অনুমতি চালু রাখুন। ব্যাটারি সেভার বা ফোনের নিজস্ব সীমাবদ্ধতায় কিছু নোটিফিকেশন দেরি হতে পারে।",
            11f, AppColors.muted).apply { setPadding(0, 6, 0, 0) })
        info.addView(actionButton("সাউন্ড ও ভাইব্রেশন সেটিংস", AppColors.primary) { openNotificationSettings() })
        page.addView(info)
        renderList()
        return scroll
    }

    private fun openNotificationSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:" + context.packageName))
        }
        try { context.startActivity(intent) } catch (_: Exception) { }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && context is Activity &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(context, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 4102)
        }
    }

    private fun renderList() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        summary.removeAllViews()
        val all = ReminderStore.all(context)
        val now = Calendar.getInstance()
        val todayStart = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
        val tomorrow = todayStart + 24L * 60L * 60L * 1000L
        val todayCount = all.count { !it.completed && it.timeMillis in todayStart until tomorrow }
        val upcomingCount = all.count { !it.completed && it.timeMillis >= tomorrow }
        summary.addView(statCard("আজকের রিমাইন্ডার", todayCount.toString(), AppColors.orange), LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 7 })
        summary.addView(statCard("আসন্ন", upcomingCount.toString(), AppColors.green), LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 7 })
        summary.addView(statCard("মোট", all.size.toString(), AppColors.primary), LinearLayout.LayoutParams(0, -2, 1f))
        val shown = all.filter {
            when (filter) {
                "আসন্ন" -> !it.completed && it.timeMillis >= System.currentTimeMillis()
                "আজ" -> !it.completed && it.timeMillis in todayStart until tomorrow
                "সম্পন্ন" -> it.completed
                else -> true
            }
        }
        if (shown.isEmpty()) {
            val empty = UiKit.card(context, 24).apply { gravity = Gravity.CENTER }
            empty.addView(UiKit.text(context, "▦", 34f, AppColors.primary))
            empty.addView(UiKit.text(context, "এখানে কোনো রিমাইন্ডার নেই", 14f, AppColors.ink, true))
            empty.addView(UiKit.text(context, "নতুন রিমাইন্ডার যোগ করতে ＋ নতুন চাপুন", 11f, AppColors.muted))
            list.addView(empty)
        } else shown.forEach { reminder -> list.addView(reminderCard(reminder)); UiKit.addGap(list, 9) }
    }

    private fun statCard(label: String, value: String, color: Int): View =
        UiKit.card(context, 12).apply {
            addView(UiKit.text(context, value, 23f, color, true))
            addView(UiKit.text(context, label, 10f, AppColors.muted))
        }

    private fun reminderCard(item: Reminder): View {
        val card = UiKit.card(context, 14)
        val top = UiKit.horizontal(context)
        val type = UiKit.text(context, item.type, 10f, AppColors.primary, true).apply {
            setPadding(9, 5, 9, 5); background = UiKit.rounded(AppColors.primaryLight, 12)
        }
        top.addView(type, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(UiKit.text(context, if (item.completed) "সম্পন্ন" else if (item.timeMillis < System.currentTimeMillis()) "সময় পেরিয়েছে" else "সক্রিয়",
            10f, if (item.completed) AppColors.green else AppColors.orange, true))
        card.addView(top)
        UiKit.addGap(card, 8)
        card.addView(UiKit.text(context, item.title, 15f, AppColors.ink, true))
        val dateText = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale("bn", "BD")).format(Date(item.timeMillis))
        card.addView(UiKit.text(context, "◷  $dateText", 11f, AppColors.muted).apply { setPadding(0, 5, 0, 0) })
        if (item.note.isNotBlank()) card.addView(UiKit.text(context, item.note, 11f, AppColors.muted).apply { setPadding(0, 5, 0, 0) })
        UiKit.addGap(card, 10)
        val actions = UiKit.horizontal(context)
        val done = actionButton(if (item.completed) "আবার চালু" else "সম্পন্ন", AppColors.green) {
            val next = !item.completed
            ReminderStore.setCompleted(context, item.id, next)
            if (next) ReminderScheduler.cancel(context, item.id)
            else ReminderStore.all(context).firstOrNull { it.id == item.id }?.let { ReminderScheduler.schedule(context, it) }
            renderList()
        }
        actions.addView(done, LinearLayout.LayoutParams(0, 38, 1f).apply { marginEnd = 6 })
        val edit = actionButton("সম্পাদনা", AppColors.primary) { showEditor(item) }
        actions.addView(edit, LinearLayout.LayoutParams(0, 38, 1f).apply { marginEnd = 6 })
        val delete = actionButton("মুছুন", AppColors.orange) {
            AlertDialog.Builder(context).setMessage("এই রিমাইন্ডারটি মুছে ফেলবেন?")
                .setNegativeButton("না", null).setPositiveButton("মুছুন") { _, _ ->
                    ReminderScheduler.cancel(context, item.id)
                    ReminderStore.delete(context, item.id)
                    renderList()
                }.show()
        }
        actions.addView(delete, LinearLayout.LayoutParams(0, 38, 1f))
        card.addView(actions)
        return card
    }

    private fun showEditor(existing: Reminder?, initialType: String? = null) {
        var selectedTime = existing?.timeMillis ?: (System.currentTimeMillis() + 60L * 60L * 1000L)
        val form = UiKit.vertical(context, AppColors.white).apply { setPadding(18, 8, 18, 4) }
        val titleInput = EditText(context).apply {
            hint = "চাকরি / পরীক্ষার নাম"
            setText(existing?.title.orEmpty())
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        val typeSpinner = Spinner(context)
        val types = listOf("আবেদনের শেষ তারিখ", "আবেদন ফি জমা", "প্রবেশপত্র ডাউনলোড", "পরীক্ষার তারিখ", "ভাইভা / ব্যবহারিক পরীক্ষা", "অন্যান্য")
        typeSpinner.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, types)
        val oldIndex = types.indexOf(existing?.type ?: initialType).coerceAtLeast(0)
        typeSpinner.setSelection(oldIndex)
        val noteInput = EditText(context).apply {
            hint = "নোট (ঐচ্ছিক)"
            setText(existing?.note.orEmpty())
            textSize = 14f
        }
        val enabledSwitch = Switch(context).apply {
            text = "নোটিফিকেশন চালু"
            isChecked = existing?.enabled ?: true
        }
        val dateButton = Button(context).apply { text = dateLabel(selectedTime) }
        val timeButton = Button(context).apply { text = timeLabel(selectedTime) }
        dateButton.setOnClickListener {
            val c = Calendar.getInstance().apply { timeInMillis = selectedTime }
            DatePickerDialog(context, { _, year, month, day ->
                val next = Calendar.getInstance().apply {
                    timeInMillis = selectedTime
                    set(Calendar.YEAR, year); set(Calendar.MONTH, month); set(Calendar.DAY_OF_MONTH, day)
                }
                selectedTime = next.timeInMillis
                dateButton.text = dateLabel(selectedTime)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }
        timeButton.setOnClickListener {
            val c = Calendar.getInstance().apply { timeInMillis = selectedTime }
            TimePickerDialog(context, { _, hour, minute ->
                val next = Calendar.getInstance().apply {
                    timeInMillis = selectedTime
                    set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0)
                }
                selectedTime = next.timeInMillis
                timeButton.text = timeLabel(selectedTime)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
        }
        form.addView(fieldLabel("চাকরি / পরীক্ষার নাম")); form.addView(titleInput)
        form.addView(fieldLabel("রিমাইন্ডারের ধরন")); form.addView(typeSpinner)
        form.addView(fieldLabel("তারিখ")); form.addView(dateButton)
        form.addView(fieldLabel("সময়")); form.addView(timeButton)
        form.addView(fieldLabel("অতিরিক্ত তথ্য")); form.addView(noteInput)
        form.addView(enabledSwitch)
        AlertDialog.Builder(context)
            .setTitle(if (existing == null) "নতুন রিমাইন্ডার" else "রিমাইন্ডার সম্পাদনা")
            .setView(form)
            .setNegativeButton("বাতিল", null)
            .setPositiveButton("সংরক্ষণ", null)
            .create().also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val title = titleInput.text.toString().trim()
                        if (title.isBlank()) {
                            titleInput.error = "নাম লিখুন"
                            return@setOnClickListener
                        }
                        if (selectedTime <= System.currentTimeMillis()) {
                            android.widget.Toast.makeText(context, "ভবিষ্যতের তারিখ ও সময় নির্বাচন করুন", android.widget.Toast.LENGTH_SHORT).show()
                            return@setOnClickListener
                        }
                        val reminder = Reminder(existing?.id ?: System.currentTimeMillis(), title,
                            typeSpinner.selectedItem.toString(), selectedTime, noteInput.text.toString().trim(),
                            enabledSwitch.isChecked, false)
                        ReminderStore.save(context, reminder)
                        ReminderScheduler.schedule(context, reminder)
                        dialog.dismiss()
                        renderList()
                    }
                }
                dialog.show()
            }
    }

    private fun fieldLabel(value: String) = UiKit.text(context, value, 11f, AppColors.muted, true).apply { setPadding(0, 9, 0, 2) }
    private fun dateLabel(time: Long) = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD")).format(Date(time))
    private fun timeLabel(time: Long) = SimpleDateFormat("hh:mm a", Locale("bn", "BD")).format(Date(time))
    private fun actionButton(label: String, color: Int, click: () -> Unit) =
        Button(context).apply {
            text = label; textSize = 10f; isAllCaps = false
            setTextColor(color)
            setOnClickListener { click() }
        }
}
