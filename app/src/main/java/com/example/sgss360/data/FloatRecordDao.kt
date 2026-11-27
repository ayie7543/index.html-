package com.example.sgss360.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FloatRecordDao {
    @Query("SELECT * FROM float_records ORDER BY orderIndex ASC, no ASC")
    fun observeAll(): Flow<List<FloatRecordEntity>>

    @Query("SELECT * FROM float_records ORDER BY orderIndex ASC, no ASC")
    suspend fun getAllOnce(): List<FloatRecordEntity>

    @Query("SELECT COUNT(*) FROM float_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<FloatRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: FloatRecordEntity)

    @Update
    suspend fun update(record: FloatRecordEntity)

    @Update
    suspend fun updateAll(records: List<FloatRecordEntity>)

    @Query("DELETE FROM float_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM float_records")
    suspend fun deleteAll()

    @Query("UPDATE float_records SET verified = 0, verifiedAt = NULL")
    suspend fun resetAllVerifications()

    @Transaction
    suspend fun replaceAll(records: List<FloatRecordEntity>) {
        deleteAll()
        insertAll(records)
    }
}
