package com.alibd.jobmate

import android.app.DatePickerDialog
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.util.Calendar

object ProfileFormFields {
    fun add(parent: LinearLayout, context: Context, label: String, hint: String) {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val field = EditText(context).apply {
            this.hint = hint
            textSize = 14f
            setSingleLine(true)
            setPadding(14, 8, 14, 8)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        parent.addView(field, UiKit.params(-1, 50, 5))
        UiKit.addGap(parent, 12)
    }

    fun dropdown(parent: LinearLayout, context: Context, label: String, options: List<String>, prompt: String = "নির্বাচন করুন") {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val spinner = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, listOf(prompt) + options)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setPadding(10, 0, 10, 0)
        }
        parent.addView(spinner, UiKit.params(-1, 50, 5))
        UiKit.addGap(parent, 12)
    }

    fun datePicker(parent: LinearLayout, context: Context, label: String) {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val field = TextView(context).apply {
            text = "দিন / মাস / বছর নির্বাচন করুন"
            textSize = 14f
            setTextColor(AppColors.muted)
            setPadding(14, 15, 14, 15)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            isClickable = true
            isFocusable = true
        }
        field.setOnClickListener {
            val now = Calendar.getInstance()
            DatePickerDialog(context, { _, year, month, day ->
                field.text = "%02d/%02d/%04d".format(day, month + 1, year)
                field.setTextColor(AppColors.ink)
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
        }
        parent.addView(field, UiKit.params(-1, 50, 5))
        UiKit.addGap(parent, 12)
    }
}
