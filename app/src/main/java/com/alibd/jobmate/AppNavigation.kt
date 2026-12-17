package com.alibd.jobmate

enum class AppTab(val label: String, val icon: String) {
    HOME("হোম", "⌂"), JOBS("চাকরি", "▤"), SAVED("সংরক্ষিত", "♡"),
    NOTICE("নোটিশ", "♧"), PROFILE("প্রোফাইল", "◉")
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
    fun openReminders()
}
