package com.alibd.jobmate

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar

class PersonalInformationForm(private val formContext: Context) : LinearLayout(formContext) {
    private val englishName = field("Full Name (English)", "Enter full name in English")
    private val banglaName = field("Full Name (Bangla)", "বাংলায় পূর্ণ নাম লিখুন")
    private val fatherNameField = field("Father's Name", "Enter father's full name")
    private val motherNameField = field("Mother's Name", "Enter mother's full name")
    private val detailsGroup = LinearLayout(formContext).apply {
        orientation = VERTICAL
        setPadding(UiKit.dp(formContext, 12), UiKit.dp(formContext, 12), UiKit.dp(formContext, 12), UiKit.dp(formContext, 4))
        background = UiKit.rounded(AppColors.white, 14, AppColors.border)
    }
    private val dobField = dateField()
    private val genderField = dropdown("Gender", listOf("Male", "Female", "Other"))
    private val maritalField = dropdown("Marital Status", listOf("Unmarried", "Married", "Divorced", "Widow", "Widower"))
    private val nationalityField = dropdown("Nationality", listOf("Bangladeshi"), "Bangladeshi")
    private val religionField = dropdown("Religion", listOf("Islam", "Hinduism", "Buddhism", "Christianity", "Other"))
    private val bloodField = dropdown("Blood Group", listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"))
    private val nidField = field("NID Number", "Enter NID number", InputType.TYPE_CLASS_NUMBER)
    private val birthRegistrationField = field("Birth Registration Number", "Enter birth registration number", InputType.TYPE_CLASS_NUMBER)
    private val passportField = field("Passport Number (Optional)", "Enter passport number")

    init {
        orientation = VERTICAL
        val saved = PersonalInformationStore.get(formContext)
        englishName.setText(saved.fullNameEnglish)
        banglaName.setText(saved.fullNameBangla)
        fatherNameField.setText(saved.fatherName)
        motherNameField.setText(saved.motherName)
        dobField.text = saved.dateOfBirth.ifBlank { chooseDateLabel() }
        dobField.setTextColor(if (saved.dateOfBirth.isBlank()) AppColors.muted else AppColors.ink)
        setChoice(genderField, saved.gender)
        setChoice(maritalField, saved.maritalStatus)
        setChoice(nationalityField, saved.nationality.ifBlank { "Bangladeshi" })
        setChoice(religionField, saved.religion)
        setChoice(bloodField, saved.bloodGroup)
        nidField.setText(saved.nidNumber)
        birthRegistrationField.setText(saved.birthRegistrationNumber)
        passportField.setText(saved.passportNumber)
    }

    fun save(): Boolean {
        val required = listOf(
            englishName to "ইংরেজি নাম লিখুন",
            fatherNameField to "পিতার নাম লিখুন",
            motherNameField to "মাতার নাম লিখুন"
        )
        var valid = true
        required.forEach { (input, message) ->
            if (input.text.toString().trim().isBlank()) {
                input.error = message
                input.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
                valid = false
            } else {
                input.error = null
                input.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            }
        }
        if (dobField.text.toString() == chooseDateLabel()) {
            dobField.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            dobField.contentDescription = "জন্ম তারিখ নির্বাচন করুন"
            valid = false
        } else dobField.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        if (selected(genderField).isBlank()) {
            genderField.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            valid = false
        } else genderField.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        if (!valid) return false
        return try {
        PersonalInformationStore.save(formContext, PersonalInformation(
            fullNameEnglish = englishName.text.toString().trim(),
            fullNameBangla = banglaName.text.toString().trim(),
            fatherName = fatherNameField.text.toString().trim(),
            motherName = motherNameField.text.toString().trim(),
            dateOfBirth = if (dobField.text.toString() == chooseDateLabel()) "" else dobField.text.toString(),
            gender = selected(genderField),
            maritalStatus = selected(maritalField),
            nationality = selected(nationalityField).ifBlank { "Bangladeshi" },
            religion = selected(religionField),
            bloodGroup = selected(bloodField),
            nidNumber = nidField.text.toString().trim(),
            birthRegistrationNumber = birthRegistrationField.text.toString().trim(),
            passportNumber = passportField.text.toString().trim()
        ))
        true
        } catch (_: Exception) {
            false
        }
    }

    private fun chooseDateLabel() = if (AppPreferences.isEnglish(formContext)) "Choose date" else "নির্বাচন করুন"

    private fun field(label: String, hintText: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText {
        addView(UiKit.text(formContext, label, 12f, AppColors.ink, true))
        val input = EditText(formContext).apply {
            hint = hintText
            inputType = type
            textSize = 14f
            setSingleLine(true)
            setPadding(UiKit.dp(formContext, 14), UiKit.dp(formContext, 8), UiKit.dp(formContext, 14), UiKit.dp(formContext, 8))
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        addView(input, UiKit.params(-1, UiKit.dp(formContext, 54), UiKit.dp(formContext, 5)))
        UiKit.addGap(this, 10)
        return input
    }

    private fun dropdown(label: String, options: List<String>, selectedDefault: String = ""): TextView {
        val target = detailsGroup
        target.addView(UiKit.text(formContext, label, 12f, AppColors.ink, true))
        val value = TextView(formContext).apply {
            text = selectedDefault.ifBlank { chooseDateLabel() }
            textSize = 14f
            setTextColor(if (selectedDefault.isBlank()) AppColors.muted else AppColors.ink)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(formContext, 14), UiKit.dp(formContext, 12), UiKit.dp(formContext, 14), UiKit.dp(formContext, 12))
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                AlertDialog.Builder(formContext)
                    .setTitle(label)
                    .setItems(options.toTypedArray()) { _, which ->
                        text = options[which]
                        setTextColor(AppColors.ink)
                    }
                    .setNegativeButton(if (AppPreferences.isEnglish(formContext)) "Cancel" else "বাতিল", null)
                    .show()
            }
        }
        target.addView(value, UiKit.params(-1, UiKit.dp(formContext, 50), UiKit.dp(formContext, 5)))
        UiKit.addGap(target, 10)
        return value
    }

    private fun dateField(): TextView {
        addView(detailsGroup, UiKit.params(-1, -2, 0))
        detailsGroup.addView(UiKit.text(formContext,
            if (AppPreferences.isEnglish(formContext)) "Date of Birth" else "জন্ম তারিখ",
            12f, AppColors.ink, true))
        val value = TextView(formContext).apply {
            text = chooseDateLabel()
            textSize = 14f
            setTextColor(AppColors.muted)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(formContext, 14), UiKit.dp(formContext, 12), UiKit.dp(formContext, 14), UiKit.dp(formContext, 12))
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            isClickable = true
            isFocusable = true
        }
        value.setOnClickListener {
            val now = Calendar.getInstance()
            DatePickerDialog(formContext, { _, year, month, day ->
                value.text = "%02d/%02d/%04d".format(day, month + 1, year)
                value.setTextColor(AppColors.ink)
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).apply {
                datePicker.maxDate = System.currentTimeMillis()
            }.show()
        }
        detailsGroup.addView(value, UiKit.params(-1, UiKit.dp(formContext, 50), UiKit.dp(formContext, 5)))
        UiKit.addGap(detailsGroup, 10)
        return value
    }

    private fun selected(value: TextView): String =
        value.text.toString().takeUnless { it == chooseDateLabel() }.orEmpty()

    private fun setChoice(view: TextView, value: String) {
        if (value.isNotBlank()) {
            view.text = value
            view.setTextColor(AppColors.ink)
        }
    }
}
