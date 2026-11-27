package com.example.sgss360.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "float_records")
data class FloatRecordEntity(
    @PrimaryKey val id: String,
    val no: Int,
    val bank: String,
    val customerId: String,
    val locationId: String,
    val locationName: String,
    val verified: Boolean,
    val verifiedAt: String?,
    val orderIndex: Int
)

fun FloatRecordEntity.toDomain(): FloatRecord = FloatRecord(
    id = id,
    no = no,
    bank = bank,
    customerId = customerId,
    locationId = locationId,
    locationName = locationName,
    verified = verified,
    verifiedAt = verifiedAt,
    orderIndex = orderIndex
)

fun FloatRecord.toEntity(): FloatRecordEntity = FloatRecordEntity(
    id = id,
    no = no,
    bank = bank,
    customerId = customerId,
    locationId = locationId,
    locationName = locationName,
    verified = verified,
    verifiedAt = verifiedAt,
    orderIndex = orderIndex
)
