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

class AddressInformationForm(private val formContext: Context) : LinearLayout(formContext) {
    private lateinit var present: AddressFields
    private lateinit var permanent: AddressFields
    private lateinit var permanentContainer: LinearLayout
    private val sameAsPresent = CheckBox(formContext).apply {
        text = "Same as Present Address"
        textSize = 13f
        setTextColor(AppColors.ink)
    }

    init {
        orientation = VERTICAL
        val saved = AddressInformationStore.get(formContext)
        present = AddressFields(this, formContext, "Present Address")
        present.set(saved.present)
        addView(sameAsPresent, LayoutParams(-1, -2))
        permanentContainer = LinearLayout(formContext).apply { orientation = VERTICAL }
        permanent = AddressFields(permanentContainer, formContext, "Permanent Address")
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
        val current = present.value()
        val permanentAddress = if (sameAsPresent.isChecked) current else permanent.value()
        AddressInformationStore.save(formContext, AddressInformation(current, permanentAddress, sameAsPresent.isChecked))
        return true
    }
}

private class AddressFields(
    private val parent: LinearLayout,
    private val context: Context,
    title: String
) {
    private val division = spinner(title, BangladeshAddressData.divisions)
    private val district = spinner("District", listOf("Select division first"))
    private val upazila = spinner("Upazila / Thana", listOf("Select district first"))
    private val postOffice = input("Post Office", "Enter post office")
    private val postCode = input("Post Code", "Enter post code", InputType.TYPE_CLASS_NUMBER)
    private val village = input("Village / Road / House", "Enter village, road or house")

    init {
        division.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selected = division.selectedItem?.toString().orEmpty()
                val options = BangladeshAddressData.districts[selected].orEmpty()
                district.adapter = adapter(options.ifEmpty { listOf("Select division first") })
                upazila.adapter = adapter(listOf("Select district first"))
            }
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }
        district.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selected = district.selectedItem?.toString().orEmpty()
                val options = BangladeshAddressData.upazilas[selected].orEmpty()
                upazila.adapter = adapter(options.ifEmpty { listOf("Not listed — enter in Village / Road / House") })
            }
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }
    }

    fun set(value: AddressPart) {
        select(division, value.division, BangladeshAddressData.divisions)
        val districts = BangladeshAddressData.districts[value.division].orEmpty()
        district.adapter = adapter(districts.ifEmpty { listOf("Select division first") })
        select(district, value.district, districts)
        val areas = BangladeshAddressData.upazilas[value.district].orEmpty()
        upazila.adapter = adapter(areas.ifEmpty { listOf("Not listed — enter in Village / Road / House") })
        select(upazila, value.upazila, areas)
        postOffice.setText(value.postOffice)
        postCode.setText(value.postCode)
        village.setText(value.villageRoadHouse)
    }

    fun value() = AddressPart(
        selected(division), selected(district), selected(upazila),
        postOffice.text.toString().trim(), postCode.text.toString().trim(),
        village.text.toString().trim()
    )

    private fun spinner(label: String, options: List<String>): Spinner {
        parent.addView(UiKit.text(context, label, 12f, AppColors.ink, true))
        val view = Spinner(context).apply {
            adapter = adapter(options)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
            setPadding(10, 0, 10, 0)
        }
        parent.addView(view, UiKit.params(-1, 50, 5))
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
            setPadding(14, 8, 14, 8)
            background = UiKit.rounded(AppColors.white, 12, AppColors.border)
        }
        parent.addView(field, UiKit.params(-1, 48, 5))
        UiKit.addGap(parent, 10)
        return field
    }

    private fun adapter(options: List<String>) =
        ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, options)

    private fun select(view: Spinner, value: String, options: List<String>) {
        val index = options.indexOf(value)
        if (index >= 0) view.setSelection(index)
    }

    private fun selected(view: Spinner): String {
        val value = view.selectedItem?.toString().orEmpty()
        return if (value.startsWith("Select ") || value.startsWith("Not listed")) "" else value
    }
}

private object BangladeshAddressData {
    val divisions = listOf("Barishal", "Chattogram", "Dhaka", "Khulna", "Mymensingh", "Rajshahi", "Rangpur", "Sylhet")
    val districts = mapOf(
        "Barishal" to listOf("Barguna", "Barishal", "Bhola", "Jhalokati", "Patuakhali", "Pirojpur"),
        "Chattogram" to listOf("Bandarban", "Brahmanbaria", "Chandpur", "Chattogram", "Cumilla", "Cox's Bazar", "Feni", "Khagrachhari", "Lakshmipur", "Noakhali", "Rangamati"),
        "Dhaka" to listOf("Dhaka", "Faridpur", "Gazipur", "Gopalganj", "Kishoreganj", "Madaripur", "Manikganj", "Munshiganj", "Narayanganj", "Narsingdi", "Rajbari", "Shariatpur", "Tangail"),
        "Khulna" to listOf("Bagerhat", "Chuadanga", "Jashore", "Jhenaidah", "Khulna", "Kushtia", "Magura", "Meherpur", "Narail", "Satkhira"),
        "Mymensingh" to listOf("Jamalpur", "Mymensingh", "Netrokona", "Sherpur"),
        "Rajshahi" to listOf("Bogura", "Chapainawabganj", "Joypurhat", "Naogaon", "Natore", "Pabna", "Rajshahi", "Sirajganj"),
        "Rangpur" to listOf("Dinajpur", "Gaibandha", "Kurigram", "Lalmonirhat", "Nilphamari", "Panchagarh", "Rangpur", "Thakurgaon"),
        "Sylhet" to listOf("Habiganj", "Moulvibazar", "Sunamganj", "Sylhet")
    )
    val upazilas = mapOf(
        "Dhaka" to listOf("Dhamrai", "Dohar", "Keraniganj", "Nawabganj", "Savar", "Tejgaon", "Uttara"),
        "Gazipur" to listOf("Gazipur Sadar", "Kaliakair", "Kaliganj", "Kapasia", "Sreepur"),
        "Narayanganj" to listOf("Araihazar", "Bandar", "Narayanganj Sadar", "Rupganj", "Sonargaon"),
        "Chattogram" to listOf("Anwara", "Banshkhali", "Boalkhali", "Fatikchhari", "Hathazari", "Lohagara", "Mirsharai", "Patiya", "Rangunia", "Raozan", "Sandwip", "Satkania", "Sitakunda"),
        "Cumilla" to listOf("Barura", "Brahmanpara", "Burichang", "Chandina", "Chauddagram", "Cumilla Adarsha Sadar", "Daudkandi", "Debidwar", "Homna", "Laksam", "Meghna", "Muradnagar", "Nangalkot", "Titas"),
        "Sylhet" to listOf("Balaganj", "Beanibazar", "Bishwanath", "Companiganj", "Fenchuganj", "Golapganj", "Gowainghat", "Jaintiapur", "Kanaighat", "Osmani Nagar", "South Surma", "Sylhet Sadar", "Zakiganj"),
        "Rajshahi" to listOf("Bagha", "Bagmara", "Charghat", "Durgapur", "Godagari", "Mohanpur", "Paba", "Puthia", "Tanore"),
        "Khulna" to listOf("Batiaghata", "Dacope", "Dighalia", "Dumuria", "Koyra", "Paikgachha", "Phultala", "Rupsa", "Terokhada")
    )
}
