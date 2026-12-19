package com.alibd.jobmate

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView

/**
 * Login and account-creation layouts approved for Job Mate.
 * Authentication callbacks are supplied by the host once Firebase Auth is configured.
 */
class AuthScreens(private val context: Context) {
    private val green = android.graphics.Color.rgb(39, 131, 77)
    private val pale = android.graphics.Color.rgb(245, 247, 250)
    private val ink = android.graphics.Color.rgb(32, 43, 37)
    private val muted = android.graphics.Color.rgb(104, 118, 109)
    private val border = android.graphics.Color.rgb(220, 227, 222)

    fun login(onLogin: (String, String, Boolean) -> Unit, onCreate: () -> Unit, onForgot: (String) -> Unit, onGoogle: () -> Unit): View {
        val root = page()
        root.addView(brand())
        val card = card()
        card.addView(label("স্বাগতম!", 23f, ink, true))
        card.addView(label("আপনার অ্যাকাউন্টে লগইন করুন", 13f, muted))
        gap(card, 18)
        val identity = field("ইমেইল বা মোবাইল নম্বর লিখুন", false)
        val passwordInput = passwordField("পাসওয়ার্ড লিখুন")
        val password = passwordInput.first
        card.addView(label("ইমেইল / মোবাইল নম্বর", 13f, ink, true))
        card.addView(identity, margin(0, 7))
        gap(card, 13)
        card.addView(label("পাসওয়ার্ড", 13f, ink, true))
        card.addView(passwordInput.second, margin(0, 7))
        val remember = CheckBox(context).apply { text = "মনে রাখুন"; textSize = 13f; setTextColor(muted) }
        val forgot = label("পাসওয়ার্ড ভুলে গেছেন?", 13f, green, true).apply {
            gravity = Gravity.END
            setOnClickListener { onForgot(identity.text.toString().trim()) }
        }
        val options = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        options.addView(remember, LinearLayout.LayoutParams(0, -2, 1f))
        options.addView(forgot)
        card.addView(options, margin(0, 5))
        val submit = action("লগইন করুন", green)
        card.addView(submit, margin(0, 17))
        submit.setOnClickListener { onLogin(identity.text.toString().trim(), password.text.toString(), remember.isChecked) }
        card.addView(separator())
        val google = outlineAction("G   Google দিয়ে লগইন")
        card.addView(google, margin(0, 13))
        google.setOnClickListener { onGoogle() }
        card.addView(linkLine("অ্যাকাউন্ট নেই? ", "নতুন অ্যাকাউন্ট তৈরি করুন", onCreate), margin(0, 18))
        root.addView(card, margin(0, 24))
        root.addView(label("নিরাপদ লগইন • Firebase Authentication", 11f, muted).apply { gravity = Gravity.CENTER }, margin(0, 18))
        return ScrollView(context).apply { isFillViewport = true; setBackgroundColor(pale); addView(root) }
    }

    fun createAccount(onCreate: (String, String, String, String) -> Unit, onLogin: () -> Unit, onGoogle: () -> Unit): View {
        val root = page()
        root.addView(brand(true))
        val card = card()
        card.addView(label("নতুন অ্যাকাউন্ট", 22f, ink, true))
        card.addView(label("Job Mate-এ আপনার অ্যাকাউন্ট তৈরি করুন", 13f, muted))
        gap(card, 15)
        val name = field("সম্পূর্ণ নাম লিখুন", false)
        val identity = field("ইমেইল বা মোবাইল নম্বর লিখুন", false)
        val passwordInput = passwordField("পাসওয়ার্ড তৈরি করুন")
        val confirmInput = passwordField("আবার পাসওয়ার্ড লিখুন")
        val password = passwordInput.first
        val confirm = confirmInput.first
        val fields = listOf(
            Triple("আপনার নাম", name, null),
            Triple("ইমেইল / মোবাইল নম্বর", identity, null),
            Triple("পাসওয়ার্ড", password, passwordInput.second),
            Triple("পাসওয়ার্ড নিশ্চিত করুন", confirm, confirmInput.second)
        )
        fields.forEachIndexed { index, item ->
            card.addView(label(item.first, 13f, ink, true))
            card.addView(item.third ?: item.second, margin(0, 6))
            if (index != 3) gap(card, 11)
        }
        val submit = action("অ্যাকাউন্ট তৈরি করুন", green)
        card.addView(submit, margin(0, 17))
        submit.setOnClickListener { onCreate(name.text.toString().trim(), identity.text.toString().trim(), password.text.toString(), confirm.text.toString()) }
        card.addView(separator())
        val google = outlineAction("G   Google দিয়ে অ্যাকাউন্ট তৈরি")
        card.addView(google, margin(0, 13))
        google.setOnClickListener { onGoogle() }
        card.addView(linkLine("আগে থেকেই অ্যাকাউন্ট আছে? ", "লগইন করুন", onLogin), margin(0, 18))
        root.addView(card, margin(0, 20))
        root.addView(label("আপনার অ্যাকাউন্টের তথ্য নিরাপদে সংরক্ষিত থাকবে", 11f, muted).apply { gravity = Gravity.CENTER }, margin(0, 15))
        return ScrollView(context).apply { isFillViewport = true; setBackgroundColor(pale); addView(root) }
    }

