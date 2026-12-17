package com.alibd.jobmate

import android.content.Context
import android.text.InputType
import android.util.Patterns
import android.widget.EditText
import android.widget.LinearLayout

class ContactInformationForm(private val formContext: Context) : LinearLayout(formContext) {
    private val mobileField = field("Mobile Number", "Enter mobile number", InputType.TYPE_CLASS_PHONE)
    private val emailField = field("Email Address", "Enter email address", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)

    init {
        orientation = VERTICAL
        val saved = ContactInformationStore.get(formContext)
        mobileField.setText(saved.mobileNumber)
        emailField.setText(saved.emailAddress)
    }

    fun save(): Boolean {
        val mobile = mobileField.text.toString().trim()
        val email = emailField.text.toString().trim()
        var valid = true
        if (mobile.isNotBlank() && mobile.filter { it.isDigit() }.length !in 10..15) {
            mobileField.error = "সঠিক মোবাইল নম্বর লিখুন"
            mobileField.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            valid = false
        } else {
            mobileField.error = null
            mobileField.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        if (email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailField.error = "সঠিক ইমেইল ঠিকানা লিখুন"
            emailField.background = UiKit.rounded(AppColors.white, 12, 0xFFD93025.toInt())
            valid = false
        } else {
            emailField.error = null
            emailField.background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        if (!valid) return false
        return try {
            ContactInformationStore.save(formContext, ContactInformation(mobile, email))
            true
        } catch (_: Exception) { false }
    }

    private fun field(label: String, hintText: String, type: Int): EditText {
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
        UiKit.addGap(this, 12)
        return input
    }
}
