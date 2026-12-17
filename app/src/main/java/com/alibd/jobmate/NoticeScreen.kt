package com.alibd.jobmate

import android.content.Context
import android.view.View

class NoticeScreen(private val context: Context, private val nav: AppNavigator) {
    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "নোটিশ", "আপনার সংরক্ষিত পদের পরীক্ষাসংক্রান্ত আপডেট"))
        UiKit.addGap(page, 14)
        val card = UiKit.card(context)
        card.addView(UiKit.text(context, "এখনো কোনো নোটিশ নেই", 16f, AppColors.ink, true))
        card.addView(UiKit.text(context, "সংশ্লিষ্ট চাকরির নোটিশ যুক্ত হলে এখানে দেখা যাবে।", 12f, AppColors.muted))
        page.addView(card)
        return UiKit.scroll(context, page)
    }
}