    // Extra top spacing moves the complete auth content lower on the screen.
    private fun page() = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(54), dp(18), dp(24))
        setBackgroundColor(pale)
    }
    private fun brand(compact: Boolean = false): View {
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        val mark = ImageView(context).apply {
            setImageResource(R.drawable.job_mate_logo)
            contentDescription = "Job Mate logo"
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = shape(android.graphics.Color.rgb(229, 241, 233), 20)
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        box.addView(mark, LinearLayout.LayoutParams(dp(76), dp(76)))
        box.addView(label("Job Mate", if (compact) 23f else 25f, android.graphics.Color.rgb(24, 61, 42), true).apply { gravity = Gravity.CENTER }, margin(0, 7))
        box.addView(label("আপনার চাকরির প্রস্তুতির সঙ্গী", 12f, muted).apply { gravity = Gravity.CENTER })
        return box
    }
    private fun card() = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(20), dp(18), dp(20))
        background = shape(android.graphics.Color.WHITE, 18, border)
        elevation = dp(2).toFloat()
    }
    private fun field(hintText: String, secret: Boolean) = EditText(context).apply {
        hint = hintText
        textSize = 14f
        setSingleLine(true)
        setTextColor(ink)
        setHintTextColor(android.graphics.Color.rgb(138, 149, 142))
        inputType = if (secret) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD else InputType.TYPE_CLASS_TEXT
        setPadding(dp(14), 0, dp(14), 0)
        background = shape(android.graphics.Color.WHITE, 11, border)
        minHeight = dp(50)
    }
    private fun passwordField(hintText: String): Pair<EditText, View> {
        val input = EditText(context).apply {
            hint = hintText
            textSize = 14f
            setSingleLine(true)
            setTextColor(ink)
            setHintTextColor(android.graphics.Color.rgb(138, 149, 142))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            transformationMethod = PasswordTransformationMethod.getInstance()
            setPadding(dp(14), 0, dp(8), 0)
            background = null
        }
        val eye = TextView(context).apply {
            text = "◉"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(muted)
            contentDescription = "পাসওয়ার্ড দেখান"
            setOnClickListener {
                val visible = input.transformationMethod is PasswordTransformationMethod
                val cursor = input.selectionStart.coerceAtLeast(0)
                input.transformationMethod = if (visible) HideReturnsTransformationMethod.getInstance()
                    else PasswordTransformationMethod.getInstance()
                input.setSelection(cursor.coerceAtMost(input.text.length))
                text = if (visible) "◎" else "◉"
                contentDescription = if (visible) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান"
            }
        }
        val shell = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(android.graphics.Color.WHITE, 11, border)
            minimumHeight = dp(50)
            setPadding(dp(8), 0, dp(8), 0)
            addView(input, LinearLayout.LayoutParams(0, -1, 1f))
            addView(eye, LinearLayout.LayoutParams(dp(42), -1))
        }
        return input to shell
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(context).apply {
        text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD)
        includeFontPadding = true
    }
    private fun action(value: String, color: Int) = TextView(context).apply {
        text = value; textSize = 15f; gravity = Gravity.CENTER; setTextColor(-1); setTypeface(typeface, Typeface.BOLD)
        minHeight = dp(50); background = shape(color, 11)
    }
    private fun outlineAction(value: String) = TextView(context).apply {
        text = value; textSize = 14f; gravity = Gravity.CENTER; setTextColor(ink)
        minHeight = dp(50); background = shape(-1, 11, border)
    }
    private fun separator(): View {
        val row = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        val line1 = View(context).apply { setBackgroundColor(border) }
        val line2 = View(context).apply { setBackgroundColor(border) }
        row.addView(line1, LinearLayout.LayoutParams(0, dp(1), 1f))
        row.addView(label("  অথবা  ", 11f, muted))
        row.addView(line2, LinearLayout.LayoutParams(0, dp(1), 1f))
        return row.apply { setPadding(0, dp(15), 0, dp(2)) }
    }
    private fun linkLine(prefix: String, link: String, click: () -> Unit) =
        LinearLayout(context).apply {
            gravity = Gravity.CENTER
            addView(label(prefix, 12f, muted))
            addView(label(link, 12f, green, true).apply { setOnClickListener { click() } })
        }
    private fun shape(color: Int, radius: Int, stroke: Int = color) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), stroke)
    }
    private fun gap(parent: LinearLayout, height: Int) { parent.addView(View(context), LinearLayout.LayoutParams(1, dp(height))) }
    private fun margin(left: Int, top: Int) = LinearLayout.LayoutParams(-1, -2).apply { leftMargin = dp(left); topMargin = dp(top) }
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density + .5f).toInt()
}
