package com.alibd.jobmate

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Switch
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object ReminderEditor {
    fun show(context: Context, existing: Reminder?, initialType: String? = null, onSaved: () -> Unit) {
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
        typeSpinner.setSelection(types.indexOf(existing?.type ?: initialType).coerceAtLeast(0))
        val noteInput = EditText(context).apply { hint = "নোট (ঐচ্ছিক)"; setText(existing?.note.orEmpty()); textSize = 14f }
        val enabledSwitch = Switch(context).apply { text = "নোটিফিকেশন চালু"; isChecked = existing?.enabled ?: true }
        val dateButton = Button(context).apply { text = dateLabel(selectedTime) }
        val timeButton = Button(context).apply { text = timeLabel(selectedTime) }
        dateButton.setOnClickListener {
            val c = Calendar.getInstance().apply { timeInMillis = selectedTime }
            DatePickerDialog(context, { _, year, month, day ->
                selectedTime = Calendar.getInstance().apply {
                    timeInMillis = selectedTime
                    set(Calendar.YEAR, year); set(Calendar.MONTH, month); set(Calendar.DAY_OF_MONTH, day)
                }.timeInMillis
                dateButton.text = dateLabel(selectedTime)
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }
        timeButton.setOnClickListener {
            val c = Calendar.getInstance().apply { timeInMillis = selectedTime }
            TimePickerDialog(context, { _, hour, minute ->
                selectedTime = Calendar.getInstance().apply {
                    timeInMillis = selectedTime
                    set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0)
                }.timeInMillis
                timeButton.text = timeLabel(selectedTime)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
        }
        form.addView(fieldLabel(context, "চাকরি / পরীক্ষার নাম")); form.addView(titleInput)
        form.addView(fieldLabel(context, "রিমাইন্ডারের ধরন")); form.addView(typeSpinner)
        form.addView(fieldLabel(context, "তারিখ")); form.addView(dateButton)
        form.addView(fieldLabel(context, "সময়")); form.addView(timeButton)
        form.addView(fieldLabel(context, "অতিরিক্ত তথ্য")); form.addView(noteInput)
        form.addView(enabledSwitch)
        val dialog = AlertDialog.Builder(context)
            .setTitle(if (existing == null) "নতুন রিমাইন্ডার" else "রিমাইন্ডার সম্পাদনা")
            .setView(form).setNegativeButton("বাতিল", null).setPositiveButton("সংরক্ষণ", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = titleInput.text.toString().trim()
                if (title.isBlank()) { titleInput.error = "নাম লিখুন"; return@setOnClickListener }
                if (selectedTime <= System.currentTimeMillis()) {
                    Toast.makeText(context, "ভবিষ্যতের তারিখ ও সময় নির্বাচন করুন", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val reminder = Reminder(existing?.id ?: System.currentTimeMillis(), title,
                    typeSpinner.selectedItem.toString(), selectedTime, noteInput.text.toString().trim(),
                    enabledSwitch.isChecked, false)
                ReminderStore.save(context, reminder)
                ReminderScheduler.schedule(context, reminder)
                dialog.dismiss()
                onSaved()
            }
        }
        dialog.show()
    }

    private fun fieldLabel(context: Context, value: String) =
        UiKit.text(context, value, 11f, AppColors.muted, true).apply { setPadding(0, 9, 0, 2) }
    private fun dateLabel(time: Long) = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD")).format(Date(time))
    private fun timeLabel(time: Long) = SimpleDateFormat("hh:mm a", Locale("bn", "BD")).format(Date(time))
}
