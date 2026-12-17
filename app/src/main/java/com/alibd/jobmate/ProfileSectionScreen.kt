package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class ProfileSectionScreen(context: Context, section: ProfileSection) : LinearLayout(context) {
    init {
        orientation = VERTICAL
        setPadding(20, 28, 20, 20)
        setBackgroundColor(AppColors.background)
        addView(UiKit.text(context, "‹   প্রোফাইলে ফিরুন", 14f, AppColors.primary, true).apply {
            setOnClickListener { (parent as? android.view.ViewGroup)?.let { (it.parent as? android.view.ViewGroup)?.removeView(it) } }
        })
        UiKit.addGap(this, 20)
        addView(UiKit.sectionTitle(context, section.title, section.subtitle))
        UiKit.addGap(this, 16)
        when (section) {
            ProfileSection.PERSONAL -> PersonalInformationForm(context).also { addView(it) }
            ProfileSection.CONTACT -> ContactInformationForm(context).also { addView(it) }
            ProfileSection.ADDRESS -> AddressInformationForm(context).also { addView(it) }
            ProfileSection.EDUCATION -> EducationExperienceForm(context).also { addView(it) }
        }
        UiKit.addGap(this, 20)
        addView(UiKit.text(context, "সংরক্ষণ করুন", 14f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            setPadding(18, 14, 18, 14)
            background = UiKit.rounded(AppColors.primary, 14)
        })
    }
}
