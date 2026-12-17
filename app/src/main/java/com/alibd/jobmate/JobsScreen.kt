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
    private lateinit var results: LinearLayout
    private lateinit var countLabel: TextView

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(14, 10, 14, 12) }

        page.addView(UiKit.text(context, "চাকরি খুঁজুন", 19f, AppColors.ink, true))
        UiKit.addGap(page, 8)

        val searchBox = UiKit.horizontal(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(10, 0, 10, 0)
            background = UiKit.rounded(AppColors.white, 11, AppColors.border)
        }
        searchBox.addView(UiKit.text(context, "⌕", 19f, AppColors.muted, true))
        val search = EditText(context).apply {
            hint = "চাকরির নাম বা প্রতিষ্ঠান লিখুন"
            textSize = 12f
            setSingleLine(true)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(7, 8, 3, 8)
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
        UiKit.addGap(page, 9)

        val filters = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        listOf("সব", "সরকারি", "ব্যাংক", "বেসরকারি").forEach { filters.addView(filterChip(it)) }
        page.addView(filters)
        UiKit.addGap(page, 12)

        val countRow = UiKit.horizontal(context).apply { gravity = Gravity.CENTER_VERTICAL }
        countRow.addView(UiKit.text(context, "সকল সার্কুলার", 14f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        countLabel = UiKit.text(context, "০ টি", 10f, AppColors.muted)
        countRow.addView(countLabel)
        page.addView(countRow)
        UiKit.addGap(page, 7)

        results = UiKit.vertical(context)
        page.addView(results)
        updateResults()
        UiKit.addGap(page, 8)
        page.addView(UiKit.actionRow(context, "সংরক্ষিত চাকরি", "পছন্দের সার্কুলারগুলো দেখুন", "♡") {
            nav.openTab(AppTab.SAVED)
        })
        return UiKit.scroll(context, page)
    }

    private fun filterChip(value: String): TextView = UiKit.text(
        context, value, 10f,
        if (selectedFilter == value) AppColors.white else AppColors.muted,
        selectedFilter == value
    ).apply {
        gravity = Gravity.CENTER
        setPadding(10, 6, 10, 6)
        background = UiKit.rounded(
            if (selectedFilter == value) AppColors.green else AppColors.white,
            16,
            if (selectedFilter == value) AppColors.green else AppColors.border
        )
        setOnClickListener {
            selectedFilter = value
            (parent as? LinearLayout)?.let { row ->
                for (i in 0 until row.childCount) {
                    val child = row.getChildAt(i) as? TextView ?: continue
                    val active = child.text.toString() == selectedFilter
                    child.setTextColor(if (active) AppColors.white else AppColors.muted)
                    child.background = UiKit.rounded(
                        if (active) AppColors.green else AppColors.white,
                        16,
                        if (active) AppColors.green else AppColors.border
                    )
                }
            }
            updateResults()
        }
    }

    private fun updateResults() {
        if (!::results.isInitialized) return
        results.removeAllViews()
        countLabel.text = "০ টি"

        val empty = UiKit.card(context, 12).apply { setPadding(12, 12, 12, 12) }
        val icon = UiKit.text(context, "▤", 22f, AppColors.green, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.greenLight, 12)
        }
        empty.addView(icon, LinearLayout.LayoutParams(42, 42).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        })
        UiKit.addGap(empty, 7)
        empty.addView(UiKit.text(
            context, "এখনো কোনো সার্কুলার পাওয়া যায়নি", 13f, AppColors.ink, true
        ).apply { gravity = Gravity.CENTER })
        val message = if (query.isNotBlank()) {
            "“$query” নামে কোনো ফলাফল নেই।"
        } else {
            "চাকরির তথ্য যুক্ত হলে এখানে পদ, প্রতিষ্ঠান, স্ট্যাটাস ও আবেদনের শেষ তারিখ দেখা যাবে।"
        }
        empty.addView(UiKit.text(context, message, 10f, AppColors.muted).apply {
            gravity = Gravity.CENTER
            setPadding(4, 4, 4, 0)
        })
        UiKit.addGap(empty, 5)
        empty.addView(UiKit.text(
            context, "বাস্তব সার্কুলার যুক্ত হলে এখানে দেখাবে", 9f, AppColors.orange, true
        ).apply { gravity = Gravity.CENTER })
        results.addView(empty)
    }
}
