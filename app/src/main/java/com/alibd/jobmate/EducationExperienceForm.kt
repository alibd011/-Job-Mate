package com.alibd.jobmate

import android.content.Context
import android.widget.LinearLayout

class EducationExperienceForm(context: Context) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        addView(UiKit.text(context, "শিক্ষাগত যোগ্যতা", 15f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        ProfileFormFields.dropdown(this, context, "পরীক্ষা / ডিগ্রি", listOf(
            "JSC / সমমান", "SSC / সমমান", "HSC / সমমান", "ডিপ্লোমা", "Honours", "Masters", "অন্যান্য"
        ))
        ProfileFormFields.dropdown(this, context, "বোর্ড / বিশ্ববিদ্যালয়", listOf(
            "ঢাকা", "চট্টগ্রাম", "রাজশাহী", "কুমিল্লা", "যশোর", "বরিশাল",
            "সিলেট", "দিনাজপুর", "ময়মনসিংহ", "মাদ্রাসা", "কারিগরি",
            "জাতীয় বিশ্ববিদ্যালয়", "পাবলিক বিশ্ববিদ্যালয়", "প্রাইভেট বিশ্ববিদ্যালয়", "অন্যান্য"
        ))
        ProfileFormFields.dropdown(this, context, "বিভাগ / বিষয়", listOf(
            "বিজ্ঞান", "মানবিক", "ব্যবসায় শিক্ষা", "সাধারণ", "কারিগরি", "অন্যান্য"
        ))
        ProfileFormFields.dropdown(this, context, "পাসের বছর", (2000..2050).map { it.toString() })
        ProfileFormFields.add(this, context, "ফলাফল / GPA", "ফলাফল লিখুন")
        UiKit.addGap(this, 4)
        addView(UiKit.text(context, "কর্ম অভিজ্ঞতা", 15f, AppColors.ink, true))
        ProfileFormFields.add(this, context, "প্রতিষ্ঠান ও পদ", "প্রতিষ্ঠান / পদবী")
        ProfileFormFields.add(this, context, "অভিজ্ঞতার সময়কাল", "যেমন ২ বছর")
    }
}
