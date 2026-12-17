package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class EducationExperienceForm(private val ctx: Context) : LinearLayout(ctx) {
    private val degrees = listOf("JSC/সমমান", "SSC/সমমান", "HSC/সমমান", "Honours/সমমান", "Masters/সমমান", "Other/সমমান")
    private val groups = listOf("Science", "Humanities", "Business Studies", "General", "Technical", "Other")
    private val boards = listOf("Dhaka", "Chattogram", "Rajshahi", "Cumilla", "Jashore", "Barishal", "Sylhet", "Dinajpur", "Mymensingh", "Madrasah", "Technical", "National University", "Public University", "Private University", "Other")
    private val resultTypes = listOf("GPA", "CGPA", "Division/Class")
    private val years = (2000..2050).map { it.toString() }

    private val degree = spinner(degrees)
    private val group = spinner(groups)
    private val board = spinner(boards)
    private val year = spinner(years)
    private val resultType = spinner(resultTypes)
    private val result = edit("Enter result")
    private val roll = edit("Enter roll number")
    private val registration = edit("Enter registration number")
    private val institute = edit("Enter institute name")
    private val recordsBox = UiKit.vertical(ctx)
    private var editingIndex: Int? = null
    private val records = EducationStore.get(ctx)

    init {
        orientation = VERTICAL
        addView(UiKit.text(ctx, "Education Information", 15f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        field("Exam / Degree", degree)
        field("Group / Subject", group)
        field("Board / University", board)
        field("Passing Year", year)
        field("Result Type", resultType)
        field("Result", result)
        field("Roll Number", roll)
        field("Registration Number", registration)
        field("Institute Name", institute)

        val save = actionButton("Save Education")
        save.setOnClickListener { saveRecord() }
        addView(save, UiKit.params(-1, UiKit.dp(ctx, 48), UiKit.dp(ctx, 4)))
        UiKit.addGap(this, 16)
        addView(UiKit.text(ctx, "Saved Education", 15f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        addView(recordsBox)
        renderRecords()
        UiKit.addGap(this, 18)
        addView(WorkExperienceForm(ctx))
    }

    private fun spinner(options: List<String>) = Spinner(ctx).apply {
        adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, options)
        background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 0), UiKit.dp(ctx, 10), UiKit.dp(ctx, 0))
    }

    private fun edit(hintText: String) = EditText(ctx).apply {
        hint = hintText
        textSize = 14f
        setSingleLine(true)
        setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 8), UiKit.dp(ctx, 14), UiKit.dp(ctx, 8))
        background = UiKit.rounded(AppColors.white, 12, AppColors.border)
    }

    private fun field(label: String, input: View) {
        addView(UiKit.text(ctx, label, 12f, AppColors.ink, true))
        addView(input, UiKit.params(-1, UiKit.dp(ctx, 54), UiKit.dp(ctx, 5)))
        UiKit.addGap(this, 9)
    }

    private fun actionButton(label: String) = UiKit.text(ctx, label, 13f, AppColors.white, true).apply {
        gravity = Gravity.CENTER
        background = UiKit.rounded(AppColors.primary, 12)
        isClickable = true
        isFocusable = true
    }

    fun saveAndValidate(): Boolean {
        if (records.isEmpty()) {
            result.error = "কমপক্ষে একটি শিক্ষাগত যোগ্যতা যোগ করুন"
            result.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            institute.error = "প্রতিষ্ঠানের নাম লিখুন"
            institute.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            return false
        }
        return try {
            EducationStore.save(ctx, records)
            true
        } catch (_: Exception) { false }
    }

    private fun saveRecord() {
        val record = EducationRecord(
            degree.selectedItem.toString(), group.selectedItem.toString(),
            board.selectedItem.toString(), year.selectedItem.toString(),
            resultType.selectedItem.toString(), result.text.toString().trim(),
            roll.text.toString().trim(), registration.text.toString().trim(),
            institute.text.toString().trim()
        )
        if (record.result.isBlank() || record.institute.isBlank()) {
            if (record.result.isBlank()) {
                result.error = "ফলাফল লিখুন"
                result.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            } else {
                result.error = null
                result.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            }
            if (record.institute.isBlank()) {
                institute.error = "প্রতিষ্ঠানের নাম লিখুন"
                institute.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            } else {
                institute.error = null
                institute.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            }
            return
        }
        val index = editingIndex
        if (index == null) records.add(record) else records[index] = record
        EducationStore.save(ctx, records)
        editingIndex = null
        (getChildAt(0) as? TextView)?.text = "Education Information"
        clearFields()
        renderRecords()
        Toast.makeText(ctx, "Education saved", Toast.LENGTH_SHORT).show()
    }

    private fun clearFields() {
        listOf(degree, group, board, year, resultType).forEach { it.setSelection(0) }
        listOf(result, roll, registration, institute).forEach { it.text.clear() }
        (getChildAt(0) as? TextView)?.text = "Education Information"
    }

    private fun loadRecord(index: Int) {
        val item = records[index]
        degree.setSelection(degrees.indexOf(item.degree).coerceAtLeast(0))
        group.setSelection(groups.indexOf(item.group).coerceAtLeast(0))
        board.setSelection(boards.indexOf(item.board).coerceAtLeast(0))
        year.setSelection(years.indexOf(item.passingYear).coerceAtLeast(0))
        resultType.setSelection(resultTypes.indexOf(item.resultType).coerceAtLeast(0))
        result.setText(item.result)
        roll.setText(item.roll)
        registration.setText(item.registration)
        institute.setText(item.institute)
        editingIndex = index
        (getChildAt(0) as? TextView)?.text = "Edit Education"
    }

    private fun renderRecords() {
        recordsBox.removeAllViews()
        if (records.isEmpty()) {
            recordsBox.addView(UiKit.text(ctx, "No education added yet.", 11f, AppColors.muted))
            return
        }
        records.forEachIndexed { index, item ->
            val card = UiKit.card(ctx, 11)
            val top = UiKit.horizontal(ctx)
            top.addView(UiKit.text(ctx, "${item.degree} • ${item.passingYear}", 13f, AppColors.ink, true),
                LayoutParams(0, -2, 1f))
            top.addView(UiKit.text(ctx, "Edit", 11f, AppColors.primary, true).apply {
                setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10))
                minimumHeight = UiKit.dp(ctx, 44)
                gravity = Gravity.CENTER
                isClickable = true
                setOnClickListener { loadRecord(index) }
            })
            top.addView(UiKit.text(ctx, "Delete", 11f, AppColors.orange, true).apply {
                setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10))
                minimumHeight = UiKit.dp(ctx, 44)
                gravity = Gravity.CENTER
                isClickable = true
                setOnClickListener {
                    records.removeAt(index)
                    EducationStore.save(ctx, records)
                    if (editingIndex == index) { editingIndex = null; clearFields() }
                    renderRecords()
                }
            })
            card.addView(top)
            card.addView(UiKit.text(ctx, "${item.institute} • ${item.board} • ${item.resultType}: ${item.result}", 10.5f, AppColors.muted))
            recordsBox.addView(card)
            UiKit.addGap(recordsBox, 7)
        }
    }
}
