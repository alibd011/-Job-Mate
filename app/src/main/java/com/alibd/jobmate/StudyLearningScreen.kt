package com.alibd.jobmate

import android.content.Context
import android.view.View
import android.widget.LinearLayout

class StudyLearningScreen(private val context: Context, private val close: () -> Unit) {
    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(16, 18, 16, 20) }
        page.addView(UiKit.text(context, "Study & Learning", 22f, AppColors.ink, true))
        page.addView(UiKit.text(context, "পড়াশোনা ও নতুন বিষয় শেখার জায়গা", 11f, AppColors.muted))
        UiKit.addGap(page, 16)

        val sections = listOf(
            Triple("বই ও PDF", "বিভিন্ন বিষয়ের বই এবং PDF পড়ুন", "▤"),
            Triple("সাধারণ জ্ঞান", "বাংলাদেশ ও আন্তর্জাতিক বিষয়াবলি", "◎"),
            Triple("বাংলা ও ইংরেজি", "ভাষা শেখার পাঠ ও অনুশীলন", "文"),
            Triple("গণিত", "মৌলিক গণিত ও সমাধানসহ পাঠ", "＋"),
            Triple("কম্পিউটার ও ICT", "কম্পিউটার, প্রযুক্তি ও ICT বিষয়", "▦"),
            Triple("স্টাডি নোট", "বিষয়ভিত্তিক নোট গুছিয়ে পড়ুন", "✎"),
            Triple("আজকের শেখা", "প্রতিদিন নতুন একটি বিষয় শিখুন", "☼")
        )
        sections.forEach { (title, subtitle, icon) ->
            page.addView(UiKit.actionRow(context, title, subtitle, icon) { })
            UiKit.addGap(page, 9)
        }
        page.addView(UiKit.text(context, "পাঠ্যবস্তু যোগ হলে এই বিভাগগুলো থেকে পড়া যাবে।", 10f, AppColors.muted))
        UiKit.addGap(page, 16)
        page.addView(UiKit.text(context, "←  হোমে ফিরুন", 12f, AppColors.green, true).apply {
            setOnClickListener { close() }
        })
        return UiKit.scroll(context, page)
    }
}
