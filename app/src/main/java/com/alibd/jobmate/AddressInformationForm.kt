package com.alibd.jobmate
import android.content.Context
import android.widget.LinearLayout
class AddressInformationForm(context: Context) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        ProfileFormFields.add(this, context, "বর্তমান ঠিকানা", "বাড়ি, সড়ক, এলাকা")
        ProfileFormFields.add(this, context, "বিভাগ", "বিভাগ নির্বাচন করুন")
        ProfileFormFields.add(this, context, "জেলা", "জেলা নির্বাচন করুন")
        ProfileFormFields.add(this, context, "উপজেলা / থানা", "উপজেলা লিখুন")
        ProfileFormFields.add(this, context, "স্থায়ী ঠিকানা", "স্থায়ী ঠিকানা লিখুন")
    }
}
