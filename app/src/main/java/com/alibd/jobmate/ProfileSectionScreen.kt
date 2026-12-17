package com.alibd.jobmate

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

class ProfileSectionScreen(
    context: Context,
    section: ProfileSection,
    onClose: () -> Unit
) : LinearLayout(context) {
    private var personalForm: PersonalInformationForm? = null
    private var contactForm: ContactInformationForm? = null
    private var addressForm: AddressInformationForm? = null

    init {
        orientation = VERTICAL
        setPadding(18, 18, 18, 16)
        setBackgroundColor(AppColors.background)

        addView(UiKit.text(context, "‹   প্রোফাইলে ফিরুন", 14f, AppColors.primary, true).apply {
            setPadding(2, 8, 2, 8)
            setOnClickListener { onClose() }
        })

        val scroll = ScrollView(context).apply { isFillViewport = true }
        val body = UiKit.vertical(context)
        UiKit.addGap(body, 12)
        body.addView(UiKit.sectionTitle(context, section.title, section.subtitle))
        UiKit.addGap(body, 16)
        when (section) {
            ProfileSection.PERSONAL -> {
                personalForm = PersonalInformationForm(context)
                body.addView(personalForm)
            }
            ProfileSection.CONTACT -> {
                contactForm = ContactInformationForm(context)
                body.addView(contactForm)
            }
            ProfileSection.ADDRESS -> {\n                addressForm = AddressInformationForm(context)\n                body.addView(addressForm)\n            }
            ProfileSection.EDUCATION -> body.addView(EducationExperienceForm(context))
        }
        UiKit.addGap(body, 20)
        scroll.addView(body)
        addView(scroll, LayoutParams(-1, 0, 1f))

        val save = UiKit.text(context, "সংরক্ষণ করুন", 14f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            setPadding(18, 14, 18, 14)
            background = UiKit.rounded(AppColors.primary, 14)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                when (section) {
                    ProfileSection.PERSONAL -> {
                        personalForm?.save()
                        Toast.makeText(context, "Personal information saved securely on this device", Toast.LENGTH_SHORT).show()
                    }
                    ProfileSection.CONTACT -> {
                        if (contactForm?.save() == true) {
                            Toast.makeText(context, "Contact information saved on this device", Toast.LENGTH_SHORT).show()
                        }
                    }
                    ProfileSection.ADDRESS -> {\n                        if (addressForm?.save() == true) {\n                            Toast.makeText(context, "Address information saved on this device", Toast.LENGTH_SHORT).show()\n                        }\n                    }\n                    ProfileSection.EDUCATION -> Toast.makeText(context, "এই UI সংস্করণে তথ্য সংরক্ষণ এখনো যুক্ত হয়নি", Toast.LENGTH_SHORT).show()
                }
            }
        }
        UiKit.addGap(this, 10)
        addView(save, LayoutParams(-1, -2))
    }
}
