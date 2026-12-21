package com.alibd.jobmate

import android.content.Context

enum class AppTab(val label: String, val englishLabel: String, val icon: String) {
    HOME("হোম", "Home", "⌂"),
    JOBS("চাকরি", "Jobs", "▤"),
    SAVED("সংরক্ষিত", "Saved", "♡"),
    NOTICE("নোটিশ", "Notice", "♧"),
    PROFILE("প্রোফাইল", "Profile", "◉");

    fun displayLabel(context: Context): String =
        if (AppPreferences.isEnglish(context)) englishLabel else label
}

enum class ProfileSection(val title: String, val subtitle: String) {
    PERSONAL("ব্যক্তিগত তথ্য", "নাম, জন্মতারিখ ও পরিচয়"),
    CONTACT("যোগাযোগের তথ্য", "মোবাইল নম্বর ও ইমেইল"),
    ADDRESS("ঠিকানার তথ্য", "বর্তমান ও স্থায়ী ঠিকানা"),
    EDUCATION("শিক্ষা ও অভিজ্ঞতা", "শিক্ষাগত যোগ্যতা ও কাজের অভিজ্ঞতা")
}

interface AppNavigator {
    fun openTab(tab: AppTab)
    fun openProfileSection(section: ProfileSection)
    fun openProfileMedia()
    fun openReminders()
    fun openFinance()
    fun openJobPreparation()
    fun openLanguageTools()
    fun openCvResume()
    fun openTools()
    fun openStudyLearning()
    fun openSettings()
    fun openAdminPanel()
    fun logoutAccount()
    fun openHelpFeedback()
    fun openRateApp()
    fun openPrivacySecurity()
    fun openAbout()
    fun openAppUpdate()
    fun openAppVersionInfo()
    fun refreshApp()
}
