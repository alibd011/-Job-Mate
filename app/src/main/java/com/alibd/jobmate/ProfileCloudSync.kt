package com.alibd.jobmate

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import org.json.JSONArray
import org.json.JSONObject

object ProfileCloudSync {
    private fun document() = FirebaseAuth.getInstance().currentUser?.uid?.let { uid ->
        FirebaseFirestore.getInstance().collection("users").document(uid)
            .collection("profile").document("details")
    }

    fun savePersonal(context: Context, info: PersonalInformation) {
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
        }
        document()?.set(mapOf("personal" to json.toString()), SetOptions.merge())
    }

    fun saveContact(info: ContactInformation) {
        val json = JSONObject().apply {
            put("mobileNumber", info.mobileNumber)
            put("emailAddress", info.emailAddress)
        }
        document()?.set(mapOf("contact" to json.toString()), SetOptions.merge())
    }

    fun saveAddress(info: AddressInformation) {
        fun part(value: AddressPart) = JSONObject().apply {
            put("division", value.division)
            put("district", value.district)
            put("upazila", value.upazila)
            put("postOffice", value.postOffice)
            put("postCode", value.postCode)
            put("villageRoadHouse", value.villageRoadHouse)
        }
        val json = JSONObject().apply {
            put("present", part(info.present))
            put("permanent", part(info.permanent))
            put("sameAsPresent", info.sameAsPresent)
        }
        document()?.set(mapOf("address" to json.toString()), SetOptions.merge())
    }

    fun saveEducation(records: List<EducationRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(JSONObject().apply {
                put("degree", record.degree)
                put("group", record.group)
                put("board", record.board)
                put("year", record.passingYear)
                put("resultType", record.resultType)
                put("result", record.result)
                put("roll", record.roll)
                put("registration", record.registration)
                put("institute", record.institute)
            })
        }
        document()?.set(mapOf("education" to array.toString()), SetOptions.merge())
    }

    fun restore(context: Context) {
        val ref = document() ?: return
        ref.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) return@addOnSuccessListener
            try {
                snapshot.getString("personal")?.let { raw ->
                    val j = JSONObject(raw)
                    val local = PersonalInformationStore.get(context)
                    PersonalInformationStore.save(context, local.copy(
                        fullNameEnglish = j.optString("fullNameEnglish"),
                        fullNameBangla = j.optString("fullNameBangla"),
                        fatherName = j.optString("fatherName"),
                        motherName = j.optString("motherName"),
                        dateOfBirth = j.optString("dateOfBirth"),
                        gender = j.optString("gender"),
                        maritalStatus = j.optString("maritalStatus"),
                        nationality = j.optString("nationality", "Bangladeshi"),
                        religion = j.optString("religion"),
                        bloodGroup = j.optString("bloodGroup")
                    ), syncCloud = false)
                }
                snapshot.getString("contact")?.let { raw ->
                    val j = JSONObject(raw)
                    ContactInformationStore.save(context, ContactInformation(
                        j.optString("mobileNumber"), j.optString("emailAddress")
                    ), syncCloud = false)
                }
                snapshot.getString("address")?.let { raw ->
                    val j = JSONObject(raw)
                    fun part(key: String) = j.optJSONObject(key)?.let { p ->
                        AddressPart(
                            p.optString("division"), p.optString("district"),
                            p.optString("upazila"), p.optString("postOffice"),
                            p.optString("postCode"), p.optString("villageRoadHouse")
                        )
                    } ?: AddressPart()
                    AddressInformationStore.save(context, AddressInformation(
                        part("present"), part("permanent"), j.optBoolean("sameAsPresent")
                    ), syncCloud = false)
                }
                snapshot.getString("education")?.let { raw ->
                    val array = JSONArray(raw)
                    val records = MutableList(array.length()) { index ->
                        val item = array.getJSONObject(index)
                        EducationRecord(
                            item.optString("degree"), item.optString("group"),
                            item.optString("board"), item.optString("year"),
                            item.optString("resultType"), item.optString("result"),
                            item.optString("roll"), item.optString("registration"),
                            item.optString("institute")
                        )
                    }
                    EducationStore.save(context, records, syncCloud = false)
                }
            } catch (_: Exception) {
                // Keep the locally saved profile intact if a cloud record is malformed.
            }
        }
    }
}
