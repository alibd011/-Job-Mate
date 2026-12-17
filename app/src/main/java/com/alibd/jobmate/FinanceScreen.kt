package com.alibd.jobmate

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Typeface
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FinanceScreen(private val context: Context, private val close: () -> Unit) {
    private lateinit var summary: LinearLayout
    private lateinit var entries: LinearLayout

    fun create(): View {
        val page = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 14), UiKit.dp(context, 16), UiKit.dp(context, 20)) }
        val scroll = UiKit.scroll(context, page)
        val header = UiKit.horizontal(context)
        header.addView(UiKit.sectionTitle(context, "আমার হিসাব", "আয়, দৈনিক খরচ ও আবেদন ফি"), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "✕", 22f, AppColors.muted, true).apply {
            gravity = Gravity.CENTER; setOnClickListener { close() }
        }, LinearLayout.LayoutParams(40, 42))
        page.addView(header)
        UiKit.addGap(page, 12)
        summary = UiKit.horizontal(context); page.addView(summary)
        UiKit.addGap(page, 8)
        val budgetButton = TextView(context).apply {
            text = "বাজেট ও সঞ্চয়  →"; textSize = 12f; setTypeface(typeface, Typeface.BOLD)
            setTextColor(AppColors.green); gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.greenLight, 10, AppColors.greenLight)
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 11), UiKit.dp(context, 12), UiKit.dp(context, 11))
            setOnClickListener {
                val dialog = android.app.Dialog(context)
                dialog.setContentView(BudgetSavingsScreen(context) { dialog.dismiss() }.create())
                dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
                dialog.show()
                dialog.window?.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT)
            }
        }
        page.addView(budgetButton)
        UiKit.addGap(page, 12)
        page.addView(UiKit.text(context, "দ্রুত যোগ করুন", 14f, AppColors.ink, true))
        UiKit.addGap(page, 7)
        val actions = UiKit.horizontal(context)
        actions.addView(quickAction("＋ খরচ যোগ", AppColors.green, AppColors.greenLight) { showEditor("খরচ") }, LinearLayout.LayoutParams(0, 48, 1f).apply { marginEnd = 7 })
        actions.addView(quickAction("＋ আয় যোগ", AppColors.primary, AppColors.primaryLight) { showEditor("আয়") }, LinearLayout.LayoutParams(0, 48, 1f))
        page.addView(actions)
        UiKit.addGap(page, 14)
        val listHeader = UiKit.horizontal(context)
        listHeader.addView(UiKit.text(context, "সাম্প্রতিক হিসাব", 15f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        listHeader.addView(UiKit.text(context, "সব রেকর্ড", 10f, AppColors.green, true))
        page.addView(listHeader)
        UiKit.addGap(page, 8)
        entries = UiKit.vertical(context); page.addView(entries)
        render()
        return scroll
    }

    private fun quickAction(label: String, color: Int, light: Int, click: () -> Unit) = TextView(context).apply {
        text = label; textSize = 12f; setTypeface(typeface, Typeface.BOLD); setTextColor(color); gravity = Gravity.CENTER
        background = UiKit.rounded(light, 12, light); isClickable = true; isFocusable = true; setOnClickListener { click() }
    }

    private fun render() {
        summary.removeAllViews(); entries.removeAllViews()
        val all = FinanceStore.all(context)
        val now = Calendar.getInstance()
        val monthly = all.filter {
            val c = Calendar.getInstance().apply { timeInMillis = it.timeMillis }
            c.get(Calendar.MONTH) == now.get(Calendar.MONTH) && c.get(Calendar.YEAR) == now.get(Calendar.YEAR)
        }
        val income = monthly.filter { it.type == "আয়" }.sumOf { it.amount }
        val expense = monthly.filter { it.type == "খরচ" }.sumOf { it.amount }
        summary.addView(stat("মোট আয়", income, AppColors.green), LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 6 })
        summary.addView(stat("মোট খরচ", expense, AppColors.orange), LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = 6 })
        summary.addView(stat("অবশিষ্ট", income - expense, AppColors.primary), LinearLayout.LayoutParams(0, -2, 1f))
        if (all.isEmpty()) {
            val empty = UiKit.card(context, 18).apply { gravity = Gravity.CENTER }
            empty.addView(UiKit.text(context, "এখনো কোনো হিসাব যোগ হয়নি", 13f, AppColors.ink, true))
            empty.addView(UiKit.text(context, "উপরের খরচ যোগ বা আয় যোগ বাটন চাপুন", 10f, AppColors.muted))
            entries.addView(empty)
        } else all.take(40).forEach { entry ->
            val card = UiKit.card(context, 12)
            val row = UiKit.horizontal(context)
            row.addView(UiKit.text(context, entry.note.ifBlank { entry.category }, 12f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
            val sign = if (entry.type == "আয়") "+" else "−"
            val color = if (entry.type == "আয়") AppColors.green else AppColors.orange
            row.addView(UiKit.text(context, "$sign ৳${money(entry.amount)}", 12f, color, true)); card.addView(row)
            val date = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD")).format(Date(entry.timeMillis))
            card.addView(UiKit.text(context, "${entry.category} · ${entry.method} · $date", 9.5f, AppColors.muted).apply { setPadding(UiKit.dp(context, 0), UiKit.dp(context, 4), UiKit.dp(context, 0), UiKit.dp(context, 0)) })
            val actions = UiKit.horizontal(context).apply { gravity = Gravity.END }
            actions.addView(smallAction("সম্পাদনা") { showEditor(entry.type, entry) })
            actions.addView(smallAction("মুছুন") {
                AlertDialog.Builder(context).setMessage("এই হিসাবটি মুছে ফেলবেন?").setNegativeButton("না", null)
                    .setPositiveButton("মুছুন") { _, _ -> FinanceStore.delete(context, entry.id); render() }.show()
            })
            card.addView(actions); entries.addView(card); UiKit.addGap(entries, 7)
        }
    }

    private fun stat(label: String, amount: Double, color: Int) = UiKit.card(context, 9).apply {
        addView(UiKit.text(context, "৳${money(amount)}", 14f, color, true))
        addView(UiKit.text(context, label, 9f, AppColors.muted))
    }

    private fun smallAction(label: String, click: () -> Unit) = Button(context).apply {
        text = label; textSize = 9f; isAllCaps = false; setTextColor(AppColors.primary); setPadding(UiKit.dp(context, 5), UiKit.dp(context, 0), UiKit.dp(context, 5), UiKit.dp(context, 0))
        minHeight = 30; minimumHeight = 30; setOnClickListener { click() }
    }

    private fun showEditor(type: String, existing: FinanceEntry? = null) {
        val form = UiKit.vertical(context, AppColors.white).apply { setPadding(UiKit.dp(context, 8), UiKit.dp(context, 4), UiKit.dp(context, 8), UiKit.dp(context, 2)) }
        val amount = EditText(context).apply {
            hint = "টাকার পরিমাণ"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(existing?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "")
        }
        val categories = if (type == "আয়") listOf("বেতন", "টিউশনি", "ব্যবসা", "উপহার", "অন্যান্য")
            else listOf("খাবার", "যাতায়াত", "বাজার", "বাসা ভাড়া", "মোবাইল / ইন্টারনেট", "পড়াশোনা", "চিকিৎসা", "পোশাক", "চাকরির আবেদন", "অন্যান্য")
        val category = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, categories)
            setSelection(categories.indexOf(existing?.category).coerceAtLeast(0))
        }
        val methods = listOf("নগদ টাকা", "বিকাশ", "নগদ", "ব্যাংক", "কার্ড", "অন্যান্য")
        val method = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, methods)
            setSelection(methods.indexOf(existing?.method).coerceAtLeast(0))
        }
        val note = EditText(context).apply { hint = "বিবরণ (ঐচ্ছিক)"; setText(existing?.note.orEmpty()) }
        var selectedTime = existing?.timeMillis ?: System.currentTimeMillis()
        val dateButton = Button(context).apply {
            text = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD")).format(Date(selectedTime))
            isAllCaps = false
            setOnClickListener {
                val cal = Calendar.getInstance().apply { timeInMillis = selectedTime }
                DatePickerDialog(context, { _, y, m, d ->
                    selectedTime = Calendar.getInstance().apply {
                        timeInMillis = selectedTime
                        set(Calendar.YEAR, y); set(Calendar.MONTH, m); set(Calendar.DAY_OF_MONTH, d)
                    }.timeInMillis
                    text = SimpleDateFormat("dd MMM yyyy", Locale("bn", "BD")).format(Date(selectedTime))
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        form.addView(UiKit.text(context, "পরিমাণ (৳) *", 11f, AppColors.muted, true)); form.addView(amount)
        form.addView(UiKit.text(context, "বিভাগ", 11f, AppColors.muted, true)); form.addView(category)
        form.addView(UiKit.text(context, "তারিখ", 11f, AppColors.muted, true)); form.addView(dateButton)
        form.addView(UiKit.text(context, "পেমেন্ট মাধ্যম", 11f, AppColors.muted, true)); form.addView(method)
        form.addView(UiKit.text(context, "বিবরণ", 11f, AppColors.muted, true)); form.addView(note)
        val dialog = AlertDialog.Builder(context).setTitle(if (existing == null) "$type যোগ করুন" else "$type সম্পাদনা")
            .setView(form).setNegativeButton("বাতিল", null).setPositiveButton("সংরক্ষণ", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = amount.text.toString().toDoubleOrNull()
                if (value == null || value <= 0) { amount.error = "সঠিক পরিমাণ লিখুন"; return@setOnClickListener }
                FinanceStore.save(context, FinanceEntry(existing?.id ?: System.currentTimeMillis(), value, type,
                    category.selectedItem.toString(), method.selectedItem.toString(), note.text.toString().trim(),
                    selectedTime))
                dialog.dismiss(); render()
            }
        }
        dialog.show()
    }

    private fun money(value: Double) = String.format(Locale.US, "%,.0f", value)
}
