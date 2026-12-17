package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast

class LanguageToolsScreen(private val context: Context, private val close: () -> Unit) {
    private data class Language(val name: String, val code: String)

    private val languages = listOf(
        Language("Auto Detect", "auto"),
        Language("বাংলা", "bn"),
        Language("English", "en"),
        Language("Hindi", "hi"),
        Language("Urdu", "ur"),
        Language("Arabic", "ar"),
        Language("Chinese (Simplified)", "zh-CN"),
        Language("Chinese (Traditional)", "zh-TW"),
        Language("Japanese", "ja"),
        Language("Korean", "ko"),
        Language("French", "fr"),
        Language("Spanish", "es"),
        Language("German", "de"),
        Language("Portuguese", "pt"),
        Language("Russian", "ru"),
        Language("Italian", "it"),
        Language("Turkish", "tr"),
        Language("Thai", "th"),
        Language("Indonesian", "id"),
        Language("Malay", "ms"),
        Language("Nepali", "ne"),
        Language("Persian", "fa"),
        Language("Vietnamese", "vi"),
        Language("Dutch", "nl"),
        Language("Polish", "pl"),
        Language("Sinhala", "si")
    )

    private lateinit var sourceSpinner: Spinner
    private lateinit var targetSpinner: Spinner
    private lateinit var input: EditText

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(16, 16, 16, 20) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "←", 22f, AppColors.green, true).apply {
            setOnClickListener { close() }
        })
        header.addView(UiKit.text(context, "Language Tools", 20f, AppColors.ink, true).apply {
            setPadding(12, 2, 0, 0)
        })
        page.addView(header)
        page.addView(UiKit.text(context, "অনুবাদ, শব্দের অর্থ ও লেখার সহায়তা", 11f, AppColors.muted))
        UiKit.addGap(page, 14)

        val translateCard = UiKit.card(context, 14)
        translateCard.addView(UiKit.text(context, "Translate · বহু ভাষায় অনুবাদ", 15f, AppColors.ink, true))
        translateCard.addView(UiKit.text(context, "২৬টি ভাষা থেকে নির্বাচন করুন", 10f, AppColors.muted))
        UiKit.addGap(translateCard, 10)

        sourceSpinner = languageSpinner()
        targetSpinner = languageSpinner()
        sourceSpinner.setSelection(0)
        targetSpinner.setSelection(2)
        translateCard.addView(UiKit.text(context, "From Language", 10f, AppColors.muted, true))
        translateCard.addView(sourceSpinner)
        val swap = UiKit.text(context, "⇅  ভাষা অদলবদল", 11f, AppColors.green, true).apply {
            setPadding(0, 7, 0, 7)
            setOnClickListener {
                val from = sourceSpinner.selectedItemPosition
                val to = targetSpinner.selectedItemPosition
                sourceSpinner.setSelection(if (to == 0) 1 else to)
                targetSpinner.setSelection(if (from == 0) 2 else from)
            }
        }
        translateCard.addView(swap)
        translateCard.addView(UiKit.text(context, "To Language", 10f, AppColors.muted, true))
        translateCard.addView(targetSpinner)
        UiKit.addGap(translateCard, 8)

        input = EditText(context).apply {
            hint = "এখানে অনুবাদের জন্য লেখা লিখুন..."
            minLines = 4
            maxLines = 7
            textSize = 14f
            setPadding(12, 10, 12, 10)
            background = UiKit.rounded(AppColors.background, 10, AppColors.border)
            gravity = android.view.Gravity.TOP or android.view.Gravity.START
        }
        translateCard.addView(input, LinearLayout.LayoutParams(-1, -2))
        UiKit.addGap(translateCard, 10)
        translateCard.addView(UiKit.text(context, "Translate  →", 14f, AppColors.white, true).apply {\n            gravity = android.view.Gravity.CENTER\n            setPadding(12, 12, 12, 12)\n            background = UiKit.rounded(AppColors.green, 10, AppColors.green)\n            isClickable = true\n            isFocusable = true\n            setOnClickListener {
            val text = input.text?.toString()?.trim().orEmpty()
            if (text.isBlank()) {
                Toast.makeText(context, "অনুবাদের জন্য লেখা লিখুন", Toast.LENGTH_SHORT).show()
            } else {
                val from = languages[sourceSpinner.selectedItemPosition].code
                val to = languages[targetSpinner.selectedItemPosition].code
                if (to == "auto") {
                    Toast.makeText(context, "To Language নির্বাচন করুন", Toast.LENGTH_SHORT).show()
                } else {
                    val url = Uri.parse("https://translate.google.com/?sl=$from&tl=$to&text=" +
                        Uri.encode(text) + "&op=translate")
                    openUrl(url)
                }
            }
        })
        translateCard.addView(UiKit.text(context,
            "অনুবাদ Google Translate-এ খুলবে। লেখা অনুবাদের জন্য অনলাইন সংযোগ প্রয়োজন।",
            9.5f, AppColors.muted))
        page.addView(translateCard)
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
            "নোট: অনুবাদ ও অনলাইন যাচাইয়ের সময় লেখা সংশ্লিষ্ট অনলাইন সেবায় পাঠানো হতে পারে।",
            9.5f, AppColors.muted))
        return UiKit.scroll(context, page)
    }

    private fun languageSpinner(): Spinner {
        val spinner = Spinner(context)
        val names = languages.map { it.name }
        spinner.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, names)
        return spinner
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
