package com.alibd.jobmate

import android.content.Context
import kotlin.math.roundToInt

/**
 * Profile completion is a fixed 100-point score:
 * photo 10, signature 10, personal 20, contact 10,
 * present address 10, permanent address 10,
 * SSC 10, HSC 10 and Honours 10.
 *
 * JSC is intentionally optional and never changes the score.
 */
object ProfileCompletionCalculator {
    fun calculate(context: Context): Int {
        val personal = PersonalInformationStore.get(context)
        val contact = ContactInformationStore.get(context)
        val address = AddressInformationStore.get(context)
        val education = EducationStore.get(context)

        var score = 0.0

        if (ProfileMediaStore.path(context, "photo") != null) score += 10.0
        if (ProfileMediaStore.path(context, "signature") != null) score += 10.0

        // Personal Information: five required items, 4 points each.
        val hasName = personal.fullNameEnglish.isNotBlank() || personal.fullNameBangla.isNotBlank()
        if (hasName) score += 4.0
        if (personal.fatherName.isNotBlank()) score += 4.0
        if (personal.motherName.isNotBlank()) score += 4.0
        if (personal.dateOfBirth.isNotBlank()) score += 4.0
        if (personal.gender.isNotBlank()) score += 4.0

        // Contact Information: mobile and email, 5 points each.
        if (contact.mobileNumber.isNotBlank()) score += 5.0
        if (contact.emailAddress.isNotBlank()) score += 5.0

        // Each address section is worth 10 points across its six fields.
        score += addressScore(address.present)
        val permanent = if (address.sameAsPresent) address.present else address.permanent
        score += addressScore(permanent)

        // Education: only SSC, HSC and Honours contribute.
        // JSC is optional and intentionally excluded.
        if (hasEducation(education, "ssc")) score += 10.0
        if (hasEducation(education, "hsc")) score += 10.0
        if (hasEducation(education, "honours")) score += 10.0

        return score.roundToInt().coerceIn(0, 100)
    }

    private fun addressScore(part: AddressPart): Double {
        val completed = listOf(
            part.division,
            part.district,
            part.upazila,
            part.postOffice,
            part.postCode,
            part.villageRoadHouse
        ).count { it.isNotBlank() }
        return completed * (10.0 / 6.0)
    }

    private fun hasEducation(records: List<EducationRecord>, level: String): Boolean {
        return records.any { record ->
            val degree = record.degree.trim().lowercase()
            val matches = when (level) {
                "ssc" -> degree.startsWith("ssc")
                "hsc" -> degree.startsWith("hsc")
                "honours" -> degree.startsWith("honours") ||
                    degree.startsWith("honors") ||
                    degree.startsWith("স্নাতক")
                else -> false
            }
            matches &&
                record.institute.isNotBlank() &&
                record.passingYear.isNotBlank() &&
                record.result.isNotBlank()
        }
    }
}
