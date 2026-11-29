package com.example.core.data

import kotlinx.coroutines.flow.Flow

class CashbackRepository(
    private val dao: CashbackDao,
) {
    val banks: Flow<List<BankEntity>> = dao.observeBanks()

    fun observeEntriesForMonth(yearMonth: String): Flow<List<CashbackEntryEntity>> =
        dao.observeEntriesForMonth(yearMonth)

    fun observeEntryCountForMonth(yearMonth: String): Flow<Int> =
        dao.observeEntryCountForMonth(yearMonth)

    suspend fun addBank(name: String, colorHex: Long): Long {
        val cleaned = name.trim()
        require(cleaned.isNotEmpty()) { "Bank name cannot be empty" }
        return dao.insertBank(
            BankEntity(
                name = cleaned,
                colorHex = colorHex,
            ),
        )
    }

    suspend fun updateBank(bank: BankEntity) {
        val cleaned = bank.name.trim()
        require(cleaned.isNotEmpty()) { "Bank name cannot be empty" }
        dao.updateBank(bank.copy(name = cleaned))
    }

    suspend fun deleteBank(bankId: Long) {
        dao.deleteBankById(bankId)
    }

    suspend fun saveEntry(
        id: Long = 0L,
        bankId: Long,
        yearMonth: String,
        category: String,
        percentage: Double,
        note: String,
    ) {
        val cleanedCategory = category.trim()
        require(cleanedCategory.isNotEmpty()) { "Category cannot be empty" }
        require(percentage > 0.0) { "Percentage must be positive" }

        val entity = CashbackEntryEntity(
            id = id,
            bankId = bankId,
            yearMonth = yearMonth,
            category = cleanedCategory,
            percentage = percentage,
            note = note.trim(),
            updatedAt = System.currentTimeMillis(),
        )
        if (id == 0L) {
            dao.insertEntry(entity)
        } else {
            dao.updateEntry(entity)
        }
    }

    suspend fun deleteEntry(entryId: Long) {
        dao.deleteEntryById(entryId)
    }

    suspend fun copyMonthEntries(fromYearMonth: String, toYearMonth: String): Int {
        val source = dao.getEntriesForMonthOnce(fromYearMonth)
        if (source.isEmpty()) return 0
        val existingTarget = dao.getEntriesForMonthOnce(toYearMonth)
        val existingKeys = existingTarget
            .map { "${it.bankId}|${it.category.lowercase()}" }
            .toSet()

        val now = System.currentTimeMillis()
        val toInsert = source
            .filter { "${it.bankId}|${it.category.lowercase()}" !in existingKeys }
            .map { entry ->
                CashbackEntryEntity(
                    id = 0L,
                    bankId = entry.bankId,
                    yearMonth = toYearMonth,
                    category = entry.category,
                    percentage = entry.percentage,
                    note = entry.note,
                    updatedAt = now,
                )
            }

        if (toInsert.isNotEmpty()) {
            dao.insertEntries(toInsert)
        }
        return toInsert.size
    }
}
