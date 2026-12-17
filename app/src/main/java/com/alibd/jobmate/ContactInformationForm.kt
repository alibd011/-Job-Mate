package com.alibd.jobmate

import android.content.Context
import android.widget.LinearLayout

class ContactInformationForm(context: Context) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        ProfileFormFields.add(this, context, "মোবাইল নম্বর", "01XXXXXXXXX")
        ProfileFormFields.add(this, context, "ইমেইল", "example@email.com")
        ProfileFormFields.add(this, context, "বিকল্প মোবাইল", "01XXXXXXXXX")
    }
}
