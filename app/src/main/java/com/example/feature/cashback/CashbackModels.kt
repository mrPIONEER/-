package com.example.feature.cashback

import com.example.core.data.BankEntity
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

enum class CashbackViewMode {
    BY_CATEGORY,
    BY_BANK,
}

data class YearMonthValue(
    val year: Int,
    val month: Int, // 1..12
) {
    val storageKey: String
        get() = String.format(Locale.US, "%04d-%02d", year, month)

    fun previous(): YearMonthValue =
        if (month == 1) YearMonthValue(year - 1, 12) else YearMonthValue(year, month - 1)

    fun next(): YearMonthValue =
        if (month == 12) YearMonthValue(year + 1, 1) else YearMonthValue(year, month + 1)

    fun displayTitleRu(): String {
        val monthName = RUSSIAN_MONTHS.getOrElse(month - 1) { "" }
        return "$monthName $year"
    }

    fun shortMonthRu(): String = RUSSIAN_MONTHS.getOrElse(month - 1) { "" }

    companion object {
        private val RUSSIAN_MONTHS = listOf(
            "Январь",
            "Февраль",
            "Март",
            "Апрель",
            "Май",
            "Июнь",
            "Июль",
            "Август",
            "Сентябрь",
            "Октябрь",
            "Ноябрь",
            "Декабрь",
        )

        fun current(): YearMonthValue {
            val cal = Calendar.getInstance()
            return YearMonthValue(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
            )
        }
    }
}

fun formatPercent(value: Double): String {
    val rounded = value.toLong()
    return if (abs(value - rounded.toDouble()) < 0.001) {
        "$rounded%"
    } else {
        String.format(Locale("ru", "RU"), "%.1f%%", value)
    }
}

data class CashbackItemUi(
    val id: Long,
    val bankId: Long,
    val bankName: String,
    val bankColorHex: Long,
    val yearMonth: String,
    val category: String,
    val percentage: Double,
    val note: String,
)

data class CategoryGroupUi(
    val categoryTitle: String,
    val maxPercentage: Double,
    val items: List<CashbackItemUi>,
)

data class BankGroupUi(
    val bank: BankEntity,
    val maxPercentage: Double,
    val items: List<CashbackItemUi>,
)

data class CashbackUiState(
    val selectedMonth: YearMonthValue = YearMonthValue.current(),
    val isCurrentMonth: Boolean = true,
    val viewMode: CashbackViewMode = CashbackViewMode.BY_CATEGORY,
    val searchQuery: String = "",
    val banks: List<BankEntity> = emptyList(),
    val allMonthItems: List<CashbackItemUi> = emptyList(),
    val categoryGroups: List<CategoryGroupUi> = emptyList(),
    val bankGroups: List<BankGroupUi> = emptyList(),
    val activeBanksCount: Int = 0,
    val totalCategoriesCount: Int = 0,
    val maxPercentage: Double = 0.0,
    val previousMonthEntryCount: Int = 0,
    val startOnCashback: Boolean = true,
    val isLoaded: Boolean = false,
)

data class BankColorSwatch(
    val name: String,
    val hex: Long,
)

data class BankPreset(
    val name: String,
    val colorHex: Long,
)

object CashbackPresets {
    val bankColors: List<BankColorSwatch> = listOf(
        BankColorSwatch("Жёлтый", 0xFFE5A910),
        BankColorSwatch("Изумруд", 0xFF14834C),
        BankColorSwatch("Алый", 0xFFD92D20),
        BankColorSwatch("Синий", 0xFF155EEF),
        BankColorSwatch("Индиго", 0xFF3E4CE0),
        BankColorSwatch("Фиолет", 0xFF7A38D4),
        BankColorSwatch("Оранж", 0xFFE0651B),
        BankColorSwatch("Бирюза", 0xFF0E8388),
        BankColorSwatch("Графит", 0xFF334155),
    )

    val popularBanks: List<BankPreset> = listOf(
        BankPreset("Т-Банк", 0xFFE5A910),
        BankPreset("Сбер", 0xFF14834C),
        BankPreset("Альфа-Банк", 0xFFD92D20),
        BankPreset("ВТБ", 0xFF155EEF),
        BankPreset("Озон Банк", 0xFF3E4CE0),
        BankPreset("Яндекс Пэй", 0xFF7A38D4),
        BankPreset("Газпромбанк", 0xFF0E8388),
        BankPreset("Райффайзен", 0xFF334155),
    )

    val popularCategories: List<String> = listOf(
        "Всё",
        "Супермаркеты",
        "Кафе и рестораны",
        "АЗС",
        "Такси",
        "Аптеки",
        "Маркетплейсы",
        "Одежда и обувь",
        "Транспорт",
        "Дом и ремонт",
        "Развлечения",
        "Красота",
        "ЖКХ",
        "Путешествия",
    )

    val quickPercentages: List<Double> = listOf(
        1.0,
        2.0,
        3.0,
        5.0,
        7.0,
        10.0,
        15.0,
        20.0,
    )
}
