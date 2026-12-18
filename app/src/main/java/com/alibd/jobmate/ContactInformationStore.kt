package com.alibd.jobmate

import android.content.Context

object ContactInformationStore {
    private const val PREFS = "jobmate_contact_information"

    fun save(context: Context, info: ContactInformation, syncCloud: Boolean = true) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("mobile_number", info.mobileNumber)
            .putString("email_address", info.emailAddress)
            .apply()
        if (syncCloud) ProfileCloudSync.saveContact(info)
    }

    fun get(context: Context): ContactInformation {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ContactInformation(
            mobileNumber = prefs.getString("mobile_number", "").orEmpty(),
            emailAddress = prefs.getString("email_address", "").orEmpty()
        )
    }
}
