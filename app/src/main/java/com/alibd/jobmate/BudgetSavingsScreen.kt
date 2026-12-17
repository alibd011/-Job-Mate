package com.alibd.jobmate

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class BudgetSavingsScreen(private val context: Context, private val close: () -> Unit) {
    private lateinit var page: LinearLayout
    fun create(): View {
        page = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 14), UiKit.dp(context, 16), UiKit.dp(context, 20)) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.sectionTitle(context, "বাজেট ও সঞ্চয়", "মাসিক খরচের সীমা ও সঞ্চয়ের লক্ষ্য"), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "✕", 22f, AppColors.muted, true).apply {
            gravity = Gravity.CENTER; setOnClickListener { close() }
        }, LinearLayout.LayoutParams(40, 42))
        page.addView(header)
        UiKit.addGap(page, 14)
        render()
        return UiKit.scroll(context, page)
    }

    private fun render() {
        while (page.childCount > 1) page.removeViewAt(1)
        val all = FinanceStore.all(context)
        val now = java.util.Calendar.getInstance()
        val monthEntries = all.filter {
            val c = java.util.Calendar.getInstance().apply { timeInMillis = it.timeMillis }
            c.get(java.util.Calendar.MONTH) == now.get(java.util.Calendar.MONTH) &&
                c.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
        }
        val spent = monthEntries.filter { it.type == "খরচ" }.sumOf { it.amount }
        val budget = BudgetSavingsStore.budget(context)
        val remaining = budget - spent
        page.addView(UiKit.card(context, 14).apply {
            addView(UiKit.text(context, "মাসিক বাজেট", 11f, AppColors.muted, true))
            addView(UiKit.text(context, "৳${money(budget)}", 22f, AppColors.ink, true))
            UiKit.addGap(this, 6)
            addView(UiKit.text(context, "এ পর্যন্ত খরচ  ৳${money(spent)}", 11f, AppColors.muted))
            val percent = if (budget > 0) (spent / budget * 100).coerceIn(0.0, 100.0) else 0.0
            val track = LinearLayout(context).apply { background = UiKit.rounded(AppColors.border, 8, AppColors.border) }
            val fill = View(context).apply { background = UiKit.rounded(if (budget > 0 && spent > budget) AppColors.orange else AppColors.green, 8, AppColors.green) }
            track.addView(fill, LinearLayout.LayoutParams(0, 9, (percent / 100).toFloat().coerceAtLeast(0.001f)))
            if (percent < 100) track.addView(View(context), LinearLayout.LayoutParams(0, 9, (1 - percent / 100).toFloat()))
            addView(track)
            addView(UiKit.text(context, if (budget <= 0) "এখনো বাজেট নির্ধারণ করা হয়নি" else if (remaining >= 0) "বাকি ৳${money(remaining)}" else "বাজেট ছাড়িয়েছে ৳${money(-remaining)}", 11f, if (remaining < 0) AppColors.orange else AppColors.green, true))
        })
        UiKit.addGap(page, 9)
        page.addView(actionButton("＋ মাসিক বাজেট নির্ধারণ") { budgetDialog(budget) })
        UiKit.addGap(page, 16)
        val title = UiKit.horizontal(context)
        title.addView(UiKit.text(context, "আমার সঞ্চয়ের লক্ষ্য", 15f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        title.addView(UiKit.text(context, "＋ লক্ষ্য যোগ", 11f, AppColors.green, true).apply { setOnClickListener { goalDialog() } })
        page.addView(title)
        UiKit.addGap(page, 8)
        val goals = BudgetSavingsStore.goals(context)
        if (goals.isEmpty()) page.addView(UiKit.card(context, 12).apply {
            addView(UiKit.text(context, "এখনো কোনো সঞ্চয়ের লক্ষ্য নেই", 12f, AppColors.ink, true))
            addView(UiKit.text(context, "লক্ষ্য যোগ করে কত টাকা জমাতে চান ঠিক করুন।", 10f, AppColors.muted))
        })
        goals.forEach { goal ->
            val card = UiKit.card(context, 12)
            card.addView(UiKit.text(context, goal.title, 13f, AppColors.ink, true))
            card.addView(UiKit.text(context, "৳${money(goal.saved)} / ৳${money(goal.target)}", 12f, AppColors.primary, true))
            val ratio = (goal.saved / goal.target).coerceIn(0.0, 1.0)
            val track = LinearLayout(context).apply { background = UiKit.rounded(AppColors.border, 8, AppColors.border) }
            track.addView(View(context).apply { background = UiKit.rounded(AppColors.primary, 8, AppColors.primary) },
                LinearLayout.LayoutParams(0, 8, ratio.toFloat().coerceAtLeast(0.001f)))
            if (ratio < 1) track.addView(View(context), LinearLayout.LayoutParams(0, 8, (1-ratio).toFloat()))
            card.addView(track)
            val row = UiKit.horizontal(context).apply { gravity = Gravity.END }
            row.addView(smallButton("টাকা যোগ") { addSavings(goal) })
            row.addView(smallButton("সম্পাদনা") { goalDialog(goal) })
            row.addView(smallButton("মুছুন") {
                AlertDialog.Builder(context).setMessage("এই লক্ষ্য মুছে ফেলবেন?")
                    .setNegativeButton("না", null).setPositiveButton("মুছুন") { _, _ -> BudgetSavingsStore.deleteGoal(context, goal.id); render() }.show()
            })
            card.addView(row); page.addView(card); UiKit.addGap(page, 7)
        }
    }

    private fun actionButton(label: String, click: () -> Unit) = Button(context).apply {
        text = label; isAllCaps = false; textSize = 12f; setOnClickListener { click() }
    }
    private fun smallButton(label: String, click: () -> Unit) = Button(context).apply {
        text = label; isAllCaps = false; textSize = 9f; minHeight = 30; minimumHeight = 30; setPadding(UiKit.dp(context, 4), UiKit.dp(context, 0), UiKit.dp(context, 4), UiKit.dp(context, 0)); setOnClickListener { click() }
    }

    private fun budgetDialog(current: Double) {
        val input = EditText(context).apply {
            hint = "মাসিক বাজেট (৳)"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(if (current > 0) current.toLong().toString() else "")
        }
        AlertDialog.Builder(context).setTitle("মাসিক বাজেট নির্ধারণ").setView(input)
            .setNegativeButton("বাতিল", null).setPositiveButton("সংরক্ষণ") { _, _ ->
                val value = input.text.toString().toDoubleOrNull()
                if (value != null && value > 0) { BudgetSavingsStore.setBudget(context, value); render() }
            }.show()
    }

    private fun goalDialog(existing: SavingsGoal? = null) {
        val form = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 8), UiKit.dp(context, 4), UiKit.dp(context, 8), UiKit.dp(context, 2)) }
        val name = EditText(context).apply { hint = "লক্ষ্যের নাম"; setText(existing?.title.orEmpty()) }
        val target = EditText(context).apply { hint = "লক্ষ্য টাকা (৳)"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(existing?.target?.toLong()?.toString().orEmpty()) }
        val saved = EditText(context).apply { hint = "এখন পর্যন্ত জমা (৳)"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(existing?.saved?.toLong()?.toString().orEmpty()) }
        form.addView(name); form.addView(target); form.addView(saved)
        AlertDialog.Builder(context).setTitle(if (existing == null) "সঞ্চয়ের লক্ষ্য যোগ" else "লক্ষ্য সম্পাদনা")
            .setView(form).setNegativeButton("বাতিল", null).setPositiveButton("সংরক্ষণ") { _, _ ->
                val t = target.text.toString().toDoubleOrNull()
                val s = saved.text.toString().toDoubleOrNull() ?: 0.0
                if (name.text.isNotBlank() && t != null && t > 0 && s >= 0) {
                    BudgetSavingsStore.saveGoal(context, SavingsGoal(existing?.id ?: System.currentTimeMillis(), name.text.toString().trim(), t, s)); render()
                }
            }.show()
    }

    private fun addSavings(goal: SavingsGoal) {
        val input = EditText(context).apply { hint = "কত টাকা জমা দেবেন?"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL }
        AlertDialog.Builder(context).setTitle("সঞ্চয়ে টাকা যোগ").setView(input).setNegativeButton("বাতিল", null)
            .setPositiveButton("যোগ করুন") { _, _ ->
                val amount = input.text.toString().toDoubleOrNull()
                if (amount != null && amount > 0) { BudgetSavingsStore.saveGoal(context, goal.copy(saved = goal.saved + amount)); render() }
            }.show()
    }

    private fun money(value: Double) = String.format(Locale.US, "%,.0f", value)
}
