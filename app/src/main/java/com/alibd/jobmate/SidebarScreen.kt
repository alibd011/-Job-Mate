package com.alibd.jobmate
import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
class SidebarScreen(private val context: Context, private val nav: AppNavigator) {
    fun show() {
        val dialog = Dialog(context)
        val panel = UiKit.vertical(context, AppColors.background).apply { setPadding(20, 28, 20, 20) }
        val top = UiKit.horizontal(context)
        val avatar = UiKit.text(context, "J", 22f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.primaryLight, 28)
        }
        top.addView(avatar, LinearLayout.LayoutParams(54, 54))
        val identity = UiKit.vertical(context, AppColors.background).apply { setPadding(12, 0, 0, 0) }
        identity.addView(UiKit.text(context, "JobMate ব্যবহারকারী", 16f, AppColors.ink, true))
        identity.addView(UiKit.text(context, "আপনার প্রোফাইল", 11f, AppColors.muted))
        top.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(UiKit.text(context, "✕", 20f, AppColors.muted, true).apply { setOnClickListener { dialog.dismiss() } })
        panel.addView(top)
        UiKit.addGap(panel, 24)
        panel.addView(UiKit.text(context, "মেনু", 12f, AppColors.muted, true))
        UiKit.addGap(panel, 10)
        AppTab.values().forEach { tab ->
            panel.addView(UiKit.actionRow(context, tab.label, "JobMate " + tab.label, tab.icon) {
                dialog.dismiss()
                nav.openTab(tab)
            })
            UiKit.addGap(panel, 8)
        }
        UiKit.addGap(panel, 14)
        panel.addView(UiKit.text(context, "সেটিংস", 12f, AppColors.muted, true))
        UiKit.addGap(panel, 8)
        panel.addView(UiKit.actionRow(context, "ভাষা", "বাংলা / English", "文") { })
        UiKit.addGap(panel, 8)
        panel.addView(UiKit.actionRow(context, "ডার্ক মোড", "থিম সেটিংস", "◐") { })
        dialog.setContentView(panel)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }
}
