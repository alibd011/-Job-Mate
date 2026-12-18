package com.alibd.jobmate

import android.app.Activity
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object JobMateAuth {
    fun auth(activity: Activity): FirebaseAuth? = try {
        if (FirebaseApp.getApps(activity).isEmpty()) {
            FirebaseApp.initializeApp(activity)
        }
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    fun saveBasicProfile(activity: Activity, name: String? = null) {
        val user = auth(activity)?.currentUser ?: return
        val profileName = name?.takeIf { it.isNotBlank() }
            ?: user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@").orEmpty()
        val values = hashMapOf<String, Any>(
            "name" to profileName,
            "email" to (user.email ?: ""),
            "updatedAt" to FieldValue.serverTimestamp(),
            "lastLoginAt" to FieldValue.serverTimestamp()
        )
        FirebaseFirestore.getInstance()
            .collection("users").document(user.uid)
            .collection("profile").document("basic")
            .set(values, SetOptions.merge())
            .addOnFailureListener {
                Toast.makeText(activity, "প্রোফাইল অনলাইনে সংরক্ষণ হয়নি। ইন্টারনেট ও Firestore Rules যাচাই করুন।", Toast.LENGTH_LONG).show()
            }
    }

    fun unavailable(activity: Activity) {
        Toast.makeText(activity, "Firebase সেটআপ সম্পূর্ণ হলে লগইন চালু হবে।", Toast.LENGTH_LONG).show()
    }
}
