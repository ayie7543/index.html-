package com.example.sgss360.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class OcrMatchResult(
    val matchedIds: Set<String>,
    val autoVerifiedCount: Int,
    val rawText: String
)

class FloatRepository(
    private val dao: FloatRecordDao,
    private val prefs: FloatPreferences
) {
    val records: Flow<List<FloatRecord>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    val isDarkTheme: Flow<Boolean> = prefs.isDarkTheme
    val appMeta: Flow<AppMeta> = prefs.appMeta

    suspend fun ensureSeeded() {
        if (!prefs.isInitialized() && dao.count() == 0) {
            dao.insertAll(MasterDataset.createDefaultEntities())
            prefs.markInitialized()
        } else if (!prefs.isInitialized()) {
            prefs.markInitialized()
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        prefs.setDarkTheme(isDark)
    }

    suspend fun toggleVerify(id: String): FloatRecord? {
        val current = dao.getAllOnce().find { it.id == id } ?: return null
        val nextVerified = !current.verified
        val updated = current.copy(
            verified = nextVerified,
            verifiedAt = if (nextVerified) currentTimeString() else null
        )
        dao.update(updated)
        return updated.toDomain()
    }

    suspend fun saveRecord(
        existingId: String?,
        no: Int,
        bank: String,
        customerId: String,
        locationId: String,
        locationName: String
    ): Boolean {
        val cleanBank = bank.trim().ifEmpty { "MBB_InterBank" }
        val cleanCust = customerId.trim().uppercase(Locale.ROOT)
        val cleanLocId = locationId.trim().uppercase(Locale.ROOT)
        val cleanLocName = locationName.trim().uppercase(Locale.ROOT)

        if (existingId != null) {
            val current = dao.getAllOnce().find { it.id == existingId } ?: return false
            dao.update(
                current.copy(
                    no = no,
                    bank = cleanBank,
                    customerId = cleanCust,
                    locationId = cleanLocId,
                    locationName = cleanLocName
                )
            )
            return true
        } else {
            val all = dao.getAllOnce()
            val minOrder = (all.minOfOrNull { it.orderIndex } ?: 0) - 1
            val newEntity = FloatRecordEntity(
                id = "rec_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}",
                no = no,
                bank = cleanBank,
                customerId = cleanCust,
                locationId = cleanLocId,
                locationName = cleanLocName,
                verified = false,
                verifiedAt = null,
                orderIndex = minOrder
            )
            dao.insert(newEntity)
            return false
        }
    }

    suspend fun deleteRecord(id: String) {
        dao.deleteById(id)
    }

    suspend fun matchOcrTextAndAutoVerify(rawText: String): OcrMatchResult {
        val cleanFullText = rawText.uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9]"), "")
        val currentList = dao.getAllOnce()
        val matchedIds = mutableSetOf<String>()
        var autoVerifiedCount = 0
        val nowTime = currentTimeString()

        val updatedList = currentList.map { rec ->
            val dbName = rec.locationName.uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9]"), "")
            val dbId = rec.locationId.uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9]"), "")

            val isMatch = (dbName.length > 4 && cleanFullText.contains(dbName)) ||
                (dbId.length > 3 && cleanFullText.contains(dbId))

            if (isMatch) {
                matchedIds.add(rec.id)
                if (!rec.verified) {
                    autoVerifiedCount++
                    rec.copy(verified = true, verifiedAt = nowTime)
                } else {
                    rec
                }
            } else {
                rec
            }
        }

        if (matchedIds.isNotEmpty()) {
            val sorted = updatedList.sortedByDescending { if (matchedIds.contains(it.id)) 1 else 0 }
                .mapIndexed { idx, entity -> entity.copy(orderIndex = idx) }
            dao.updateAll(sorted)
        }

        return OcrMatchResult(
            matchedIds = matchedIds,
            autoVerifiedCount = autoVerifiedCount,
            rawText = rawText
        )
    }

    suspend fun importRecords(
        parsedRecords: List<FloatRecord>,
        mode: ImportMode,
        fileName: String
    ): Int {
        if (parsedRecords.isEmpty()) return 0

        if (mode == ImportMode.REPLACE) {
            val entities = parsedRecords.mapIndexed { index, rec ->
                rec.copy(orderIndex = index).toEntity()
            }
            dao.replaceAll(entities)
        } else {
            val existing = dao.getAllOnce()
            val existingKeys = existing.map { "${it.customerId}_${it.locationId}" }.toMutableSet()
            var nextOrder = (existing.maxOfOrNull { it.orderIndex } ?: 0) + 1
            val toInsert = mutableListOf<FloatRecordEntity>()

            for (pr in parsedRecords) {
                val key = "${pr.customerId}_${pr.locationId}"
                if (!existingKeys.contains(key)) {
                    existingKeys.add(key)
                    toInsert.add(pr.copy(orderIndex = nextOrder++).toEntity())
                }
            }
            if (toInsert.isNotEmpty()) {
                dao.insertAll(toInsert)
            }
        }

        val cleanName = fileName.replace(Regex("\\.[^/.]+$"), "")
        prefs.updateFileMeta(cleanName)
        return parsedRecords.size
    }

    suspend fun resetAllVerifications() {
        dao.resetAllVerifications()
    }

    suspend fun restoreDefaultMasterList() {
        dao.replaceAll(MasterDataset.createDefaultEntities())
        prefs.updateFileMeta("Master List SGSS 360")
    }

    private fun currentTimeString(): String {
        return SimpleDateFormat("HH:mm", Locale("ms", "MY")).format(Date())
    }
}
