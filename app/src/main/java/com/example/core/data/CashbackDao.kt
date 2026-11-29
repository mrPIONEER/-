package com.example.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CashbackDao {
    @Query("SELECT * FROM banks ORDER BY name COLLATE NOCASE ASC")
    fun observeBanks(): Flow<List<BankEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBank(bank: BankEntity): Long

    @Update
    suspend fun updateBank(bank: BankEntity)

    @Query("DELETE FROM banks WHERE id = :bankId")
    suspend fun deleteBankById(bankId: Long)

    @Query("SELECT * FROM cashback_entries WHERE yearMonth = :yearMonth ORDER BY percentage DESC, updatedAt DESC")
    fun observeEntriesForMonth(yearMonth: String): Flow<List<CashbackEntryEntity>>

    @Query("SELECT * FROM cashback_entries WHERE yearMonth = :yearMonth ORDER BY percentage DESC, updatedAt DESC")
    suspend fun getEntriesForMonthOnce(yearMonth: String): List<CashbackEntryEntity>

    @Query("SELECT COUNT(*) FROM cashback_entries WHERE yearMonth = :yearMonth")
    fun observeEntryCountForMonth(yearMonth: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: CashbackEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<CashbackEntryEntity>)

    @Update
    suspend fun updateEntry(entry: CashbackEntryEntity)

    @Query("DELETE FROM cashback_entries WHERE id = :entryId")
    suspend fun deleteEntryById(entryId: Long)
}
