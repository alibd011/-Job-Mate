package com.alibd.jobmate

import android.app.Activity
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

object JobMateAuth {
    fun auth(activity: Activity): FirebaseAuth? = try {
        if (FirebaseApp.getApps(activity).isEmpty()) {
            FirebaseApp.initializeApp(activity)
        }
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    fun unavailable(activity: Activity) {
        Toast.makeText(activity, "Firebase সেটআপ সম্পূর্ণ হলে লগইন চালু হবে।", Toast.LENGTH_LONG).show()
    }
}
