package com.example.core.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cashback_entries",
    foreignKeys = [
        ForeignKey(
            entity = BankEntity::class,
            parentColumns = ["id"],
            childColumns = ["bankId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["bankId"]),
        Index(value = ["yearMonth"]),
    ],
)
data class CashbackEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bankId: Long,
    val yearMonth: String,
    val category: String,
    val percentage: Double,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)
