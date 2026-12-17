package com.alibd.jobmate

import android.content.Context
import android.widget.EditText
import android.widget.LinearLayout

object ProfileFormFields {
    fun add(parent: LinearLayout, context: Context, label: String, hint: String) {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val field = EditText(context).apply {
            this.hint = hint
            textSize = 14f
            setSingleLine(true)
            setPadding(14, 8, 14, 8)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        parent.addView(field, UiKit.params(-1, 50, 5))
        UiKit.addGap(parent, 12)
    }
}
