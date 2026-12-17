package com.alibd.jobmate

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class JobsScreen(private val context: Context, private val nav: AppNavigator) {
    private var selectedFilter = "সব"
    private var query = ""

    fun create(): View {
        val page = UiKit.page(context)
        page.addView(UiKit.sectionTitle(context, "চাকরি খুঁজুন", "আপনার পছন্দের সুযোগটি বেছে নিন"))
        UiKit.addGap(page, 14)

        val searchBox = UiKit.horizontal(context).apply {
            setPadding(14, 4, 14, 4)
            background = UiKit.rounded(AppColors.white, 15, AppColors.border)
        }
        searchBox.addView(UiKit.text(context, "⌕", 23f, AppColors.muted, true))
        val search = EditText(context).apply {
            hint = "পদ বা প্রতিষ্ঠানের নাম লিখুন"
            textSize = 13f
            setSingleLine(true)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(10, 12, 4, 12)
            setTextColor(AppColors.ink)
            setHintTextColor(AppColors.muted)
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    query = s?.toString().orEmpty()
                    updateResults()
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
        searchBox.addView(search, LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(searchBox)
        UiKit.addGap(page, 15)

        page.addView(UiKit.sectionTitle(context, "ক্যাটাগরি", "যে ধরনের চাকরি খুঁজছেন"))
        UiKit.addGap(page, 9)
        val filters = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        listOf("সব", "সরকারি", "ব্যাংক", "বেসরকারি").forEach { value ->
            filters.addView(filterChip(value))
        }
        page.addView(filters)
        UiKit.addGap(page, 18)

        val countRow = UiKit.horizontal(context)
        countRow.addView(UiKit.text(context, "সাম্প্রতিক সার্কুলার", 16f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        countRow.addView(UiKit.text(context, "০ টি", 11f, AppColors.muted))
        page.addView(countRow)
        UiKit.addGap(page, 10)

        results = UiKit.vertical(context)
        page.addView(results)
        updateResults()
        UiKit.addGap(page, 12)
        page.addView(UiKit.actionRow(context, "সংরক্ষিত চাকরি", "পছন্দের সার্কুলারগুলো একসঙ্গে দেখুন", "♡") { nav.openTab(AppTab.SAVED) })
        return UiKit.scroll(context, page)
    }

    private lateinit var results: LinearLayout

    private fun filterChip(value: String): TextView = UiKit.text(
        context, value, 11f,
        if (selectedFilter == value) AppColors.white else AppColors.muted,
        selectedFilter == value
    ).apply {
        gravity = Gravity.CENTER
        setPadding(13, 9, 13, 9)
        background = UiKit.rounded(if (selectedFilter == value) AppColors.primary else AppColors.white, 20,
            if (selectedFilter == value) AppColors.primary else AppColors.border)
        setOnClickListener {
            selectedFilter = value
            (parent as? LinearLayout)?.let { row ->
                for (i in 0 until row.childCount) {
                    val child = row.getChildAt(i) as? TextView ?: continue
                    val active = child.text.toString() == selectedFilter
                    child.setTextColor(if (active) AppColors.white else AppColors.muted)
                    child.background = UiKit.rounded(if (active) AppColors.primary else AppColors.white, 20,
                        if (active) AppColors.primary else AppColors.border)
                }
            }
            updateResults()
        }
    }

    private fun updateResults() {
        if (!::results.isInitialized) return
        results.removeAllViews()
        val empty = UiKit.card(context, 20)
        val icon = UiKit.text(context, "▤", 30f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 18)
        }
        empty.addView(icon, LinearLayout.LayoutParams(58, 58).apply { gravity = Gravity.CENTER_HORIZONTAL })
        UiKit.addGap(empty, 12)
        empty.addView(UiKit.text(context, "এখনো কোনো সার্কুলার পাওয়া যায়নি", 15f, AppColors.ink, true).apply { gravity = Gravity.CENTER })
        empty.addView(UiKit.text(context,
            if (query.isNotBlank()) "“$query” নামে কোনো ফলাফল নেই।" else "চাকরির তথ্য যুক্ত হলে এখানে প্রতিষ্ঠানের নাম, পদ, যোগ্যতা ও আবেদনের শেষ তারিখসহ দেখাবে।",
            11f, AppColors.muted).apply { gravity = Gravity.CENTER; setPadding(4, 6, 4, 0) })
        UiKit.addGap(empty, 12)
        empty.addView(UiKit.text(context, "চাকরির তথ্য এখনো সংযুক্ত করা হয়নি", 10f, AppColors.orange, true).apply { gravity = Gravity.CENTER })
        results.addView(empty)
    }
}
