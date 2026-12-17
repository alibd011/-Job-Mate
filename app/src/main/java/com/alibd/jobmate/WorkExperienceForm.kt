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

class WorkExperienceForm(private val ctx: Context) : LinearLayout(ctx) {
    private val company = edit("Enter company / organization")
    private val designation = edit("Enter designation / job title")
    private val joiningDate = dateField("Select joining date")
    private val leavingDate = dateField("Select leaving date")
    private val current = CheckBox(ctx).apply {
        text = "Currently Working Here"
        textSize = 12f
        setTextColor(AppColors.ink)
        setOnCheckedChangeListener { _, checked ->
            leavingDate.isEnabled = !checked
            if (checked) leavingDate.text.clear()
        }
    }
    private val responsibilities = EditText(ctx).apply {
        hint = "Describe your responsibilities"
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
        addView(UiKit.text(ctx, "Work Experience", 15f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        field("Company / Organization", company)
        field("Designation / Job Title", designation)
        field("Joining Date", joiningDate)
        field("Leaving Date", leavingDate)
        addView(current)
        UiKit.addGap(this, 8)
        field("Responsibilities", responsibilities)
        val save = actionButton("Save Experience")
        save.setOnClickListener { saveRecord() }
        addView(save, UiKit.params(-1, UiKit.dp(ctx, 50), UiKit.dp(ctx, 4)))
        UiKit.addGap(this, 14)
        addView(UiKit.text(ctx, "Saved Experience", 14f, AppColors.ink, true))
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
            Toast.makeText(ctx, "Enter company, designation and required dates", Toast.LENGTH_SHORT).show()
            return
        }
        val index = editingIndex
        if (index == null) records.add(item) else records[index] = item
        WorkExperienceStore.save(ctx, records)
        editingIndex = null
        clearFields()
        renderRecords()
        Toast.makeText(ctx, "Work experience saved", Toast.LENGTH_SHORT).show()
    }

    private fun clearFields() {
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
            recordsBox.addView(UiKit.text(ctx, "No work experience added yet.", 11f, AppColors.muted))
            return
        }
        records.forEachIndexed { index, item ->
            val card = UiKit.card(ctx, 11)
            val top = UiKit.horizontal(ctx)
            top.addView(UiKit.text(ctx, item.designation, 13f, AppColors.ink, true), LayoutParams(0, -2, 1f))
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
                    WorkExperienceStore.save(ctx, records)
                    if (editingIndex == index) { editingIndex = null; clearFields() }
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
