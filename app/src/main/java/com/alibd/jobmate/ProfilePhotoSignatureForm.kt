package com.alibd.jobmate

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.Gravity
import android.view.View
import android.app.Dialog
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast

class ProfilePhotoSignatureForm(private val activity: Activity, private val onClose: () -> Unit) {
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
        val header = UiKit.horizontal(activity)
        header.addView(UiKit.sectionTitle(activity,
            if (english) "Profile Photo & Signature" else "ছবি ও স্বাক্ষর",
            if (english) "Automatic resize and compression" else "স্বয়ংক্রিয় Resize ও Compress"),
            LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(activity, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, UiKit.dp(activity, 12), AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { onClose() }
        }, LinearLayout.LayoutParams(UiKit.dp(activity, 42), UiKit.dp(activity, 42)))
        root.addView(header)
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
        openCropEditor(data.data!!, type)
    }


    private fun openCropEditor(uri: android.net.Uri, type: String) {
        val source = try {
            activity.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        } catch (_: Exception) { null }
        if (source == null) {
            Toast.makeText(activity, "ছবিটি পড়া যাচ্ছে না", Toast.LENGTH_LONG).show()
            return
        }
        val english = AppPreferences.isEnglish(activity)
        val dialog = Dialog(activity)
        val page = UiKit.vertical(activity, AppColors.background).apply {
            setPadding(UiKit.dp(activity, 14), UiKit.dp(activity, 14), UiKit.dp(activity, 14), UiKit.dp(activity, 14))
        }
        val editorHeader = UiKit.horizontal(activity)
        editorHeader.addView(UiKit.sectionTitle(activity,
            if (type == "photo") { if (english) "Edit Profile Photo" else "প্রোফাইল ছবি সম্পাদনা" }
            else { if (english) "Edit Signature" else "স্বাক্ষর সম্পাদনা" },
            if (type == "photo") "300 × 300 px" else "300 × 80 px"),
            LinearLayout.LayoutParams(0, -2, 1f))
        editorHeader.addView(UiKit.text(activity, "×", 27f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            background = UiKit.rounded(AppColors.white, UiKit.dp(activity, 12), AppColors.border)
            isClickable = true
            isFocusable = true
            setOnClickListener { dialog.dismiss() }
        }, LinearLayout.LayoutParams(UiKit.dp(activity, 42), UiKit.dp(activity, 42)))
        page.addView(editorHeader)
        UiKit.addGap(page, 10)
        val editor = ImageCropEditorView(activity, source, type == "signature")
        page.addView(editor, LinearLayout.LayoutParams(-1, 0, 1f))
        val saveError = UiKit.text(activity, "", 11f, 0xFFD93025.toInt()).apply {
            gravity = Gravity.CENTER
        }
        page.addView(saveError)
        UiKit.addGap(page, 10)
        page.addView(UiKit.text(activity,
            if (english) "Drag to move • Pinch to zoom" else "আঙুল দিয়ে ধরে সরান • দুই আঙুলে Zoom করুন",
            11f, AppColors.muted).apply { gravity = Gravity.CENTER })
        UiKit.addGap(page, 12)
        val actions = UiKit.horizontal(activity)
        actions.addView(actionButton(if (english) "Cancel" else "বাতিল") {
            dialog.dismiss()
        }, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(actionButton(if (english) "Save" else "সংরক্ষণ") {
            try {
                saveError.text = ""
                val cropped: Bitmap = editor.croppedBitmap()
                val saved = ProfileMediaStore.saveBitmap(activity, cropped, type)
                cropped.recycle()
                Toast.makeText(activity,
                    if (english) "Saved: ${saved.bytes / 1024.0} KB" else "সংরক্ষিত: ${saved.bytes / 1024.0} KB",
                    Toast.LENGTH_SHORT).show()
                refresh()
                dialog.dismiss()
            } catch (error: Exception) {
                saveError.text = error.message ?: "ছবি সংরক্ষণ করা যায়নি। আবার চেষ্টা করুন।"
                editor.background = UiKit.rounded(AppColors.white, 10, 0xFFD93025.toInt())
            }
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = UiKit.dp(activity, 8) })
        page.addView(actions)
        dialog.setContentView(page)
        dialog.setOnDismissListener { if (!source.isRecycled) source.recycle() }
        dialog.setOnCancelListener { if (!source.isRecycled) source.recycle() }
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        )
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