package com.alibd.jobmate

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Toast

class JobPreparationScreen(private val context: Context, private val close: () -> Unit) {
    private val subjects = listOf("বাংলা", "English", "গণিত", "সাধারণ জ্ঞান", "বাংলাদেশ বিষয়াবলি", "আন্তর্জাতিক বিষয়াবলি", "ICT", "মানসিক দক্ষতা")
    private val sections = listOf(
        Triple("Previous Questions", "বিগত সালের প্রশ্ন ও উত্তর", "file-question"),
        Triple("MCQ Practice", "বিষয়ভিত্তিক বহুনির্বাচনী অনুশীলন", "list-checks"),
        Triple("Model Test", "পূর্ণাঙ্গ মডেল পরীক্ষা", "clipboard-check"),
        Triple("Exam Simulator", "সময় ধরে পরীক্ষার অনুশীলন", "timer"),
        Triple("Study Materials", "বই, নোট ও PDF", "book-open"),
        Triple("Study Planner", "নিজের পড়ার রুটিন", "calendar"),
        Triple("Daily Quiz", "প্রতিদিনের কুইজ", "trophy"),
        Triple("Written Exam", "লিখিত পরীক্ষার প্রস্তুতি", "pen"),
        Triple("Viva Preparation", "ভাইভা প্রশ্ন ও উত্তর অনুশীলন", "message"),
        Triple("Typing Test", "বাংলা ও ইংরেজি টাইপিং অনুশীলন", "keyboard"),
        Triple("Performance & Result", "পরীক্ষার ফলাফল ও অগ্রগতি", "chart")
    )

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 18)) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "‹", 26f, AppColors.green, true).apply {
            setOnClickListener { close() }
        }, LinearLayout.LayoutParams(36, 42))
        header.addView(UiKit.sectionTitle(context, "চাকরির প্রস্তুতি", "অনুশীলন করুন, পরীক্ষা দিন, অগ্রগতি দেখুন"),
            LinearLayout.LayoutParams(0, -2, 1f))
        page.addView(header)
        UiKit.addGap(page, 10)
        val summary = UiKit.card(context, 12)
        summary.addView(UiKit.text(context, "আপনার প্রস্তুতি শুরু করুন", 17f, AppColors.ink, true))
        summary.addView(UiKit.text(context, "বিষয় নির্বাচন করে MCQ অনুশীলন ও নিজের ফলাফল সংরক্ষণ করুন।", 10f, AppColors.muted))
        page.addView(summary)
        UiKit.addGap(page, 12)
        sections.forEach { (title, subtitle, icon) ->
            page.addView(UiKit.actionRow(context, title, subtitle, "•") {
                when (title) {
                    "MCQ Practice", "Daily Quiz", "Model Test", "Exam Simulator" -> chooseSubject(title)
                    "Performance & Result" -> showPerformance()
                    "Study Planner" -> plannerDialog()
                    else -> showComingSoon(title, subtitle)
                }
            })
            UiKit.addGap(page, 8)
        }
        return UiKit.scroll(context, page)
    }

    private fun chooseSubject(mode: String) {
        AlertDialog.Builder(context).setTitle("$mode — বিষয় নির্বাচন")
            .setItems(subjects.toTypedArray()) { _, which -> startPractice(mode, subjects[which]) }
            .setNegativeButton("বন্ধ", null).show()
    }

    private fun startPractice(mode: String, subject: String) {
        val questions = listOf(
            Triple("বাংলাদেশের জাতীয় ফুল কোনটি?", listOf("গোলাপ", "শাপলা", "জবা", "বেলি"), 1),
            Triple("2 + 5 × 2 = কত?", listOf("14", "12", "9", "10"), 0),
            Triple("বাংলা ভাষার প্রধান উৎস কোন ভাষাগোষ্ঠী?", listOf("দ্রাবিড়", "ইন্দো-আর্য", "চীনা", "সেমিটিক"), 1)
        )
        var index = 0
        var score = 0
        fun askNext() {
            if (index >= questions.size) {
                context.getSharedPreferences("job_prep_results", Context.MODE_PRIVATE).edit()
                    .putInt("attempts", context.getSharedPreferences("job_prep_results", Context.MODE_PRIVATE).getInt("attempts", 0) + 1)
                    .putInt("last_score", score).putString("last_subject", subject).apply()
                AlertDialog.Builder(context).setTitle("পরীক্ষা শেষ")
                    .setMessage("বিষয়: $subject\nসঠিক উত্তর: $score / ${questions.size}\nএটি নমুনা অনুশীলনী।")
                    .setPositiveButton("ঠিক আছে", null).show()
                return
            }
            val q = questions[index]
            val group = RadioGroup(context)
            q.second.forEachIndexed { i, option -> group.addView(RadioButton(context).apply { text = option; id = i }) }
            AlertDialog.Builder(context).setTitle("$mode • $subject • ${index + 1}/${questions.size}")
                .setMessage(q.first).setView(group)
                .setPositiveButton("উত্তর জমা") { _, _ ->
                    if (group.checkedRadioButtonId == q.third) score++
                    index++
                    askNext()
                }.setNegativeButton("বাতিল", null).show()
        }
        askNext()
    }

    private fun showPerformance() {
        val p = context.getSharedPreferences("job_prep_results", Context.MODE_PRIVATE)
        AlertDialog.Builder(context).setTitle("Performance & Result")
            .setMessage("মোট অনুশীলন: ${p.getInt("attempts", 0)}\nশেষ বিষয়: ${p.getString("last_subject", "এখনো পরীক্ষা দেননি")}\nশেষ পরীক্ষার নম্বর: ${p.getInt("last_score", 0)}")
            .setPositiveButton("ঠিক আছে", null).show()
    }

    private fun plannerDialog() {
        val edit = android.widget.EditText(context).apply { hint = "আজকের পড়ার লক্ষ্য লিখুন" }
        val p = context.getSharedPreferences("job_prep_results", Context.MODE_PRIVATE)
        edit.setText(p.getString("study_goal", ""))
        AlertDialog.Builder(context).setTitle("Study Planner").setView(edit)
            .setPositiveButton("সংরক্ষণ") { _, _ -> p.edit().putString("study_goal", edit.text.toString()).apply(); Toast.makeText(context, "পড়ার লক্ষ্য সংরক্ষিত", Toast.LENGTH_SHORT).show() }
            .setNegativeButton("বাতিল", null).show()
    }

    private fun showComingSoon(title: String, subtitle: String) {
        AlertDialog.Builder(context).setTitle(title).setMessage("$subtitle\n\nএই বিভাগের প্রশ্ন ও পাঠ্যসামগ্রী পরবর্তী ধাপে যুক্ত হবে।")
            .setPositiveButton("ঠিক আছে", null).show()
    }
}
