package com.alibd.jobmate

import android.content.Context
import org.json.JSONObject

object AddressInformationStore {
    private const val PREFS = "jobmate_address_information"
    private const val KEY = "address_information"

    fun save(context: Context, info: AddressInformation, syncCloud: Boolean = true) {
        val json = JSONObject().apply {
            put("present", info.present.toJson())
            put("permanent", info.permanent.toJson())
            put("sameAsPresent", info.sameAsPresent)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, json.toString()).apply()
        if (syncCloud) ProfileCloudSync.saveAddress(info)
    }

    fun get(context: Context): AddressInformation {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return AddressInformation()
        return try {
            val json = JSONObject(raw)
            AddressInformation(
                present = json.optJSONObject("present")?.toPart() ?: AddressPart(),
                permanent = json.optJSONObject("permanent")?.toPart() ?: AddressPart(),
                sameAsPresent = json.optBoolean("sameAsPresent", false)
            )
        } catch (_: Exception) {
            AddressInformation()
        }
    }

    private fun AddressPart.toJson() = JSONObject().apply {
        put("division", division)
        put("district", district)
        put("upazila", upazila)
        put("postOffice", postOffice)
        put("postCode", postCode)
        put("villageRoadHouse", villageRoadHouse)
    }

    private fun JSONObject.toPart() = AddressPart(
        division = optString("division"),
        district = optString("district"),
        upazila = optString("upazila"),
        postOffice = optString("postOffice"),
        postCode = optString("postCode"),
        villageRoadHouse = optString("villageRoadHouse")
    )
}
