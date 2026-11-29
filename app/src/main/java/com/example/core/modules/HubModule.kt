package com.example.core.modules

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

/**
 * Unique identifier for every life module registered inside "Мой Хаб".
 */
enum class HubModuleId(val routeKey: String) {
    CASHBACK("module_cashback"),
    TASKS("module_tasks"),
}

/**
 * Metadata describing a registered module in the modular hub.
 */
data class HubModuleDefinition(
    val id: HubModuleId,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentHex: Long,
)

/**
 * Central registry of all active modules.
 * Keeps the shell decoupled from individual module implementations.
 */
object HubModuleRegistry {
    val installedModules: List<HubModuleDefinition> = listOf(
        HubModuleDefinition(
            id = HubModuleId.CASHBACK,
            titleRes = R.string.hub_module_cashback_title,
            descriptionRes = R.string.hub_module_cashback_desc,
            selectedIcon = Icons.Rounded.AccountBalanceWallet,
            unselectedIcon = Icons.Outlined.AccountBalanceWallet,
            accentHex = 0xFF0B6E4F,
        ),
        HubModuleDefinition(
            id = HubModuleId.TASKS,
            titleRes = R.string.hub_module_tasks_title,
            descriptionRes = R.string.hub_module_tasks_desc,
            selectedIcon = Icons.Rounded.Checklist,
            unselectedIcon = Icons.Outlined.Checklist,
            accentHex = 0xFFC97A10,
        ),
    )

    fun findById(id: HubModuleId): HubModuleDefinition =
        installedModules.first { it.id == id }
}
