package com.alibd.jobmate

import android.content.Context
import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Portable, passphrase-protected encryption for Teletalk credentials. */
object TeletalkCloudSync {
    private const val ITERATIONS = 210_000

    fun encryptCredentials(userId: String, password: String, recoveryPassphrase: String): String {
        require(recoveryPassphrase.length >= 12) { "Recovery passphrase must be at least 12 characters." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val spec = PBEKeySpec(recoveryPassphrase.toCharArray(), salt, ITERATIONS, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        val payload = JSONObject().put("userId", userId).put("password", password).toString()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(payload.toByteArray(StandardCharsets.UTF_8))
        return listOf("v1", Base64.encodeToString(salt, Base64.NO_WRAP),
            Base64.encodeToString(iv, Base64.NO_WRAP), Base64.encodeToString(encrypted, Base64.NO_WRAP)).joinToString(":")
    }

    fun decryptCredentials(envelope: String, recoveryPassphrase: String): Pair<String, String> {
        val parts = envelope.split(":")
        require(parts.size == 4 && parts[0] == "v1") { "Unsupported credential format." }
        val salt = Base64.decode(parts[1], Base64.NO_WRAP)
        val iv = Base64.decode(parts[2], Base64.NO_WRAP)
        val cipherText = Base64.decode(parts[3], Base64.NO_WRAP)
        val spec = PBEKeySpec(recoveryPassphrase.toCharArray(), salt, ITERATIONS, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(128, iv))
        val json = JSONObject(String(cipher.doFinal(cipherText), StandardCharsets.UTF_8))
        return Pair(json.optString("userId"), json.optString("password"))
    }

    fun syncApplication(context: Context, app: ApplicationRecord) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            val data = hashMapOf(
                "id" to app.id, "title" to app.title, "organization" to app.organization,
                "position" to app.position, "appliedDate" to app.appliedDate, "status" to app.status,
                "applicationId" to app.applicationId, "mobile" to app.mobile,
                "encryptedCredentials" to app.encryptedCloudCredentials,
                "updatedAt" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("applications").document(app.id).set(data)
        } catch (_: Exception) { }
    }

    fun deleteApplication(context: Context, id: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("applications").document(id).delete()
        } catch (_: Exception) { }
    }

    fun restoreApplications(context: Context) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("applications").get().addOnSuccessListener { snapshot ->
                    val records = snapshot.documents.mapNotNull { doc ->
                        ApplicationRecord(
                            id = doc.getString("id") ?: doc.id,
                            title = doc.getString("title") ?: "",
                            organization = doc.getString("organization") ?: "",
                            appliedDate = doc.getLong("appliedDate") ?: 0L,
                            status = doc.getString("status") ?: "",
                            position = doc.getString("position") ?: "",
                            applicationId = doc.getString("applicationId") ?: "",
                            mobile = doc.getString("mobile") ?: "",
                            encryptedCloudCredentials = doc.getString("encryptedCredentials") ?: ""
                        )
                    }
                    SavedJobStore.mergeCloudApplications(context, records)
                }
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("savedJobs").get().addOnSuccessListener { snapshot ->
                    val jobs = snapshot.documents.mapNotNull { doc ->
                        val id = doc.getString("id") ?: doc.id
                        val deadlineValue = doc.getLong("deadline")
                        SavedJobRecord(
                            id = id,
                            title = doc.getString("title") ?: "",
                            organization = doc.getString("organization") ?: "",
                            url = doc.getString("url") ?: "",
                            applyUrl = doc.getString("applyUrl") ?: "",
                            deadline = deadlineValue
                        )
                    }
                    SavedJobStore.mergeCloudSavedJobs(context, jobs)
                }
        } catch (_: Exception) { }
    }

    private fun savedJobDocumentId(id: String): String =
        Base64.encodeToString(id.toByteArray(StandardCharsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

    fun syncSavedJob(job: SavedJobRecord) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            val data = hashMapOf<String, Any>(
                "id" to job.id, "title" to job.title, "organization" to job.organization,
                "url" to job.url, "applyUrl" to job.applyUrl,
                "updatedAt" to System.currentTimeMillis()
            )
            job.deadline?.let { data["deadline"] = it }
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("savedJobs").document(savedJobDocumentId(job.id)).set(data)
        } catch (_: Exception) { }
    }

    fun deleteSavedJob(id: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("savedJobs").document(savedJobDocumentId(id)).delete()
        } catch (_: Exception) { }
    }
}
