package com.alibd.jobmate

import android.app.DatePickerDialog
import android.content.Context
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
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
        dobField.text = saved.dateOfBirth.ifBlank { "Select date of birth" }
        if (saved.dateOfBirth.isNotBlank()) dobField.setTextColor(AppColors.ink)
        setSpinner(genderField, saved.gender)
        setSpinner(maritalField, saved.maritalStatus)
        setSpinner(nationalityField, saved.nationality)
        setSpinner(religionField, saved.religion)
        setSpinner(bloodField, saved.bloodGroup)
        nidField.setText(saved.nidNumber)
        birthRegistrationField.setText(saved.birthRegistrationNumber)
        passportField.setText(saved.passportNumber)
    }

    fun save(): Boolean {
        PersonalInformationStore.save(formContext, PersonalInformation(
            fullNameEnglish = englishName.text.toString().trim(),
            fullNameBangla = banglaName.text.toString().trim(),
            fatherName = fatherNameField.text.toString().trim(),
            motherName = motherNameField.text.toString().trim(),
            dateOfBirth = if (dobField.text.toString() == "Select date of birth") "" else dobField.text.toString(),
            gender = selected(genderField),
            maritalStatus = selected(maritalField),
            nationality = selected(nationalityField).ifBlank { "Bangladeshi" },
            religion = selected(religionField),
            bloodGroup = selected(bloodField),
            nidNumber = nidField.text.toString().trim(),
            birthRegistrationNumber = birthRegistrationField.text.toString().trim(),
            passportNumber = passportField.text.toString().trim()
        ))
        return true
    }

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

    private fun dropdown(label: String, options: List<String>, selectedDefault: String = ""): Spinner {
        val target = if (label in listOf("Gender", "Marital Status", "Nationality", "Religion", "Blood Group")) detailsGroup else this
        target.addView(UiKit.text(formContext, label, 12f, AppColors.ink, true))
        val choices = if (selectedDefault.isNotBlank()) options else listOf("Select") + options
        val spinner = Spinner(formContext).apply {
            adapter = ArrayAdapter(formContext, android.R.layout.simple_spinner_dropdown_item, choices)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setPadding(UiKit.dp(formContext, 10), UiKit.dp(formContext, 0), UiKit.dp(formContext, 10), UiKit.dp(formContext, 0))
        }
        target.addView(spinner, UiKit.params(-1, 48, 5))
        UiKit.addGap(target, 10)
        return spinner
    }

    private fun dateField(): TextView {
        addView(detailsGroup, UiKit.params(-1, -2, 0))
        detailsGroup.addView(UiKit.text(formContext, "Date of Birth", 12f, AppColors.ink, true))
        val value = TextView(formContext).apply {
            text = "Select date of birth"
            textSize = 14f
            setTextColor(AppColors.muted)
            setPadding(UiKit.dp(formContext, 14), UiKit.dp(formContext, 14), UiKit.dp(formContext, 14), UiKit.dp(formContext, 14))
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            isClickable = true
            isFocusable = true
        }
        value.setOnClickListener {
            val now = Calendar.getInstance()
            DatePickerDialog(formContext, { _, year, month, day ->
                value.text = "%02d/%02d/%04d".format(day, month + 1, year)
                value.setTextColor(AppColors.ink)
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
        }
        detailsGroup.addView(value, UiKit.params(-1, 48, 5))
        UiKit.addGap(detailsGroup, 10)
        return value
    }

    private fun selected(spinner: Spinner): String =
        if (spinner.selectedItemPosition < 0) "" else spinner.selectedItem.toString().let { if (it == "Select") "" else it }

    private fun setSpinner(spinner: Spinner, value: String) {
        if (value.isBlank()) return
        for (index in 0 until spinner.count) {
            if (spinner.getItemAtPosition(index).toString() == value) {
                spinner.setSelection(index)
                return
            }
        }
    }
}
