package com.example.sgss360.data

import kotlinx.serialization.Serializable

@Serializable
data class FloatRecord(
    val id: String,
    val no: Int,
    val bank: String = "MBB_InterBank",
    val customerId: String,
    val locationId: String,
    val locationName: String,
    val verified: Boolean = false,
    val verifiedAt: String? = null,
    val orderIndex: Int = 0
)

enum class RecordFilter {
    ALL,
    VERIFIED,
    UNVERIFIED
}

enum class ImportMode {
    REPLACE,
    MERGE
}

data class AppMeta(
    val fileName: String = "Master List SGSS 360",
    val updatedDate: String = ""
)
