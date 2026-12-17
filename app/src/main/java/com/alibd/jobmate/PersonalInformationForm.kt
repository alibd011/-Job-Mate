package com.alibd.jobmate

import android.content.Context
import android.widget.LinearLayout

class PersonalInformationForm(context: Context) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        ProfileFormFields.add(this, context, "পূর্ণ নাম", "বাংলায় পূর্ণ নাম লিখুন")
        ProfileFormFields.add(this, context, "পিতার নাম", "পিতার নাম")
        ProfileFormFields.add(this, context, "মাতার নাম", "মাতার নাম")
        ProfileFormFields.datePicker(this, context, "জন্মতারিখ")
        ProfileFormFields.add(this, context, "জাতীয় পরিচয়পত্র / জন্মনিবন্ধন", "নম্বর লিখুন")
        ProfileFormFields.dropdown(this, context, "লিঙ্গ", listOf("পুরুষ", "মহিলা", "অন্যান্য"))
    }
}
