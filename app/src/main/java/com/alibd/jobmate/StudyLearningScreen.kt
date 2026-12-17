package com.alibd.jobmate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.app.AlertDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StudyLearningScreen(private val context: Context, private val close: () -> Unit) {
    private val prefs by lazy { context.getSharedPreferences("study_learning_data", Context.MODE_PRIVATE) }

    private data class Lesson(val title: String, val body: String)

    private val content = linkedMapOf(
        "সাধারণ জ্ঞান" to listOf(
            Lesson("বাংলাদেশের সংবিধান", "বাংলাদেশের সংবিধান ১৯৭২ সালের ৪ নভেম্বর গৃহীত হয় এবং ১৬ ডিসেম্বর ১৯৭২ থেকে কার্যকর হয়। এটি রাষ্ট্র পরিচালনার মৌলিক আইন।"),
            Lesson("জাতীয় বিষয়", "বাংলাদেশের জাতীয় ফুল শাপলা, জাতীয় ফল কাঁঠাল, জাতীয় মাছ ইলিশ এবং জাতীয় পশু রয়েল বেঙ্গল টাইগার।"),
            Lesson("বিশ্ব সংস্থা", "জাতিসংঘ ১৯৪৫ সালের ২৪ অক্টোবর প্রতিষ্ঠিত হয়। এর প্রধান উদ্দেশ্য আন্তর্জাতিক শান্তি ও নিরাপত্তা বজায় রাখা।")
        ),
        "বাংলা ও English" to listOf(
            Lesson("Parts of Speech", "English grammar-এ Parts of Speech প্রধানত ৮ প্রকার: Noun, Pronoun, Verb, Adjective, Adverb, Preposition, Conjunction এবং Interjection."),
            Lesson("Tense", "Tense কাজের সময় বোঝায়। প্রধানত Present, Past ও Future—এই তিন ভাগে বিভক্ত; প্রতিটির Simple, Continuous, Perfect ও Perfect Continuous রূপ রয়েছে।"),
            Lesson("বাংলা ব্যাকরণ", "পদ হলো বাক্যে ব্যবহৃত অর্থবোধক শব্দ। বাংলা ব্যাকরণে পদ সাধারণত পাঁচ প্রকার: বিশেষ্য, সর্বনাম, বিশেষণ, ক্রিয়া ও অব্যয়।")
        ),
        "গণিত" to listOf(
            Lesson("শতকরা", "শতকরা = (অংশ ÷ মোট) × ১০০। উদাহরণ: ২০০-এর ১৫% = ২০০ × ১৫ ÷ ১০০ = ৩০।"),
            Lesson("গড়", "গড় = সব সংখ্যার যোগফল ÷ মোট সংখ্যার সংখ্যা। উদাহরণ: ৪, ৬, ৮-এর গড় = ১৮ ÷ ৩ = ৬।"),
            Lesson("লাভ-ক্ষতি", "লাভ = বিক্রয়মূল্য − ক্রয়মূল্য। ক্ষতি = ক্রয়মূল্য − বিক্রয়মূল্য। লাভের হার = (লাভ ÷ ক্রয়মূল্য) × ১০০।")
        ),
        "কম্পিউটার ও ICT" to listOf(
            Lesson("কম্পিউটারের মৌলিক অংশ", "কম্পিউটারের প্রধান কার্যক্রম: Input, Processing, Output ও Storage। CPU নির্দেশনা প্রক্রিয়াকরণ করে।"),
            Lesson("ইন্টারনেট", "ইন্টারনেট হলো বিশ্বব্যাপী সংযুক্ত কম্পিউটার নেটওয়ার্কের সমষ্টি। ওয়েব ব্রাউজার দিয়ে ওয়েবসাইট দেখা যায়।"),
            Lesson("সাইবার নিরাপত্তা", "শক্তিশালী ও আলাদা পাসওয়ার্ড ব্যবহার করুন, দুই ধাপ যাচাইকরণ চালু রাখুন এবং অপরিচিত লিংকে ব্যক্তিগত তথ্য দেবেন না।")
        )
    )

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 20)) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "←", 22f, AppColors.green, true).apply {
            setOnClickListener { close() }
        })
        header.addView(UiKit.text(context, "Study & Learning", 20f, AppColors.ink, true).apply {
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 2), UiKit.dp(context, 0), UiKit.dp(context, 0))
        })
        page.addView(header)
        page.addView(UiKit.text(context, "পড়াশোনা ও নতুন বিষয় শেখার জায়গা", 11f, AppColors.muted))
        UiKit.addGap(page, 12)

        val daily = UiKit.card(context, 14).apply {
            background = UiKit.rounded(AppColors.greenLight, 14, AppColors.greenLight)
        }
        daily.addView(UiKit.text(context, "আজকের শেখা", 15f, AppColors.ink, true))
        val dailyLesson = dailyLesson()
        val todayKey = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val doneToday = prefs.getString("daily_done", "") == todayKey
        daily.addView(UiKit.text(context, if (doneToday) "আজকের পাঠ সম্পন্ন ✓" else "আজকের পাঠ এখনো বাকি", 10f, AppColors.muted))
        daily.addView(UiKit.text(context, dailyLesson.title, 13f, AppColors.green, true))
        daily.addView(UiKit.text(context, dailyLesson.body, 10.5f, AppColors.ink))
        daily.addView(UiKit.text(context, "পাঠটি পড়ুন  →", 11f, AppColors.green, true).apply {
            setPadding(UiKit.dp(context, 0), UiKit.dp(context, 8), UiKit.dp(context, 0), UiKit.dp(context, 0))
            setOnClickListener { showLesson(dailyLesson) }
        })
        page.addView(daily)
        UiKit.addGap(page, 14)

        page.addView(UiKit.text(context, "পড়াশোনার বিভাগ", 15f, AppColors.ink, true))
        UiKit.addGap(page, 7)
        val sections = listOf(
            Triple("বই ও PDF", "বই/PDF খুলুন ও পড়ুন", "▤"),
            Triple("সাধারণ জ্ঞান", "বাংলাদেশ ও আন্তর্জাতিক বিষয়", "◎"),
            Triple("বাংলা ও English", "ভাষা ও ব্যাকরণ শিখুন", "文"),
            Triple("গণিত", "সূত্র ও সমাধানসহ পাঠ", "＋"),
            Triple("কম্পিউটার ও ICT", "কম্পিউটার ও প্রযুক্তি", "▦"),
            Triple("Study Notes", "নিজের নোট লিখুন ও সংরক্ষণ করুন", "✎"),
            Triple("Saved Learning Materials", "সংরক্ষিত নোট ও পাঠ দেখুন", "☆")
        )
        sections.forEach { (title, subtitle, icon) ->
            page.addView(UiKit.actionRow(context, title, subtitle, icon) {
                when (title) {
                    "বই ও PDF" -> showPdfLibrary()
                    "Study Notes" -> editNotes()
                    "Saved Learning Materials" -> showSavedMaterials()
                    else -> showSection(title)
                }
            })
            UiKit.addGap(page, 8)
        }
        page.addView(UiKit.text(context, "পাঠগুলো প্রাথমিক শেখার উপকরণ; পরীক্ষার আগে নির্ভরযোগ্য বই/উৎসের সঙ্গে মিলিয়ে নিন।",
            9.5f, AppColors.muted))
        return UiKit.scroll(context, page)
    }

    private fun dailyLesson(): Lesson {
        val all = content.values.flatten()
        val day = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()).toIntOrNull() ?: 0
        return all[day % all.size]
    }

    private fun showSection(section: String) {
        val lessons = content[section].orEmpty()
        if (lessons.isEmpty()) return
        val labels = lessons.map { it.title }.toTypedArray()
        AlertDialog.Builder(context)
            .setTitle(section)
            .setItems(labels) { _, which -> showLesson(lessons[which]) }
            .setNegativeButton("বন্ধ", null)
            .show()
    }

    private fun showLesson(lesson: Lesson) {
        val body = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 20), UiKit.dp(context, 8), UiKit.dp(context, 20), UiKit.dp(context, 4)) }
        body.addView(UiKit.text(context, lesson.body, 14f, AppColors.ink))
        AlertDialog.Builder(context)
            .setTitle(lesson.title)
            .setView(body)
            .setPositiveButton("নোটে সংরক্ষণ") { _, _ -> appendNote(lesson.title, lesson.body) }
            .setNeutralButton("পড়া শেষ ✓") { _, _ ->
                val today = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                prefs.edit().putString("daily_done", today).apply()
                Toast.makeText(context, "পাঠ সম্পন্ন হিসেবে চিহ্নিত হয়েছে", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("বন্ধ", null)
            .show()
    }

    private fun editNotes() {
        val editor = EditText(context).apply {
            hint = "আপনার পড়ার নোট লিখুন..."
            minLines = 6
            maxLines = 12
            textSize = 14f
            gravity = Gravity.TOP or Gravity.START
            setPadding(UiKit.dp(context, 16), UiKit.dp(context, 12), UiKit.dp(context, 16), UiKit.dp(context, 12))
            setText(prefs.getString("notes", ""))
        }
        AlertDialog.Builder(context)
            .setTitle("আমার Study Notes")
            .setView(editor)
            .setPositiveButton("সংরক্ষণ") { _, _ ->
                prefs.edit().putString("notes", editor.text.toString()).apply()
                Toast.makeText(context, "নোট সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("শেয়ার") { _, _ -> shareText(editor.text.toString()) }
            .setNegativeButton("বাতিল", null)
            .show()
    }

    private fun appendNote(title: String, body: String) {
        val old = prefs.getString("notes", "").orEmpty()
        val addition = "\n\n$title\n$body"
        prefs.edit().putString("notes", old + addition).apply()
        Toast.makeText(context, "নোটে সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun showSavedMaterials() {
        val notes = prefs.getString("notes", "").orEmpty()
        if (notes.isBlank()) {
            AlertDialog.Builder(context).setTitle("Saved Learning Materials")
                .setMessage("এখনো কোনো নোট বা পাঠ সংরক্ষণ করা হয়নি।")
                .setPositiveButton("ঠিক আছে", null).show()
            return
        }
        val text = TextView(context).apply {
            this.text = notes
            textSize = 14f
            setTextColor(AppColors.ink)
            setPadding(UiKit.dp(context, 18), UiKit.dp(context, 12), UiKit.dp(context, 18), UiKit.dp(context, 12))
        }
        val scroll = ScrollView(context).apply { addView(text) }
        AlertDialog.Builder(context).setTitle("সংরক্ষিত নোট")
            .setView(scroll)
            .setPositiveButton("বন্ধ", null)
            .setNeutralButton("নোট সম্পাদনা") { _, _ -> editNotes() }
            .setNegativeButton("শেয়ার") { _, _ -> shareText(notes) }
            .show()
    }

    private fun showPdfLibrary() {
        val saved = prefs.getStringSet("saved_pdfs", emptySet()).orEmpty().toList()
        val labels = listOf("＋  ফোন থেকে PDF নির্বাচন করুন") + saved.mapIndexed { i, uri ->
            "PDF " + (i + 1) + "  •  " + (Uri.parse(uri).lastPathSegment?.substringAfterLast('/') ?: "ফাইল")
        }
        AlertDialog.Builder(context).setTitle("বই ও PDF")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which == 0) openPdfPicker() else openPdf(Uri.parse(saved[which - 1]))
            }.setNegativeButton("বন্ধ", null).show()
    }

    private fun openPdfPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            (context as? Activity)?.startActivityForResult(intent, REQUEST_PDF)
                ?: Toast.makeText(context, "PDF নির্বাচন করা যাচ্ছে না", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, "PDF ফাইল নির্বাচন করা যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != REQUEST_PDF || resultCode != Activity.RESULT_OK) return
        val uri = data?.data ?: return
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: Exception) { }
        val saved = prefs.getStringSet("saved_pdfs", emptySet()).orEmpty().toMutableSet()
        saved.add(uri.toString())
        prefs.edit().putStringSet("saved_pdfs", saved).apply()
        openPdf(uri)
    }

    private fun openPdf(uri: Uri) {
        try {
            val view = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(view, "PDF পড়ার অ্যাপ নির্বাচন করুন"))
        } catch (_: Exception) {
            Toast.makeText(context, "PDF পড়ার অ্যাপ পাওয়া যায়নি", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareText(value: String) {
        if (value.isBlank()) {
            Toast.makeText(context, "শেয়ার করার মতো নোট নেই", Toast.LENGTH_SHORT).show()
            return
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, value)
        }
        context.startActivity(Intent.createChooser(send, "নোট শেয়ার করুন"))
    }

    companion object { const val REQUEST_PDF = 7103 }
}
