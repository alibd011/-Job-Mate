package com.alibd.jobmate

import android.content.Context
import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Portable, passphrase-protected encryption for Teletalk credentials.
 * The recovery passphrase is never stored or uploaded.
 */
object TeletalkCloudSync {
    private const val ITERATIONS = 210_000

    fun encryptCredentials(userId: String, password: String, recoveryPassphrase: String): String {
        require(recoveryPassphrase.length >= 12) { "Recovery passphrase must be at least 12 characters." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val spec = PBEKeySpec(recoveryPassphrase.toCharArray(), salt, ITERATIONS, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        val key = SecretKeySpec(keyBytes, "AES")
        val payload = JSONObject().put("userId", userId).put("password", password).toString()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(payload.toByteArray(Charsets.UTF_8))
        return listOf(
            "v1",
            Base64.encodeToString(salt, Base64.NO_WRAP),
            Base64.encodeToString(iv, Base64.NO_WRAP),
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        ).joinToString(":")
    }

    fun syncApplication(context: Context, app: ApplicationRecord) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        if (app.encryptedCloudCredentials.isBlank()) return
        val data = hashMapOf(
            "id" to app.id,
            "title" to app.title,
            "organization" to app.organization,
            "position" to app.position,
            "appliedDate" to app.appliedDate,
            "status" to app.status,
            "applicationId" to app.applicationId,
            "mobile" to app.mobile,
            "encryptedCredentials" to app.encryptedCloudCredentials,
            "updatedAt" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("applications").document(app.id)
            .set(data)
    }
}
