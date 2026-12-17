package com.alibd.jobmate
import android.content.Context
import android.widget.LinearLayout
class EducationExperienceForm(context: Context) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        addView(UiKit.text(context, "শিক্ষাগত যোগ্যতা", 15f, AppColors.ink, true))
        UiKit.addGap(this, 8)
        ProfileFormFields.add(this, context, "পরীক্ষা / ডিগ্রি", "SSC / HSC / Honours / Masters")
        ProfileFormFields.add(this, context, "বোর্ড / বিশ্ববিদ্যালয়", "বোর্ড বা বিশ্ববিদ্যালয়ের নাম")
        ProfileFormFields.add(this, context, "বিভাগ / বিষয়", "বিজ্ঞান / মানবিক / ব্যবসায় শিক্ষা")
        ProfileFormFields.add(this, context, "পাসের বছর", "যেমন ২০২৪")
        ProfileFormFields.add(this, context, "ফলাফল / GPA", "ফলাফল লিখুন")
        UiKit.addGap(this, 4)
        addView(UiKit.text(context, "কর্ম অভিজ্ঞতা", 15f, AppColors.ink, true))
        ProfileFormFields.add(this, context, "প্রতিষ্ঠান ও পদ", "প্রতিষ্ঠান / পদবী")
        ProfileFormFields.add(this, context, "অভিজ্ঞতার সময়কাল", "যেমন ২ বছর")
    }
}
