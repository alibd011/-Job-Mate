package com.alibd.jobmate

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object PersonalInformationStore {
    private const val PREFS = "jobmate_secure_profile"
    private const val KEY_DATA = "personal_information"
    private const val KEY_ALIAS = "jobmate_personal_information_key"

    fun save(context: Context, info: PersonalInformation, syncCloud: Boolean = true) {
        val json = JSONObject().apply {
            put("fullNameEnglish", info.fullNameEnglish)
            put("fullNameBangla", info.fullNameBangla)
            put("fatherName", info.fatherName)
            put("motherName", info.motherName)
            put("dateOfBirth", info.dateOfBirth)
            put("gender", info.gender)
            put("maritalStatus", info.maritalStatus)
            put("nationality", info.nationality)
            put("religion", info.religion)
            put("bloodGroup", info.bloodGroup)
            put("nidNumber", info.nidNumber)
            put("birthRegistrationNumber", info.birthRegistrationNumber)
            put("passportNumber", info.passportNumber)
        }.toString().toByteArray(Charsets.UTF_8)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(json)
        val packed = cipher.iv + encrypted
        val encoded = Base64.encodeToString(packed, Base64.NO_WRAP)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DATA, encoded).apply()
        if (syncCloud) ProfileCloudSync.savePersonal(context, info)
    }

    fun get(context: Context): PersonalInformation {
        val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DATA, null) ?: return PersonalInformation()
        return try {
            val packed = Base64.decode(encoded, Base64.NO_WRAP)
            val iv = packed.copyOfRange(0, 12)
            val encrypted = packed.copyOfRange(12, packed.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            val json = JSONObject(String(cipher.doFinal(encrypted), Charsets.UTF_8))
            PersonalInformation(
                fullNameEnglish = json.optString("fullNameEnglish"),
                fullNameBangla = json.optString("fullNameBangla"),
                fatherName = json.optString("fatherName"),
                motherName = json.optString("motherName"),
                dateOfBirth = json.optString("dateOfBirth"),
                gender = json.optString("gender"),
                maritalStatus = json.optString("maritalStatus"),
                nationality = json.optString("nationality", "Bangladeshi"),
                religion = json.optString("religion"),
                bloodGroup = json.optString("bloodGroup"),
                nidNumber = json.optString("nidNumber"),
                birthRegistrationNumber = json.optString("birthRegistrationNumber"),
                passportNumber = json.optString("passportNumber")
            )
        } catch (_: Exception) {
            PersonalInformation()
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}
