package com.alibd.jobmate

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class CvResumeScreen(private val context: Context, private val close: () -> Unit) {
    private val fields = linkedMapOf<String, EditText>()
    private var template = "Standard CV"
    private val templateButtons = linkedMapOf<String, View>()
    private val templateNames = listOf("Standard CV", "Professional CV", "ATS-Friendly", "Traditional CV", "Navy Blue", "Teal Green", "Maroon", "Charcoal Gray")

    fun create(): View {
        val root = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 12)) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "‹", 26f, AppColors.green, true).apply {
            setOnClickListener { close() }
        }, LinearLayout.LayoutParams(36, 42))
        header.addView(UiKit.sectionTitle(context, "CV / Resume Builder", "সহজে CV তৈরি, সংরক্ষণ ও PDF ডাউনলোড করুন"),
            LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header)

        val scroll = ScrollView(context).apply { isFillViewport = true }
        val body = UiKit.vertical(context)
        UiKit.addGap(body, 12)
        val templateCard = UiKit.card(context, 12)
        templateCard.addView(UiKit.text(context, "CV Template", 13f, AppColors.ink, true))
        templateNames.chunked(2).forEach { pair ->
            val templateRow = UiKit.horizontal(context)
            pair.forEachIndexed { index, name ->
                templateRow.addView(templateButton(name), LinearLayout.LayoutParams(0, UiKit.dp(context, 48), 1f))
                if (index == 0) templateRow.addView(View(context), LinearLayout.LayoutParams(7, 1))
            }
            if (pair.size == 1) templateRow.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            templateCard.addView(templateRow)
            UiKit.addGap(templateCard, 6)
        }
        body.addView(templateCard)

        addSection(body, "Personal Information", "ব্যক্তিগত তথ্য")
        addField(body, "Full Name", "পূর্ণ নাম", "আপনার নাম লিখুন")
        addField(body, "Job Title", "কাঙ্ক্ষিত পদ", "যে পদের জন্য আবেদন করবেন")
        addField(body, "Phone", "মোবাইল নম্বর", "01XXXXXXXXX")
        addField(body, "Email", "ইমেইল", "example@email.com")
        addField(body, "Address", "ঠিকানা", "বর্তমান ঠিকানা")
        addField(body, "Career Objective", "Career Objective", "নিজের লক্ষ্য ও সংক্ষিপ্ত পরিচিতি", 4)

        addSection(body, "Education", "শিক্ষাগত যোগ্যতা")
        addField(body, "Education", "শিক্ষাগত যোগ্যতা", "ডিগ্রি, প্রতিষ্ঠান, বিভাগ, পাসের বছর ও ফলাফল", 4)

        addSection(body, "Experience", "কর্ম অভিজ্ঞতা")
        addField(body, "Experience", "কর্ম অভিজ্ঞতা", "পদবী, প্রতিষ্ঠান, সময়কাল ও দায়িত্ব", 4)

        addSection(body, "Skills & Languages", "দক্ষতা ও ভাষা")
        addField(body, "Skills", "দক্ষতা", "কমা দিয়ে লিখুন: MS Word, Excel, Communication...")
        addField(body, "Languages", "ভাষা", "বাংলা, English...")
        addField(body, "Training", "প্রশিক্ষণ / সার্টিফিকেট", "কোর্স, প্রতিষ্ঠান ও সাল", 3)
        addField(body, "References", "রেফারেন্স", "নাম, পদবী, প্রতিষ্ঠান ও যোগাযোগ", 3)

        loadDraft()
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val actions = UiKit.horizontal(context)
        actions.addView(bottomButton("Save Draft", AppColors.green) { saveDraft() },
            LinearLayout.LayoutParams(0, UiKit.dp(context, 48), 1f))
        actions.addView(View(context), LinearLayout.LayoutParams(7, 1))
        actions.addView(bottomButton("Preview", AppColors.primary) { preview() },
            LinearLayout.LayoutParams(0, 48, 1f))
        actions.addView(View(context), LinearLayout.LayoutParams(7, 1))
        actions.addView(bottomButton("Export PDF", AppColors.green) { exportPdf() },
            LinearLayout.LayoutParams(0, 48, 1f))
        UiKit.addGap(root, 9)
        root.addView(actions)
        return root
    }

    private fun addSection(parent: LinearLayout, english: String, bangla: String) {
        UiKit.addGap(parent, 14)
        parent.addView(UiKit.text(context, english, 14f, AppColors.green, true))
        parent.addView(UiKit.text(context, bangla, 10f, AppColors.muted))
        UiKit.addGap(parent, 7)
    }

    private fun addField(parent: LinearLayout, key: String, label: String, hint: String, lines: Int = 1) {
        parent.addView(UiKit.text(context, label, 11f, AppColors.ink, true))
        val edit = EditText(context).apply {
            this.hint = hint
            textSize = 13f
            minLines = lines
            if (lines == 1) setSingleLine(true) else gravity = Gravity.TOP
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
            background = UiKit.rounded(AppColors.white, 11, AppColors.border)
        }
        fields[key] = edit
        parent.addView(edit, UiKit.params(-1, if (lines == 1) 48 else -2, 4))
        UiKit.addGap(parent, 8)
    }

    private fun templateButton(label: String): View =
        UiKit.text(context, label, 10.5f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            templateButtons[label] = this
            setOnClickListener {
                template = label
                refreshTemplateSelection()
                Toast.makeText(context, "$label template নির্বাচিত", Toast.LENGTH_SHORT).show()
            }
        }

    private fun refreshTemplateSelection() {
        templateButtons.forEach { (name, button) ->
            val selected = name == template
            (button as? android.widget.TextView)?.setTextColor(
                if (selected) AppColors.white else AppColors.ink
            )
            button.background = UiKit.rounded(
                if (selected) AppColors.green else AppColors.background, 10
            )
        }
    }

    private fun templateAccent(): Int = when (template) {
        "Navy Blue" -> android.graphics.Color.rgb(38, 65, 105)
        "Teal Green" -> android.graphics.Color.rgb(25, 115, 105)
        "Maroon" -> android.graphics.Color.rgb(128, 42, 58)
        "Charcoal Gray" -> android.graphics.Color.rgb(75, 80, 86)
        "Professional CV" -> android.graphics.Color.rgb(50, 80, 110)
        "Traditional CV", "ATS-Friendly" -> android.graphics.Color.BLACK
        else -> android.graphics.Color.rgb(40, 85, 125)
    }

    private fun bottomButton(label: String, color: Int, action: () -> Unit): View =
        UiKit.text(context, label, 10.5f, AppColors.white, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(color, 11)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

    private fun values(): Map<String, String> = fields.mapValues { it.value.text.toString().trim() }

    private fun saveDraft() {
        val editor = context.getSharedPreferences("cv_resume_draft", Context.MODE_PRIVATE).edit()
        values().forEach { (key, value) -> editor.putString(key, value) }
        editor.putString("template", template).apply()
        Toast.makeText(context, "CV Draft সংরক্ষণ হয়েছে", Toast.LENGTH_SHORT).show()
    }

    private fun loadDraft() {
        val prefs = context.getSharedPreferences("cv_resume_draft", Context.MODE_PRIVATE)
        val profile = PersonalInformationStore.get(context)
        val contact = ContactInformationStore.get(context)
        val address = AddressInformationStore.get(context).present
        val addressText = listOf(
            address.villageRoadHouse, address.postOffice, address.upazila,
            address.district, address.division, address.postCode
        ).filter { it.isNotBlank() }.joinToString(", ")
        val educationText = EducationStore.get(context).joinToString("\\n") { record ->
            listOf(record.degree, record.group, record.institute, record.board,
                record.passingYear, record.resultType, record.result)
                .filter { it.isNotBlank() }.joinToString(" • ")
        }
        val experienceText = WorkExperienceStore.get(context).joinToString("\\n") { record ->
            listOf(record.designation, record.company, record.joiningDate,
                record.leavingDate.takeIf { !record.currentlyWorking } ?: "Currently working",
                record.responsibilities)
                .filter { it.isNotBlank() }.joinToString(" • ")
        }
        val profileDefaults = mapOf(
            "Full Name" to profile.fullNameEnglish.ifBlank { profile.fullNameBangla },
            "Phone" to contact.mobileNumber,
            "Email" to contact.emailAddress,
            "Address" to addressText,
            "Education" to educationText,
            "Experience" to experienceText
        )
        fields.forEach { (key, field) ->
            field.setText(prefs.getString(key, null) ?: profileDefaults[key].orEmpty())
        }
        template = prefs.getString("template", "Standard CV") ?: "Standard CV"
        if (template !in templateNames) template = "Standard CV"
        refreshTemplateSelection()
    }

    private fun preview() {
        val data = values()
        val name = data["Full Name"].orEmpty().ifBlank { "আপনার নাম" }
        val sections = listOf(
            "পদ: Job Title", "যোগাযোগ: Phone", "ইমেইল: Email", "ঠিকানা: Address",
            "Career Objective: Career Objective", "শিক্ষা: Education",
            "অভিজ্ঞতা: Experience", "দক্ষতা: Skills", "ভাষা: Languages",
            "প্রশিক্ষণ: Training", "রেফারেন্স: References"
        )
        val summary = buildString {
            append(name).append("\n\n")
            sections.forEach { item ->
                val parts = item.split(": ", limit = 2)
                val value = data[parts[1]].orEmpty()
                if (value.isNotBlank()) append(parts[0]).append(": ").append(value).append("\n\n")
            }
        }
        android.app.AlertDialog.Builder(context).setTitle("CV Preview")
            .setMessage(summary.ifBlank { "Preview দেখার জন্য তথ্য লিখুন।" })
            .setPositiveButton("ঠিক আছে", null).show()
    }

    private fun exportPdf() {
        val data = values()
        if (data["Full Name"].isNullOrBlank()) {
            Toast.makeText(context, "আগে পূর্ণ নাম লিখুন", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            val heading = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = templateAccent()
                textSize = 23f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = templateAccent()
                textSize = 13f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.DKGRAY
                textSize = 10.5f
            }
            var y = 52f
            canvas.drawText(data["Full Name"].orEmpty(), 42f, y, heading); y += 25f
            val contact = listOf(data["Job Title"], data["Phone"], data["Email"], data["Address"])
                .filterNotNull().filter { it.isNotBlank() }.joinToString("  |  ")
            wrap(contact, 95).forEach { canvas.drawText(it, 42f, y, bodyPaint); y += 15f }
            y += 8f
            val sections = listOf(
                "CAREER OBJECTIVE" to "Career Objective",
                "EDUCATION" to "Education",
                "WORK EXPERIENCE" to "Experience",
                "SKILLS" to "Skills",
                "LANGUAGES" to "Languages",
                "TRAINING & CERTIFICATES" to "Training",
                "REFERENCES" to "References"
            )
            sections.forEach { (title, key) ->
                val value = data[key].orEmpty()
                if (value.isNotBlank() && y < pageHeight - 70) {
                    canvas.drawText(title, 42f, y, sectionPaint); y += 17f
                    wrap(value, 95).forEach { line ->
                        if (y > pageHeight - 40) return@forEach
                        canvas.drawText(line, 42f, y, bodyPaint); y += 14f
                    }
                    y += 9f
                }
            }
            document.finishPage(page)
            val file = File(context.cacheDir, "JobMate_CV.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(share, "CV PDF Share করুন"))
        } catch (e: Exception) {
            Toast.makeText(context, "PDF তৈরি করা যায়নি: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun wrap(text: String, maxChars: Int): List<String> =
        text.lines().flatMap { line ->
            if (line.length <= maxChars) listOf(line)
            else line.chunked(maxChars)
        }
}
