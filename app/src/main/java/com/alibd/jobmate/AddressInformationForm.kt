package com.alibd.jobmate

import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner

private const val ADDRESS_PLACEHOLDER = "নির্বাচন করুন"

class AddressInformationForm(private val formContext: Context) : LinearLayout(formContext) {
    private lateinit var present: AddressFields
    private lateinit var permanent: AddressFields
    private lateinit var permanentContainer: LinearLayout
    private val sameAsPresent = CheckBox(formContext).apply {
        text = "বর্তমান ঠিকানার মতোই"
        textSize = 13f
        setTextColor(AppColors.ink)
    }

    init {
        orientation = VERTICAL
        val saved = AddressInformationStore.get(formContext)
        present = AddressFields(this, formContext, "বর্তমান ঠিকানা")
        present.set(saved.present)
        addView(sameAsPresent, LayoutParams(-1, -2))
        permanentContainer = LinearLayout(formContext).apply { orientation = VERTICAL }
        permanent = AddressFields(permanentContainer, formContext, "স্থায়ী ঠিকানা")
        permanent.set(saved.permanent)
        addView(permanentContainer, LayoutParams(-1, -2))
        sameAsPresent.isChecked = saved.sameAsPresent
        permanentContainer.visibility = if (sameAsPresent.isChecked) View.GONE else View.VISIBLE
        sameAsPresent.setOnCheckedChangeListener { _, checked ->
            permanentContainer.visibility = if (checked) View.GONE else View.VISIBLE
            if (checked) permanent.set(present.value())
        }
    }

    fun save(): Boolean {
        val currentValid = present.validate()
        val permanentValid = sameAsPresent.isChecked || permanent.validate()
        if (!currentValid || !permanentValid) return false
        val current = present.value()
        val permanentAddress = if (sameAsPresent.isChecked) current else permanent.value()
        return try {
            AddressInformationStore.save(formContext, AddressInformation(current, permanentAddress, sameAsPresent.isChecked))
            true
        } catch (_: Exception) { false }
    }
}

private class AddressFields(
    private val parent: LinearLayout,
    private val context: Context,
    title: String
) {
    private val division = spinner(title, listOf(ADDRESS_PLACEHOLDER) + BangladeshAddressData.divisions)
    private val district = spinner("জেলা", listOf(ADDRESS_PLACEHOLDER))
    private val upazila = spinner("উপজেলা / থানা", listOf(ADDRESS_PLACEHOLDER))
    private val postOffice = input("পোস্ট অফিস", "পোস্ট অফিস লিখুন")
    private val postCode = input("পোস্ট কোড", "পোস্ট কোড লিখুন", InputType.TYPE_CLASS_NUMBER)
    private val village = input("গ্রাম / রাস্তা / বাড়ি নম্বর", "ঠিকানা লিখুন")

    init {
        division.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selectedDivision = division.selectedItem?.toString().orEmpty()
                val options = BangladeshAddressData.districts[selectedDivision].orEmpty()
                district.adapter = adapter(listOf(ADDRESS_PLACEHOLDER) + options)
                upazila.adapter = adapter(listOf(ADDRESS_PLACEHOLDER))
                district.setSelection(0)
                upazila.setSelection(0)
            }
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }
        district.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selectedDistrict = district.selectedItem?.toString().orEmpty()
                val options = BangladeshAddressData.upazilas[selectedDistrict].orEmpty()
                upazila.adapter = adapter(listOf(ADDRESS_PLACEHOLDER) + options)
                upazila.setSelection(0)
            }
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }
    }

    fun set(value: AddressPart) {
        val divisionOptions = BangladeshAddressData.divisions
        division.setSelection((divisionOptions.indexOf(value.division) + 1).coerceAtLeast(0))
        val districts = BangladeshAddressData.districts[value.division].orEmpty()
        district.adapter = adapter(listOf(ADDRESS_PLACEHOLDER) + districts)
        district.setSelection((districts.indexOf(value.district) + 1).coerceAtLeast(0))
        val areas = BangladeshAddressData.upazilas[value.district].orEmpty()
        upazila.adapter = adapter(listOf(ADDRESS_PLACEHOLDER) + areas)
        upazila.setSelection((areas.indexOf(value.upazila) + 1).coerceAtLeast(0))
        postOffice.setText(value.postOffice)
        postCode.setText(value.postCode)
        village.setText(value.villageRoadHouse)
    }

    fun validate(): Boolean {
        var valid = true
        val requiredSpinners = listOf(division, district, upazila)
        requiredSpinners.forEach { field ->
            val ok = field.selectedItem?.toString().orEmpty() != ADDRESS_PLACEHOLDER &&
                field.selectedItem?.toString().orEmpty().isNotBlank()
            field.background = UiKit.rounded(AppColors.white, 12, if (ok) AppColors.border else 0xFFD93025.toInt())
            if (!ok) valid = false
        }
        listOf(postOffice, postCode, village).forEach { field ->
            val ok = field.text.toString().trim().isNotBlank()
            field.error = if (ok) null else "এই তথ্যটি লিখুন"
            field.background = UiKit.rounded(AppColors.white, 12, if (ok) AppColors.border else 0xFFD93025.toInt())
            if (!ok) valid = false
        }
        return valid
    }

    fun value() = AddressPart(
        selected(division, BangladeshAddressData.divisions),
        selected(district, BangladeshAddressData.districts.values.flatten().distinct()),
        selected(upazila, BangladeshAddressData.upazilas.values.flatten().distinct()),
        postOffice.text.toString().trim(), postCode.text.toString().trim(),
        village.text.toString().trim()
    )

    private fun spinner(label: String, options: List<String>): Spinner {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val view = Spinner(context).apply {
            adapter = adapter(options)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 0), UiKit.dp(context, 10), UiKit.dp(context, 0))
        }
        parent.addView(view, UiKit.params(-1, UiKit.dp(context, 54), UiKit.dp(context, 5)))
        UiKit.addGap(parent, 10)
        return view
    }

    private fun input(label: String, hintText: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val field = EditText(context).apply {
            hint = hintText
            inputType = type
            textSize = 14f
            setSingleLine(true)
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 8), UiKit.dp(context, 14), UiKit.dp(context, 8))
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        parent.addView(field, UiKit.params(-1, UiKit.dp(context, 54), UiKit.dp(context, 5)))
        UiKit.addGap(parent, 10)
        return field
    }

    private fun adapter(options: List<String>) =
        ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, options)

    private fun selected(view: Spinner, validOptions: List<String>): String {
        val value = view.selectedItem?.toString().orEmpty()
        return if (value == ADDRESS_PLACEHOLDER || value !in validOptions) "" else value
    }
}
