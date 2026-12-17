package com.alibd.jobmate

import android.content.Context
import android.widget.LinearLayout

class AddressInformationForm(context: Context) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        ProfileFormFields.add(this, context, "বর্তমান ঠিকানা", "বাড়ি, সড়ক, এলাকা")
        ProfileFormFields.dropdown(this, context, "বিভাগ", listOf("ঢাকা", "চট্টগ্রাম", "রাজশাহী", "খুলনা", "বরিশাল", "সিলেট", "রংপুর", "ময়মনসিংহ"))
        ProfileFormFields.dropdown(this, context, "জেলা", listOf(
            "ঢাকা", "গাজীপুর", "নারায়ণগঞ্জ", "টাঙ্গাইল", "কুমিল্লা", "চট্টগ্রাম", "কক্সবাজার",
            "রাজশাহী", "বগুড়া", "পাবনা", "খুলনা", "যশোর", "বরিশাল", "পটুয়াখালী",
            "সিলেট", "মৌলভীবাজার", "রংপুর", "দিনাজপুর", "ময়মনসিংহ", "জামালপুর"
        ))
        ProfileFormFields.add(this, context, "উপজেলা / থানা", "উপজেলা লিখুন")
        ProfileFormFields.add(this, context, "স্থায়ী ঠিকানা", "স্থায়ী ঠিকানা লিখুন")
    }
}
