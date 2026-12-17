package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast

class LanguageToolsScreen(private val context: Context, private val close: () -> Unit) {
    private data class Language(val name: String, val code: String)
    private val languages = listOf(
        Language("Auto Detect", "auto"), Language("বাংলা", "bn"),
        Language("English", "en"), Language("Hindi", "hi"), Language("Urdu", "ur"),
        Language("Arabic", "ar"), Language("Chinese (Simplified)", "zh-CN"),
        Language("Chinese (Traditional)", "zh-TW"), Language("Japanese", "ja"),
        Language("Korean", "ko"), Language("French", "fr"), Language("Spanish", "es"),
        Language("German", "de"), Language("Portuguese", "pt"), Language("Russian", "ru"),
        Language("Italian", "it"), Language("Turkish", "tr"), Language("Thai", "th"),
        Language("Indonesian", "id"), Language("Malay", "ms"), Language("Nepali", "ne"),
        Language("Persian", "fa"), Language("Vietnamese", "vi"), Language("Dutch", "nl"),
        Language("Polish", "pl"), Language("Sinhala", "si")
    )
    private lateinit var sourceSpinner: Spinner
    private lateinit var targetSpinner: Spinner
    private lateinit var input: EditText

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 20)) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "←", 22f, AppColors.green, true).apply {
            setOnClickListener { close() }
        })
        header.addView(UiKit.text(context, "Language Tools", 20f, AppColors.ink, true).apply {
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 2), UiKit.dp(context, 0), UiKit.dp(context, 0))
        })
        page.addView(header)
        page.addView(UiKit.text(context, "অনুবাদ, শব্দের অর্থ ও লেখার সহায়তা", 11f, AppColors.muted))
        UiKit.addGap(page, 14)

        val card = UiKit.card(context, 14)
        card.addView(UiKit.text(context, "Translate · বহু ভাষায় অনুবাদ", 15f, AppColors.ink, true))
        card.addView(UiKit.text(context, "২৬টি ভাষা থেকে নির্বাচন করুন", 10f, AppColors.muted))
        UiKit.addGap(card, 10)
        sourceSpinner = languageSpinner()
        targetSpinner = languageSpinner()
        sourceSpinner.setSelection(0)
        targetSpinner.setSelection(2)
        card.addView(UiKit.text(context, "From Language", 10f, AppColors.muted, true))
        card.addView(sourceSpinner)
        card.addView(UiKit.text(context, "⇅  ভাষা অদলবদল", 11f, AppColors.green, true).apply {
            setPadding(UiKit.dp(context, 0), UiKit.dp(context, 7), UiKit.dp(context, 0), UiKit.dp(context, 7))
            setOnClickListener {
                val from = sourceSpinner.selectedItemPosition
                val to = targetSpinner.selectedItemPosition
                sourceSpinner.setSelection(if (to == 0) 1 else to)
                targetSpinner.setSelection(if (from == 0) 2 else from)
            }
        })
        card.addView(UiKit.text(context, "To Language", 10f, AppColors.muted, true))
        card.addView(targetSpinner)
        UiKit.addGap(card, 8)

        input = EditText(context).apply {
            hint = "এখানে অনুবাদের জন্য লেখা লিখুন..."
            minLines = 4
            maxLines = 7
            textSize = 14f
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.background, 10, AppColors.border)
            gravity = Gravity.TOP or Gravity.START
        }
        card.addView(input, LinearLayout.LayoutParams(-1, -2))
        UiKit.addGap(card, 10)
        val translateButton = UiKit.text(context, "Translate  →", 14f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.green, 10, AppColors.green)
            isClickable = true
            isFocusable = true
            setOnClickListener { translate() }
        }
        card.addView(translateButton)
        card.addView(UiKit.text(context,
            "অনুবাদ Google Translate-এ খুলবে। অনলাইন সংযোগ প্রয়োজন।", 9.5f, AppColors.muted))
        page.addView(card)
        UiKit.addGap(page, 12)

        page.addView(UiKit.text(context, "অন্যান্য Language Tools", 14f, AppColors.ink, true))
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Dictionary", "শব্দের অর্থ ও ব্যবহার খুঁজুন", "文") {
            openSearch("dictionary")
        })
        UiKit.addGap(page, 8)
        page.addView(UiKit.actionRow(context, "Grammar Checker", "ইংরেজি লেখার grammar পরীক্ষা", "✓") {
            openSearch("grammar checker")
        })
        UiKit.addGap(page, 8)
        page.addView(UiKit.actionRow(context, "Spelling Checker", "বানান ও spelling যাচাই", "Aa") {
            openSearch("spell checker")
        })
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(context,
            "নোট: অনলাইন সেবায় পাঠানো লেখার গোপনীয়তা সংশ্লিষ্ট সেবার নীতির ওপর নির্ভর করে।",
            9.5f, AppColors.muted))
        return UiKit.scroll(context, page)
    }

    private fun translate() {
        val text = input.text?.toString()?.trim().orEmpty()
        if (text.isBlank()) {
            Toast.makeText(context, "অনুবাদের জন্য লেখা লিখুন", Toast.LENGTH_SHORT).show()
            return
        }
        val from = languages[sourceSpinner.selectedItemPosition].code
        val to = languages[targetSpinner.selectedItemPosition].code
        if (to == "auto") {
            Toast.makeText(context, "To Language নির্বাচন করুন", Toast.LENGTH_SHORT).show()
            return
        }
        openUrl(Uri.parse("https://translate.google.com/?sl=$from&tl=$to&text=" +
            Uri.encode(text) + "&op=translate"))
    }

    private fun languageSpinner(): Spinner =
        Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item,
                languages.map { it.name })
        }

    private fun openSearch(topic: String) {
        val query = input.text?.toString()?.trim().orEmpty()
        if (query.isBlank()) {
            Toast.makeText(context, "আগে উপরের বক্সে লেখা লিখুন", Toast.LENGTH_SHORT).show()
            input.requestFocus()
            return
        }
        openUrl(Uri.parse("https://www.google.com/search?q=" + Uri.encode("$topic: $query")))
    }

    private fun openUrl(uri: Uri) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            Toast.makeText(context, "লিংক খোলা যাচ্ছে না", Toast.LENGTH_SHORT).show()
        }
    }
}
