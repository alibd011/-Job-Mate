package com.alibd.jobmate

data class AddressPart(
    val division: String = "",
    val district: String = "",
    val upazila: String = "",
    val postOffice: String = "",
    val postCode: String = "",
    val villageRoadHouse: String = ""
)

data class AddressInformation(
    val present: AddressPart = AddressPart(),
    val permanent: AddressPart = AddressPart(),
    val sameAsPresent: Boolean = false
)
