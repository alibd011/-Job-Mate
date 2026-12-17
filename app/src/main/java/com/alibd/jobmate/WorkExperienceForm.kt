package com.alibd.jobmate

import android.app.DatePickerDialog
import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale

class WorkExperienceForm(private val ctx: Context) : LinearLayout(ctx) {
    private val company = edit("প্রতিষ্ঠানের নাম লিখুন")
    private val designation = edit("পদবী লিখুন")
    private val joiningDate = dateField("যোগদানের তারিখ নির্বাচন করুন")
    private val leavingDate = dateField("চাকরি ছাড়ার তারিখ নির্বাচন করুন")
    private val current = CheckBox(ctx).apply {
        text = "এখনো এখানে কর্মরত"
        textSize = 12f
        setTextColor(AppColors.ink)
        setOnCheckedChangeListener { _, checked ->
            leavingDate.isEnabled = !checked
            if (checked) leavingDate.text.clear()
        }
    }
    private val responsibilities = EditText(ctx).apply {
        hint = "আপনার দায়িত্বের বিবরণ লিখুন"
        textSize = 13f
        minLines = 3
        maxLines = 5
        gravity = Gravity.TOP
        setPadding(14, 10, 14, 10)
        background = UiKit.rounded(AppColors.white, 12, AppColors.border)
    }
    private val recordsBox = UiKit.vertical(ctx)
    private val records = WorkExperienceStore.get(ctx)
    private var editingIndex: Int? = null

    init {
        orientation = VERTICAL
        addView(UiKit.text(ctx, "কর্ম-অভিজ্ঞতা", 15f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        field("প্রতিষ্ঠানের নাম", company)
        field("পদবী", designation)
        field("যোগদানের তারিখ", joiningDate)
        field("চাকরি ছাড়ার তারিখ", leavingDate)
        addView(current)
        UiKit.addGap(this, 8)
        field("দায়িত্বের বিবরণ", responsibilities)
        val save = actionButton("অভিজ্ঞতা সংরক্ষণ করুন")
        save.setOnClickListener { saveRecord() }
        addView(save, UiKit.params(-1, UiKit.dp(ctx, 50), UiKit.dp(ctx, 4)))
        UiKit.addGap(this, 14)
        addView(UiKit.text(ctx, "সংরক্ষিত কর্ম-অভিজ্ঞতা", 14f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        addView(recordsBox)
        renderRecords()
    }

    private fun edit(hintText: String) = EditText(ctx).apply {
        hint = hintText
        textSize = 14f
        setSingleLine(true)
        setPadding(14, 8, 14, 8)
        background = UiKit.rounded(AppColors.white, 12, AppColors.border)
    }

    private fun dateField(hintText: String) = EditText(ctx).apply {
        hint = hintText
        textSize = 14f
        isFocusable = false
        isClickable = true
        setPadding(14, 8, 14, 8)
        background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(ctx, { _, y, m, d ->
                setText(String.format("%02d/%02d/%04d", d, m + 1, y))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun field(label: String, input: View) {
        addView(UiKit.text(ctx, label, 12f, AppColors.ink, true))
        addView(input, UiKit.params(-1, if (input === responsibilities) -2 else 46, 5))
        UiKit.addGap(this, 8)
    }

    private fun actionButton(label: String) = UiKit.text(ctx, label, 13f, AppColors.white, true).apply {
        gravity = Gravity.CENTER
        background = UiKit.rounded(AppColors.primary, 12)
        isClickable = true
        isFocusable = true
    }

    private fun saveRecord() {
        val item = WorkExperience(
            company.text.toString().trim(),
            designation.text.toString().trim(),
            joiningDate.text.toString().trim(),
            leavingDate.text.toString().trim(),
            current.isChecked,
            responsibilities.text.toString().trim()
        )
        if (item.company.isBlank() || item.designation.isBlank() || item.joiningDate.isBlank() ||
            (!item.currentlyWorking && item.leavingDate.isBlank())) {
            Toast.makeText(ctx, "প্রতিষ্ঠান, পদবী ও প্রয়োজনীয় তারিখ দিন", Toast.LENGTH_SHORT).show()
            return
        }
        if (!item.currentlyWorking && !isValidDateRange(item.joiningDate, item.leavingDate)) {
            Toast.makeText(ctx, "চাকরি ছাড়ার তারিখ যোগদানের তারিখের পরে হতে হবে", Toast.LENGTH_SHORT).show()
            return
        }
        val index = editingIndex
        if (index == null) records.add(item) else records[index] = item
        WorkExperienceStore.save(ctx, records)
        editingIndex = null
        clearFields()
        renderRecords()
        Toast.makeText(ctx, "কর্ম-অভিজ্ঞতা সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun isValidDateRange(start: String, end: String): Boolean {
        return try {
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }
            val startDate = format.parse(start) ?: return false
            val endDate = format.parse(end) ?: return false
            !endDate.before(startDate)
        } catch (_: Exception) {
            false
        }
    }

    private fun clearFields() {
        editingIndex = null
        company.text.clear()
        designation.text.clear()
        joiningDate.text.clear()
        leavingDate.text.clear()
        current.isChecked = false
        responsibilities.text.clear()
    }

    private fun loadRecord(index: Int) {
        val item = records[index]
        company.setText(item.company)
        designation.setText(item.designation)
        joiningDate.setText(item.joiningDate)
        leavingDate.setText(item.leavingDate)
        current.isChecked = item.currentlyWorking
        responsibilities.setText(item.responsibilities)
        editingIndex = index
    }

    private fun renderRecords() {
        recordsBox.removeAllViews()
        if (records.isEmpty()) {
            recordsBox.addView(UiKit.text(ctx, "এখনো কোনো কর্ম-অভিজ্ঞতা যোগ করা হয়নি।", 11f, AppColors.muted))
            return
        }
        records.forEachIndexed { index, item ->
            val card = UiKit.card(ctx, 11)
            val top = UiKit.horizontal(ctx)
            top.addView(UiKit.text(ctx, item.designation, 13f, AppColors.ink, true), LayoutParams(0, -2, 1f))
            top.addView(UiKit.text(ctx, "সম্পাদনা", 11f, AppColors.primary, true).apply {
                setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10))
                minimumHeight = UiKit.dp(ctx, 44)
                gravity = Gravity.CENTER
                isClickable = true
                setOnClickListener { loadRecord(index) }
            })
            top.addView(UiKit.text(ctx, "মুছুন", 11f, AppColors.orange, true).apply {
                setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10))
                minimumHeight = UiKit.dp(ctx, 44)
                gravity = Gravity.CENTER
                isClickable = true
                setOnClickListener {
                    records.removeAt(index)
                    WorkExperienceStore.save(ctx, records)
                    when {
                        editingIndex == index -> { editingIndex = null; clearFields() }
                        editingIndex != null && editingIndex!! > index -> editingIndex = editingIndex!! - 1
                    }
                    renderRecords()
                }
            })
            card.addView(top)
            val period = if (item.currentlyWorking) "${item.joiningDate} – Present" else "${item.joiningDate} – ${item.leavingDate}"
            card.addView(UiKit.text(ctx, "${item.company} • $period", 10.5f, AppColors.muted))
            if (item.responsibilities.isNotBlank()) card.addView(UiKit.text(ctx, item.responsibilities, 10.5f, AppColors.muted))
            recordsBox.addView(card)
            UiKit.addGap(recordsBox, 7)
        }
    }
}
