package com.alibd.jobmate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast

class ProfilePhotoSignatureForm(private val activity: Activity) {
    companion object {
        const val REQUEST_PHOTO = 7311
        const val REQUEST_SIGNATURE = 7312
    }

    private lateinit var photoStatus: android.widget.TextView
    private lateinit var signatureStatus: android.widget.TextView
    private lateinit var photoPreview: ImageView
    private lateinit var signaturePreview: ImageView
    private lateinit var root: LinearLayout

    fun create(): View {
        val english = AppPreferences.isEnglish(activity)
        root = UiKit.vertical(activity).apply { setPadding(UiKit.dp(activity, 16), UiKit.dp(activity, 14), UiKit.dp(activity, 16), UiKit.dp(activity, 18)) }
        root.addView(UiKit.sectionTitle(activity,
            if (english) "Profile Photo & Signature" else "ছবি ও স্বাক্ষর",
            if (english) "Automatic resize and compression" else "স্বয়ংক্রিয় Resize ও Compress"))
        UiKit.addGap(root, 14)
        root.addView(mediaCard("Profile Photo", "300 × 300 px • Under 100 KB", "photo"))
        UiKit.addGap(root, 10)
        root.addView(mediaCard("Signature", "300 × 80 px • Under 50 KB", "signature"))
        UiKit.addGap(root, 12)
        root.addView(UiKit.text(activity,
            if (english) "JPG and PNG supported. Images are saved on this device." else "JPG ও PNG সাপোর্ট করে। ছবি এই ডিভাইসেই সংরক্ষিত থাকবে।",
            10f, AppColors.muted))
        refresh()
        return root
    }

    private fun mediaCard(title: String, rule: String, type: String): LinearLayout {
        val card = UiKit.card(activity, 12)
        card.addView(UiKit.text(activity, title, 14f, AppColors.ink, true))
        card.addView(UiKit.text(activity, rule, 10f, AppColors.muted))
        UiKit.addGap(card, 8)
        val preview = ImageView(activity).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = UiKit.rounded(AppColors.background, 10)
            if (type == "photo") layoutParams = LinearLayout.LayoutParams(UiKit.dp(activity, 104), UiKit.dp(activity, 104))
            else layoutParams = LinearLayout.LayoutParams(UiKit.dp(activity, 180), UiKit.dp(activity, 52))
        }
        if (type == "photo") photoPreview = preview else signaturePreview = preview
        card.addView(preview)
        val status = UiKit.text(activity, "Not added", 10f, AppColors.muted).apply {
            setPadding(UiKit.dp(activity, 0), UiKit.dp(activity, 5), UiKit.dp(activity, 0), UiKit.dp(activity, 5))
        }
        if (type == "photo") photoStatus = status else signatureStatus = status
        card.addView(status)
        val actions = UiKit.horizontal(activity)
        actions.addView(actionButton(if (type == "photo") "Upload photo" else "Upload signature") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                setType("image/*")
            }
            activity.startActivityForResult(intent, if (type == "photo") REQUEST_PHOTO else REQUEST_SIGNATURE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(actionButton("Remove") { 
            ProfileMediaStore.remove(activity, type)
            refresh()
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = 8 })
        card.addView(actions)
        return card
    }

    private fun actionButton(label: String, click: () -> Unit): android.widget.TextView =
        UiKit.text(activity, label, 11f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(activity, 8), UiKit.dp(activity, 9), UiKit.dp(activity, 8), UiKit.dp(activity, 9))
            background = UiKit.rounded(AppColors.primaryLight, 9)
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK || data?.data == null) return
        val type = when (requestCode) {
            REQUEST_PHOTO -> "photo"
            REQUEST_SIGNATURE -> "signature"
            else -> return
        }
        try {
            activity.contentResolver.takePersistableUriPermission(
                data.data!!, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }
        try {
            val saved = ProfileMediaStore.save(activity, data.data!!, type)
            Toast.makeText(activity,
                if (type == "photo") "Photo compressed: ${saved.bytes / 1024.0} KB" else "Signature compressed: ${saved.bytes / 1024.0} KB",
                Toast.LENGTH_SHORT).show()
            refresh()
        } catch (e: Exception) {
            Toast.makeText(activity, e.message ?: "ছবি সংরক্ষণ করা যায়নি", Toast.LENGTH_LONG).show()
        }
    }

    private fun refresh() {
        show("photo", photoPreview, photoStatus)
        show("signature", signaturePreview, signatureStatus)
    }

    private fun show(type: String, image: ImageView, status: android.widget.TextView) {
        val path = ProfileMediaStore.path(activity, type)
        if (path == null) {
            image.setImageDrawable(null)
            status.text = "Not added"
            return
        }
        image.setImageBitmap(BitmapFactory.decodeFile(path))
        status.text = "${ProfileMediaStore.bytes(activity, type) / 1024.0} KB • Saved"
    }
}