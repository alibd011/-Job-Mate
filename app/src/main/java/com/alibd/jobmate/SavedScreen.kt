package com.alibd.jobmate

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class SavedScreen(private val context: Context, private val nav: AppNavigator) {
    private var selected = 0

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 14), UiKit.dp(context, 16), UiKit.dp(context, 20)) }
        page.addView(UiKit.sectionTitle(context, "সংরক্ষিত", "চাকরি ও আবেদন এক জায়গায় গুছিয়ে রাখুন"))
        UiKit.addGap(page, 10)

        val tabs = UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context, 2), UiKit.dp(context, 2), UiKit.dp(context, 2), UiKit.dp(context, 2))
            background = UiKit.rounded(0xFFF0EEF7.toInt(), 14, 0xFFF0EEF7.toInt())
        }
        tabs.addView(tab("সংরক্ষিত চাকরি", 0), LinearLayout.LayoutParams(0, UiKit.dp(context, 42), 1f))
        tabs.addView(tab("আমার আবেদন", 1), LinearLayout.LayoutParams(0, 34, 1f))
        page.addView(tabs)
        UiKit.addGap(page, 10)

        content = UiKit.vertical(context)
        page.addView(content)
        renderContent()
        return UiKit.scroll(context, page)
    }

    private lateinit var content: LinearLayout

    private fun tab(label: String, index: Int): TextView = UiKit.text(context, label, 12f,
        if (selected == index) AppColors.primary else AppColors.muted, selected == index
    ).apply {
        gravity = Gravity.CENTER
        background = UiKit.rounded(if (selected == index) AppColors.white else Color.TRANSPARENT, 11,
            if (selected == index) AppColors.border else Color.TRANSPARENT)
        setOnClickListener {
            selected = index
            val row = parent as? LinearLayout
            row?.let {
                for (i in 0 until it.childCount) {
                    val child = it.getChildAt(i) as TextView
                    val active = i == selected
                    child.setTextColor(if (active) AppColors.primary else AppColors.muted)
                    child.background = UiKit.rounded(if (active) AppColors.white else Color.TRANSPARENT, 11,
                        if (active) AppColors.border else Color.TRANSPARENT)
                }
            }
            renderContent()
        }
    }

    private fun renderContent() {
        if (!::content.isInitialized) return
        content.removeAllViews()
        val card = UiKit.card(context, 16).apply { setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14)) }
        val symbol = if (selected == 0) "♡" else "▣"
        card.addView(UiKit.text(context, symbol, 32f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 20)
        }, LinearLayout.LayoutParams(UiKit.dp(context, 52), UiKit.dp(context, 52)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        UiKit.addGap(card, 9)
        card.addView(UiKit.text(context,
            if (selected == 0) "এখনো কোনো চাকরি সংরক্ষণ করেননি" else "এখনো কোনো আবেদন যোগ করা হয়নি",
            15f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
        card.addView(UiKit.text(context,
            if (selected == 0) "চাকরির তালিকা থেকে পছন্দের সার্কুলার সংরক্ষণ করলে এখানে পাবেন।" else "আপনার আবেদন করা চাকরিগুলো এখানে গুছিয়ে রাখতে পারবেন।",
            11f, AppColors.muted).apply { gravity = Gravity.CENTER; setPadding(4, 7, 4, 0) })
        UiKit.addGap(card, 9)
        card.addView(UiKit.text(context,
            if (selected == 0) "চাকরি খুঁজুন  →" else "চাকরির তালিকা দেখুন  →",
            12f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { nav.openTab(AppTab.JOBS) }
        })
        content.addView(card)
        UiKit.addGap(content, 8)
        if (selected == 1) {
            content.addView(UiKit.actionRow(context, "আবেদনের তথ্য", "প্রতিষ্ঠান, পদ, আবেদন তারিখ ও স্ট্যাটাস", "＋") {
                nav.openTab(AppTab.JOBS)
            })
        }
    }
}
