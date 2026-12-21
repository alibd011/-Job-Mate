package com.alibd.jobmate

import android.app.AlertDialog
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminPanelScreen(
    private val context: Context,
    private val close: () -> Unit,
    private val openJobs: () -> Unit,
    private val openNotices: () -> Unit
) {
    private val adminSectionTop = UiKit.text(context, "Admin সদস্য", 16f, AppColors.ink, true)
    private val db = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    private val page = UiKit.vertical(context, AppColors.background)

    fun create(): android.view.View {
        page.setPadding(UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 24))
        val scroll = ScrollView(context).apply { isFillViewport = true; addView(page) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.text(context, "Admin Panel", 22f, AppColors.ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "×", 28f, AppColors.ink, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { close() }
        }, LinearLayout.LayoutParams(UiKit.dp(context, 42), UiKit.dp(context, 42)))
        page.addView(header)
        page.addView(UiKit.text(context, "Job Mate পরিচালনা", 12f, AppColors.muted))
        UiKit.addGap(page, 16)
        val cards = listOf(
            Triple("চাকরির সার্কুলার", "সার্কুলার পরিচালনা", android.R.drawable.ic_menu_agenda),
            Triple("নোটিশ", "পরীক্ষা ও ফলাফল নোটিশ", android.R.drawable.ic_dialog_info),
            Triple("Announcement", "অ্যাপের ঘোষণা ও আপডেট", android.R.drawable.ic_dialog_email),
            Triple("ইউজার ব্যবস্থাপনা", "অ্যাপ ব্যবহারকারীদের তথ্য", android.R.drawable.ic_menu_myplaces)
        )
        cards.forEach { item ->
            val card = UiKit.horizontal(context).apply {
                setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14))
                background = UiKit.rounded(AppColors.white, 15, AppColors.border)
            }
            card.addView(android.widget.ImageView(context).apply {
                setImageResource(item.third); setColorFilter(AppColors.primary)
            }, LinearLayout.LayoutParams(UiKit.dp(context, 34), UiKit.dp(context, 34)))
            val labels = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 12), 0, 0, 0) }
            labels.addView(UiKit.text(context, item.first, 14f, AppColors.ink, true))
            labels.addView(UiKit.text(context, item.second, 10f, AppColors.muted))
            card.addView(labels)
            card.setOnClickListener {
                when (item.first) {
                    "চাকরির সার্কুলার" -> { close(); openJobs() }
                    "নোটিশ" -> { close(); openNotices() }
                    "Announcement" -> showAnnouncements()
                    else -> AlertDialog.Builder(context)
                        .setTitle("ইউজার ব্যবস্থাপনা")
                        .setMessage("এই অংশে বর্তমানে Admin সদস্যদের যোগ/বাদ দেওয়ার ব্যবস্থা আছে। সাধারণ ব্যবহারকারীর ব্যক্তিগত তথ্য নিরাপদ রাখতে আলাদা সুরক্ষিত সার্ভার ব্যবস্থা প্রয়োজন।")
                        .setPositiveButton("Admin তালিকা দেখুন") { _, _ ->
                            adminSectionTop.post { scroll.smoothScrollTo(0, adminSectionTop.top) }
                        }
                        .setNegativeButton("বন্ধ", null)
                        .show()
                }
            }
            page.addView(card)
            UiKit.addGap(page, 9)
        }
        UiKit.addGap(page, 8)
        page.addView(adminSectionTop)
        page.addView(UiKit.text(context, "একাধিক Admin যোগ বা বাদ দিতে পারবেন।", 11f, AppColors.muted))
        UiKit.addGap(page, 9)
        val add = UiKit.text(context, "+ নতুন Admin যোগ করুন", 13f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            setPadding(12, UiKit.dp(context, 13), 12, UiKit.dp(context, 13))
            background = UiKit.rounded(AppColors.primaryLight, 13)
            setOnClickListener { showAddAdmin() }
        }
        page.addView(add)
        UiKit.addGap(page, 10)
        val list = UiKit.vertical(context)
        page.addView(list)
        db.collection("admins").get().addOnSuccessListener { snapshot ->
            list.removeAllViews()
            if (snapshot.isEmpty) {
                list.addView(UiKit.text(context, "এখনো কোনো Admin যোগ করা হয়নি।", 11f, AppColors.muted))
            }
            snapshot.documents.forEach { doc ->
                val row = UiKit.horizontal(context).apply {
                    setPadding(UiKit.dp(context, 12), UiKit.dp(context, 11), UiKit.dp(context, 12), UiKit.dp(context, 11))
                    background = UiKit.rounded(AppColors.white, 12, AppColors.border)
                }
                val details = UiKit.vertical(context)
                details.addView(UiKit.text(context, doc.getString("email") ?: doc.id, 12f, AppColors.ink, true))
                details.addView(UiKit.text(context, doc.getString("role") ?: "admin", 10f, AppColors.muted))
                row.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
                if (doc.id != uid && doc.getString("role") != "super_admin") {
                    row.addView(UiKit.text(context, "বাদ দিন", 11f, android.graphics.Color.RED, true).apply {
                        setOnClickListener {
                            AlertDialog.Builder(context).setMessage("এই Admin-কে বাদ দেবেন?")
                                .setNegativeButton("না", null)
                                .setPositiveButton("হ্যাঁ") { _, _ ->
                                    db.collection("admins").document(doc.id).delete()
                                        .addOnSuccessListener { Toast.makeText(context, "Admin বাদ দেওয়া হয়েছে।", Toast.LENGTH_SHORT).show(); list.removeView(row) }
                                        .addOnFailureListener { showError(it.message) }
                                }.show()
                        }
                    })
                }
                list.addView(row)
                UiKit.addGap(list, 6)
            }
        }.addOnFailureListener { showError(it.message) }
        return scroll
    }


    private fun showAnnouncements() {
        val dialog = AlertDialog.Builder(context).create()
        val layout = UiKit.vertical(context, AppColors.background).apply {
            setPadding(UiKit.dp(context, 18), UiKit.dp(context, 14), UiKit.dp(context, 18), UiKit.dp(context, 14))
        }
        val scroll = ScrollView(context).apply { addView(layout) }
        layout.addView(UiKit.text(context, "Announcement পরিচালনা", 19f, AppColors.ink, true))
        UiKit.addGap(layout, 10)
        val addButton = UiKit.text(context, "+ নতুন ঘোষণা", 13f, AppColors.primary, true).apply {
            gravity = Gravity.CENTER
            setPadding(12, UiKit.dp(context, 12), 12, UiKit.dp(context, 12))
            background = UiKit.rounded(AppColors.primaryLight, 12)
            setOnClickListener { editAnnouncement(null) { loadAnnouncements(layout) } }
        }
        layout.addView(addButton)
        UiKit.addGap(layout, 10)
        val items = UiKit.vertical(context)
        layout.addView(items)
        loadAnnouncements(items)
        dialog.setView(scroll)
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "বন্ধ") { _, _ -> dialog.dismiss() }
        dialog.show()
    }

    private fun loadAnnouncements(container: LinearLayout) {
        container.removeAllViews()
        db.collection("announcements").orderBy("updatedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    container.addView(UiKit.text(context, "এখনো কোনো ঘোষণা নেই।", 12f, AppColors.muted))
                }
                snapshot.documents.forEach { doc ->
                    val row = UiKit.vertical(context, AppColors.white).apply {
                        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
                        background = UiKit.rounded(AppColors.white, 12, AppColors.border)
                    }
                    row.addView(UiKit.text(context, doc.getString("title") ?: "শিরোনাম নেই", 13f, AppColors.ink, true))
                    row.addView(UiKit.text(context, doc.getString("message") ?: "", 11f, AppColors.muted))
                    val actions = UiKit.horizontal(context)
                    actions.addView(UiKit.text(context, "সম্পাদনা", 11f, AppColors.primary, true).apply {
                        setPadding(0, UiKit.dp(context, 8), UiKit.dp(context, 18), 0)
                        setOnClickListener { editAnnouncement(doc.id) { loadAnnouncements(container) } }
                    })
                    actions.addView(UiKit.text(context, "মুছুন", 11f, android.graphics.Color.RED, true).apply {
                        setPadding(0, UiKit.dp(context, 8), 0, 0)
                        setOnClickListener {
                            AlertDialog.Builder(context).setMessage("এই ঘোষণা মুছে ফেলবেন?")
                                .setNegativeButton("না", null)
                                .setPositiveButton("হ্যাঁ") { _, _ ->
                                    db.collection("announcements").document(doc.id).delete()
                                        .addOnSuccessListener { loadAnnouncements(container); Toast.makeText(context, "ঘোষণা মুছে ফেলা হয়েছে।", Toast.LENGTH_SHORT).show() }
                                        .addOnFailureListener { showError(it.message) }
                                }.show()
                        }
                    })
                    row.addView(actions)
                    container.addView(row)
                    UiKit.addGap(container, 7)
                }
            }
            .addOnFailureListener { showError("ঘোষণা লোড হয়নি: ${it.message}") }
    }

    private fun editAnnouncement(documentId: String?, onSaved: () -> Unit) {
        val titleInput = EditText(context).apply { hint = "ঘোষণার শিরোনাম"; setSingleLine(true) }
        val messageInput = EditText(context).apply { hint = "বিস্তারিত ঘোষণা লিখুন"; minLines = 3; gravity = Gravity.TOP }
        val form = UiKit.vertical(context).apply {
            setPadding(UiKit.dp(context, 18), 0, UiKit.dp(context, 18), 0)
            addView(titleInput)
            addView(messageInput)
        }
        val builder = AlertDialog.Builder(context).setTitle(if (documentId == null) "নতুন ঘোষণা" else "ঘোষণা সম্পাদনা")
            .setView(form)
            .setNegativeButton("বাতিল", null)
            .setPositiveButton("সংরক্ষণ", null)
        val editor = builder.create()
        editor.setOnShowListener {
            editor.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = titleInput.text.toString().trim()
                val message = messageInput.text.toString().trim()
                if (title.isBlank() || message.isBlank()) {
                    Toast.makeText(context, "শিরোনাম ও বিস্তারিত লিখুন।", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val ref = if (documentId == null) db.collection("announcements").document()
                    else db.collection("announcements").document(documentId)
                val data = hashMapOf<String, Any>(
                    "title" to title,
                    "message" to message,
                    "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "updatedBy" to uid
                )
                if (documentId == null) {
                    data["createdAt"] = com.google.firebase.firestore.FieldValue.serverTimestamp()
                    data["createdBy"] = uid
                }
                ref.set(data, com.google.firebase.firestore.SetOptions.merge())
                    .addOnSuccessListener {
                        editor.dismiss()
                        Toast.makeText(context, "ঘোষণা সংরক্ষিত হয়েছে।", Toast.LENGTH_SHORT).show()
                        onSaved()
                    }
                    .addOnFailureListener { showError(it.message) }
            }
        }
        if (documentId != null) {
            db.collection("announcements").document(documentId).get().addOnSuccessListener { doc ->
                titleInput.setText(doc.getString("title").orEmpty())
                messageInput.setText(doc.getString("message").orEmpty())
            }.addOnFailureListener { showError(it.message) }
        }
        editor.show()
    }

    private fun showAddAdmin() {
        val input = EditText(context).apply { hint = "নতুন Admin-এর Firebase UID"; setSingleLine(true) }
        AlertDialog.Builder(context).setTitle("Admin যোগ করুন")
            .setMessage("ব্যক্তির Firebase Authentication UID লিখুন।")
            .setView(input)
            .setNegativeButton("বাতিল", null)
            .setPositiveButton("যোগ করুন") { _, _ ->
                val newUid = input.text.toString().trim()
                if (newUid.isBlank() || newUid == uid) {
                    Toast.makeText(context, "সঠিক অন্য Admin-এর UID লিখুন।", Toast.LENGTH_SHORT).show()
                } else {
                    db.collection("admins").document(newUid).set(mapOf("role" to "admin", "createdBy" to uid, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
                        .addOnSuccessListener { Toast.makeText(context, "Admin যোগ হয়েছে।", Toast.LENGTH_LONG).show() }
                        .addOnFailureListener { showError(it.message) }
                }
            }.show()
    }

    private fun showError(message: String?) {
        Toast.makeText(context, "Admin তথ্য আপডেট হয়নি: ${message ?: "অজানা সমস্যা"}", Toast.LENGTH_LONG).show()
    }
}
