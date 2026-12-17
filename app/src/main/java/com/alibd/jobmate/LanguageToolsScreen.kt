package com.alibd.jobmate

import android.app.Dialog
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class LanguageToolsScreen(private val context: Context, private val close: () -> Unit) {
    private data class Language(val name: String, val code: String)
    private val languages = listOf(
        Language("বাংলা", "bn"), Language("English", "en"), Language("Hindi", "hi"),
        Language("Urdu", "ur"), Language("Arabic", "ar"), Language("Chinese", "zh"),
        Language("Japanese", "ja"), Language("Korean", "ko"), Language("French", "fr"),
        Language("Spanish", "es"), Language("German", "de"), Language("Portuguese", "pt"),
        Language("Russian", "ru"), Language("Italian", "it"), Language("Turkish", "tr"),
        Language("Thai", "th"), Language("Indonesian", "id"), Language("Malay", "ms"),
        Language("Nepali", "ne"), Language("Persian", "fa"), Language("Vietnamese", "vi"),
        Language("Dutch", "nl"), Language("Polish", "pl"), Language("Sinhala", "si")
    )
    private val english get() = AppPreferences.isEnglish(context)

    fun create(): View {
        val page = UiKit.page(context).apply {
            setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 20))
        }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "‹", 28f, AppColors.ink, true).apply {
            setOnClickListener { close() }
        })
        header.addView(UiKit.text(context, if (english) "Language Tools" else "ভাষার টুলস", 20f, AppColors.ink, true).apply {
            setPadding(UiKit.dp(context, 10), 0, 0, 0)
        })
        page.addView(header)
        page.addView(UiKit.text(context,
            if (english) "Language help, all inside Job Mate" else "ভাষার প্রয়োজনীয় টুল—সব Job Mate অ্যাপের ভেতরেই",
            11f, AppColors.muted))
        UiKit.addGap(page, 16)

        page.addView(toolCard("文", "Translation", "বাংলা ও English-সহ ২৪টি ভাষায় অনুবাদ") {
            openTranslation()
        })
        UiKit.addGap(page, 10)
        page.addView(toolCard("Aa", "Dictionary", "শব্দের অর্থ ও সংক্ষিপ্ত ব্যাখ্যা") {
            openDictionary()
        })
        UiKit.addGap(page, 10)
        page.addView(toolCard("✓", "Grammar Checker", "ইংরেজি লেখার grammar পরীক্ষা") {
            openWritingChecker(true)
        })
        UiKit.addGap(page, 10)
        page.addView(toolCard("✎", "Spelling Checker", "ইংরেজি বানান পরীক্ষা ও পরামর্শ") {
            openWritingChecker(false)
        })
        UiKit.addGap(page, 14)
        page.addView(UiKit.text(context,
            if (english) "Internet is needed for online checks. Translation models download once and can then work offline."
            else "Dictionary ও লেখার পরীক্ষা করতে ইন্টারনেট লাগবে। Translation-এর ভাষার মডেল একবার ডাউনলোড হলে পরে অফলাইনেও চলবে।",
            10f, AppColors.muted))
        return UiKit.scroll(context, page)
    }

    private fun toolCard(icon: String, title: String, subtitle: String, action: () -> Unit): View =
        UiKit.actionRow(context, title, subtitle, icon, action)

    private fun newToolDialog(title: String): Pair<Dialog, LinearLayout> {
        val dialog = Dialog(context)
        val page = UiKit.vertical(context).apply {
            setPadding(UiKit.dp(context, 18), UiKit.dp(context, 16), UiKit.dp(context, 18), UiKit.dp(context, 20))
        }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, title, 19f, AppColors.ink, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "×", 26f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { dialog.dismiss() }
        }, LinearLayout.LayoutParams(UiKit.dp(context, 40), UiKit.dp(context, 40)))
        page.addView(header)
        dialog.setContentView(ScrollView(context).apply { isFillViewport = true; addView(page) })
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setOnShowListener {
            dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        return dialog to page
    }

    private fun addInput(page: LinearLayout, hint: String, minLines: Int = 4): EditText {
        val field = EditText(context).apply {
            this.hint = hint
            textSize = 14f
            this.minLines = minLines
            gravity = Gravity.TOP or Gravity.START
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.white, UiKit.dp(context, 12), AppColors.border)
        }
        page.addView(field, UiKit.params(-1, -2, UiKit.dp(context, 12)))
        return field
    }

    private fun addAction(page: LinearLayout, label: String, action: () -> Unit): TextView =
        UiKit.text(context, label, 14f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.green, UiKit.dp(context, 12), AppColors.green)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            page.addView(this, UiKit.params(-1, -2, UiKit.dp(context, 12)))
        }

    private fun resultBox(page: LinearLayout): TextView {
        val output = UiKit.text(context, "", 13f, AppColors.ink).apply {
            gravity = Gravity.TOP or Gravity.START
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.greenLight, UiKit.dp(context, 12), AppColors.border)
            minHeight = UiKit.dp(context, 64)
        }
        page.addView(output, UiKit.params(-1, -2, UiKit.dp(context, 12)))
        return output
    }

    private fun openTranslation() {
        val (dialog, page) = newToolDialog(if (english) "Translation" else "অনুবাদ")
        val source = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, languages.map { it.name })
            setSelection(0)
        }
        val target = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, languages.map { it.name })
            setSelection(1)
        }
        page.addView(UiKit.text(context, if (english) "Translate from" else "যে ভাষা থেকে", 11f, AppColors.muted, true),
            UiKit.params(-1, -2, UiKit.dp(context, 12)))
        page.addView(source)
        page.addView(UiKit.text(context, "⇅  " + if (english) "Swap languages" else "ভাষা অদলবদল", 12f, AppColors.green, true).apply {
            setPadding(0, UiKit.dp(context, 8), 0, UiKit.dp(context, 8))
            setOnClickListener {
                val old = source.selectedItemPosition
                source.setSelection(target.selectedItemPosition)
                target.setSelection(old)
            }
        })
        page.addView(UiKit.text(context, if (english) "Translate to" else "যে ভাষায়", 11f, AppColors.muted, true))
        page.addView(target)
        val input = addInput(page, if (english) "Enter text to translate..." else "অনুবাদের জন্য লেখা লিখুন...")
        val output = resultBox(page)
        addAction(page, if (english) "Translate" else "অনুবাদ করুন") {
            val value = input.text.toString().trim()
            if (value.isBlank()) {
                input.error = if (english) "Enter text" else "লেখা লিখুন"
                return@addAction
            }
            val fromCode = TranslateLanguage.fromLanguageTag(languages[source.selectedItemPosition].code)
            val toCode = TranslateLanguage.fromLanguageTag(languages[target.selectedItemPosition].code)
            if (fromCode == null || toCode == null) {
                output.text = if (english) "This language is not supported for on-device translation." else "এই ভাষায় অনুবাদ সমর্থিত নয়।"
                return@addAction
            }
            output.text = if (english) "Preparing translation model..." else "অনুবাদের ভাষার মডেল প্রস্তুত হচ্ছে..."
            val translator = Translation.getClient(
                TranslatorOptions.Builder().setSourceLanguage(fromCode).setTargetLanguage(toCode).build()
            )
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
                .addOnSuccessListener {
                    translator.translate(value)
                        .addOnSuccessListener { translated ->
                            output.text = translated
                            translator.close()
                        }
                        .addOnFailureListener { error ->
                            output.text = (if (english) "Translation failed: " else "অনুবাদ করা যায়নি: ") + (error.localizedMessage ?: "")
                            translator.close()
                        }
                }
                .addOnFailureListener { error ->
                    output.text = (if (english) "Could not download language model: " else "ভাষার মডেল ডাউনলোড হয়নি: ") + (error.localizedMessage ?: "")
                    translator.close()
                }
            dialog.setOnDismissListener { translator.close() }
        }
        UiKit.addGap(page, 6)
        page.addView(UiKit.text(context,
            if (english) "The selected language model may need to download the first time." else "প্রথমবার নির্বাচিত ভাষার মডেল ডাউনলোড হতে পারে।",
            10f, AppColors.muted))
    }

    private fun openDictionary() {
        val (dialog, page) = newToolDialog(if (english) "Dictionary" else "অভিধান")
        val input = addInput(page, if (english) "Enter an English word..." else "ইংরেজি শব্দ লিখুন...", 2)
        val output = resultBox(page)
        addAction(page, if (english) "Find meaning" else "অর্থ খুঁজুন") {
            val word = input.text.toString().trim()
            if (word.isBlank() || !word.matches(Regex("[A-Za-z-]+"))) {
                input.error = if (english) "Enter one English word" else "একটি ইংরেজি শব্দ লিখুন"
                return@addAction
            }
            output.text = if (english) "Searching..." else "অর্থ খোঁজা হচ্ছে..."
            runNetwork(output, if (english) "Could not find this word." else "শব্দটির অর্থ পাওয়া যায়নি।") {
                val json = JSONArray(URL("https://api.dictionaryapi.dev/api/v2/entries/en/" + word).readText())
                val entry = json.optJSONObject(0) ?: JSONObject()
                val meanings = entry.optJSONArray("meanings")
                val lines = mutableListOf<String>()
                for (i in 0 until (meanings?.length() ?: 0)) {
                    val meaning = meanings!!.optJSONObject(i) ?: continue
                    val definitions = meaning.optJSONArray("definitions")
                    val definition = definitions?.optJSONObject(0)?.optString("definition").orEmpty()
                    if (definition.isNotBlank()) lines.add(meaning.optString("partOfSpeech") + ": " + definition)
                }
                lines.joinToString("\n\n").ifBlank { "No definition found." }
            }
        }
    }

    private fun openWritingChecker(grammar: Boolean) {
        val title = if (grammar) (if (english) "Grammar Checker" else "গ্রামার চেকার")
            else (if (english) "Spelling Checker" else "বানান পরীক্ষা")
        val (dialog, page) = newToolDialog(title)
        val input = addInput(page, if (english) "Write or paste your English text..." else "ইংরেজি লেখা লিখুন বা পেস্ট করুন...", 5)
        val output = resultBox(page)
        addAction(page, if (grammar) (if (english) "Check Grammar" else "গ্রামার পরীক্ষা করুন")
            else (if (english) "Check Spelling" else "বানান পরীক্ষা করুন")) {
            val value = input.text.toString().trim()
            if (value.isBlank()) {
                input.error = if (english) "Enter text" else "লেখা লিখুন"
                return@addAction
            }
            output.text = if (english) "Checking..." else "পরীক্ষা করা হচ্ছে..."
            runNetwork(output, if (english) "The check could not be completed." else "পরীক্ষা করা যায়নি।") {
                val params = "text=" + URLEncoder.encode(value, "UTF-8") +
                    "&language=en-US&enabledOnly=" + if (grammar) "false" else "true"
                val connection = (URL("https://api.languagetool.org/v2/check").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 12000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                }
                connection.outputStream.use { it.write(params.toByteArray(Charsets.UTF_8)) }
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val matches = json.optJSONArray("matches")
                if (matches == null || matches.length() == 0) {
                    if (grammar) "No grammar or spelling issues found." else "No spelling issues found."
                } else {
                    val lines = mutableListOf<String>()
                    for (i in 0 until matches.length()) {
                        val match = matches.optJSONObject(i) ?: continue
                        val message = match.optString("message")
                        val replacements = match.optJSONArray("replacements")
                        val suggestions = mutableListOf<String>()
                        for (j in 0 until minOf(3, replacements?.length() ?: 0)) {
                            replacements?.optJSONObject(j)?.optString("value")?.let { suggestions.add(it) }
                        }
                        lines.add("• $message" + if (suggestions.isNotEmpty()) "\n  " +
                            (if (english) "Suggestion: " else "পরামর্শ: ") + suggestions.joinToString(", ") else "")
                    }
                    lines.joinToString("\n\n")
                }
            }
        }
    }

    private fun runNetwork(output: TextView, fallback: String, request: () -> String) {
        Thread {
            val result = try { request() } catch (_: Exception) { fallback }
            (context as? android.app.Activity)?.runOnUiThread { output.text = result }
        }.start()
    }
}
