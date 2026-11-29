package com.example.feature.cashback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.BankEntity
import com.example.core.data.CashbackRepository
import com.example.core.data.HubPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CashbackViewModel(
    private val repository: CashbackRepository,
    private val preferences: HubPreferencesRepository,
) : ViewModel() {

    private val selectedMonthFlow = MutableStateFlow(YearMonthValue.current())
    private val searchQueryFlow = MutableStateFlow("")
    private val viewModeFlow = MutableStateFlow(CashbackViewMode.BY_CATEGORY)

    init {
        viewModelScope.launch {
            preferences.defaultViewModeName.collect { modeName ->
                val parsed = runCatching { CashbackViewMode.valueOf(modeName) }
                    .getOrDefault(CashbackViewMode.BY_CATEGORY)
                viewModeFlow.value = parsed
            }
        }
    }

    private val currentMonthEntriesFlow = selectedMonthFlow.flatMapLatest { month ->
        repository.observeEntriesForMonth(month.storageKey)
    }

    private val prevMonthCountFlow = selectedMonthFlow.flatMapLatest { month ->
        repository.observeEntryCountForMonth(month.previous().storageKey)
    }

    private val filterFlow = combine(
        selectedMonthFlow,
        searchQueryFlow,
        viewModeFlow,
        preferences.startOnCashback,
    ) { month, query, mode, startOnCashback ->
        FilterParams(month, query, mode, startOnCashback)
    }

    val uiState: StateFlow<CashbackUiState> = combine(
        filterFlow,
        repository.banks,
        currentMonthEntriesFlow,
        prevMonthCountFlow,
    ) { params, banks, entries, prevCount ->
        val banksById = banks.associateBy { it.id }
        val allItems = entries.mapNotNull { entry ->
            val bank = banksById[entry.bankId] ?: return@mapNotNull null
            CashbackItemUi(
                id = entry.id,
                bankId = bank.id,
                bankName = bank.name,
                bankColorHex = bank.colorHex,
                yearMonth = entry.yearMonth,
                category = entry.category,
                percentage = entry.percentage,
                note = entry.note,
            )
        }.sortedWith(
            compareByDescending<CashbackItemUi> { it.percentage }
                .thenBy { it.category.lowercase() },
        )

        val trimmedQuery = params.query.trim().lowercase()
        val filteredItems = if (trimmedQuery.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.category.lowercase().contains(trimmedQuery) ||
                    item.bankName.lowercase().contains(trimmedQuery) ||
                    item.note.lowercase().contains(trimmedQuery) ||
                    formatPercent(item.percentage).lowercase().contains(trimmedQuery)
            }
        }

        val categoryGroups = filteredItems
            .groupBy { it.category.trim().lowercase() }
            .values
            .map { groupItems ->
                val sorted = groupItems.sortedWith(
                    compareByDescending<CashbackItemUi> { it.percentage }
                        .thenBy { it.bankName.lowercase() },
                )
                CategoryGroupUi(
                    categoryTitle = sorted.first().category,
                    maxPercentage = sorted.first().percentage,
                    items = sorted,
                )
            }
            .sortedWith(
                compareByDescending<CategoryGroupUi> { it.maxPercentage }
                    .thenBy { it.categoryTitle.lowercase() },
            )

        val entriesByBankId = filteredItems.groupBy { it.bankId }
        val bankGroups = banks.map { bank ->
            val items = entriesByBankId[bank.id].orEmpty()
                .sortedWith(
                    compareByDescending<CashbackItemUi> { it.percentage }
                        .thenBy { it.category.lowercase() },
                )
            BankGroupUi(
                bank = bank,
                maxPercentage = items.firstOrNull()?.percentage ?: 0.0,
                items = items,
            )
        }.sortedWith(
            compareByDescending<BankGroupUi> { it.items.isNotEmpty() }
                .thenByDescending { it.maxPercentage }
                .thenBy { it.bank.name.lowercase() },
        )

        val activeBankIds = allItems.map { it.bankId }.toSet()
        val currentCalendarMonth = YearMonthValue.current()

        CashbackUiState(
            selectedMonth = params.month,
            isCurrentMonth = params.month == currentCalendarMonth,
            viewMode = params.mode,
            searchQuery = params.query,
            banks = banks,
            allMonthItems = allItems,
            categoryGroups = categoryGroups,
            bankGroups = bankGroups,
            activeBanksCount = activeBankIds.size,
            totalCategoriesCount = allItems.size,
            maxPercentage = allItems.maxOfOrNull { it.percentage } ?: 0.0,
            previousMonthEntryCount = prevCount,
            startOnCashback = params.startOnCashback,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CashbackUiState(),
    )

    fun selectPreviousMonth() {
        selectedMonthFlow.value = selectedMonthFlow.value.previous()
    }

    fun selectNextMonth() {
        selectedMonthFlow.value = selectedMonthFlow.value.next()
    }

    fun jumpToCurrentMonth() {
        selectedMonthFlow.value = YearMonthValue.current()
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setViewMode(mode: CashbackViewMode) {
        viewModeFlow.value = mode
        viewModelScope.launch {
            preferences.setDefaultViewMode(mode.name)
        }
    }

    fun setStartOnCashback(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setStartOnCashback(enabled)
        }
    }

    fun addBank(name: String, colorHex: Long, onCreated: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val id = repository.addBank(name = name, colorHex = colorHex)
            onCreated?.invoke(id)
        }
    }

    fun updateBank(bank: BankEntity) {
        viewModelScope.launch {
            repository.updateBank(bank)
        }
    }

    fun deleteBank(bankId: Long) {
        viewModelScope.launch {
            repository.deleteBank(bankId)
        }
    }

    fun saveEntry(
        id: Long = 0L,
        bankId: Long,
        category: String,
        percentage: Double,
        note: String,
    ) {
        val monthKey = selectedMonthFlow.value.storageKey
        viewModelScope.launch {
            repository.saveEntry(
                id = id,
                bankId = bankId,
                yearMonth = monthKey,
                category = category,
                percentage = percentage,
                note = note,
            )
        }
    }

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteEntry(entryId)
        }
    }

    fun copyFromPreviousMonth(onDone: (Int) -> Unit = {}) {
        val target = selectedMonthFlow.value
        val source = target.previous()
        viewModelScope.launch {
            val copied = repository.copyMonthEntries(
                fromYearMonth = source.storageKey,
                toYearMonth = target.storageKey,
            )
            onDone(copied)
        }
    }

    fun buildShareSummary(): String {
        val state = uiState.value
        val header = "Кешбэк — ${state.selectedMonth.displayTitleRu()}"
        if (state.allMonthItems.isEmpty()) {
            return "$header\nПока нет записей."
        }
        val groupedByBank = state.allMonthItems.groupBy { it.bankName }
        return buildString {
            appendLine(header)
            appendLine()
            groupedByBank.forEach { (bankName, items) ->
                appendLine(bankName)
                items.sortedByDescending { it.percentage }.forEach { item ->
                    val notePart = if (item.note.isNotBlank()) " (${item.note})" else ""
                    appendLine("• ${item.category} — ${formatPercent(item.percentage)}$notePart")
                }
                appendLine()
            }
        }.trim()
    }

    private data class FilterParams(
        val month: YearMonthValue,
        val query: String,
        val mode: CashbackViewMode,
        val startOnCashback: Boolean,
    )

    class Factory(
        private val repository: CashbackRepository,
        private val preferences: HubPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CashbackViewModel(repository, preferences) as T
        }
    }
}
