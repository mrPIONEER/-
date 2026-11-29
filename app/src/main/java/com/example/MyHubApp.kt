package com.example

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.modules.HubModuleId
import com.example.feature.cashback.BanksManagerSheet
import com.example.feature.cashback.CashbackEntrySheet
import com.example.feature.cashback.CashbackItemUi
import com.example.feature.cashback.CashbackScreen
import com.example.feature.cashback.CashbackViewModel
import com.example.feature.hub.HubScreen
import com.example.feature.tasks.TasksScreen
import com.example.feature.tasks.TasksViewModel
import com.example.feature.tasks.TodoListsManagerSheet
import kotlinx.coroutines.launch

private enum class AppDestination {
    CASHBACK,
    TASKS,
    HUB,
}

@Composable
fun MyHubApp(
    cashbackViewModel: CashbackViewModel,
    tasksViewModel: TasksViewModel,
) {
    val context = LocalContext.current
    val cashbackState by cashbackViewModel.uiState.collectAsStateWithLifecycle()
    val tasksState by tasksViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.CASHBACK) }
    var initializedStartTab by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(cashbackState.isLoaded) {
        if (cashbackState.isLoaded && !initializedStartTab) {
            currentDestination = if (cashbackState.startOnCashback) {
                AppDestination.CASHBACK
            } else {
                AppDestination.HUB
            }
            initializedStartTab = true
        }
    }

    // Sheets state
    var showEntrySheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<CashbackItemUi?>(null) }
    var preselectedBankId by remember { mutableStateOf<Long?>(null) }
    var showBanksSheet by remember { mutableStateOf(false) }
    var showTodoListsSheet by remember { mutableStateOf(false) }

    val shareChooserTitle = stringResource(R.string.cashback_share_chooser)
    val copiedFeedback = stringResource(R.string.cashback_copied_feedback)

    fun shareCurrentMonth() {
        val text = cashbackViewModel.buildShareSummary()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, shareChooserTitle))
    }

    val homeDestination = if (cashbackState.startOnCashback) AppDestination.CASHBACK else AppDestination.HUB
    BackHandler(enabled = currentDestination != homeDestination) {
        currentDestination = homeDestination
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.CASHBACK,
                            onClick = { currentDestination = AppDestination.CASHBACK },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.CASHBACK) {
                                        Icons.Rounded.AccountBalanceWallet
                                    } else {
                                        Icons.Outlined.AccountBalanceWallet
                                    },
                                    contentDescription = stringResource(R.string.nav_cashback),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_cashback)) },
                            modifier = Modifier.testTag("nav_tab_cashback"),
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.TASKS,
                            onClick = { currentDestination = AppDestination.TASKS },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.TASKS) {
                                        Icons.Rounded.Checklist
                                    } else {
                                        Icons.Outlined.Checklist
                                    },
                                    contentDescription = stringResource(R.string.nav_tasks),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_tasks)) },
                            modifier = Modifier.testTag("nav_tab_tasks"),
                        )
                        NavigationBarItem(
                            selected = currentDestination == AppDestination.HUB,
                            onClick = { currentDestination = AppDestination.HUB },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.HUB) {
                                        Icons.Rounded.GridView
                                    } else {
                                        Icons.Outlined.GridView
                                    },
                                    contentDescription = stringResource(R.string.nav_hub),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_hub)) },
                            modifier = Modifier.testTag("nav_tab_hub"),
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentDestination == AppDestination.CASHBACK) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingEntry = null
                            preselectedBankId = null
                            showEntrySheet = true
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                            )
                        },
                        text = { Text(stringResource(R.string.cashback_add_fab)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_cashback_fab"),
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        NavigationRailItem(
                            selected = currentDestination == AppDestination.CASHBACK,
                            onClick = { currentDestination = AppDestination.CASHBACK },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.CASHBACK) {
                                        Icons.Rounded.AccountBalanceWallet
                                    } else {
                                        Icons.Outlined.AccountBalanceWallet
                                    },
                                    contentDescription = stringResource(R.string.nav_cashback),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_cashback)) },
                            modifier = Modifier.testTag("rail_tab_cashback"),
                        )
                        NavigationRailItem(
                            selected = currentDestination == AppDestination.TASKS,
                            onClick = { currentDestination = AppDestination.TASKS },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.TASKS) {
                                        Icons.Rounded.Checklist
                                    } else {
                                        Icons.Outlined.Checklist
                                    },
                                    contentDescription = stringResource(R.string.nav_tasks),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_tasks)) },
                            modifier = Modifier.testTag("rail_tab_tasks"),
                        )
                        NavigationRailItem(
                            selected = currentDestination == AppDestination.HUB,
                            onClick = { currentDestination = AppDestination.HUB },
                            icon = {
                                Icon(
                                    imageVector = if (currentDestination == AppDestination.HUB) {
                                        Icons.Rounded.GridView
                                    } else {
                                        Icons.Outlined.GridView
                                    },
                                    contentDescription = stringResource(R.string.nav_hub),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_hub)) },
                            modifier = Modifier.testTag("rail_tab_hub"),
                        )
                    }
                }

                when (currentDestination) {
                    AppDestination.CASHBACK -> {
                        CashbackScreen(
                            uiState = cashbackState,
                            onAddClick = { bankId ->
                                editingEntry = null
                                preselectedBankId = bankId
                                showEntrySheet = true
                            },
                            onEditEntry = { item ->
                                editingEntry = item
                                preselectedBankId = item.bankId
                                showEntrySheet = true
                            },
                            onManageBanksClick = { showBanksSheet = true },
                            onShareClick = ::shareCurrentMonth,
                            onCopyFromPreviousMonth = {
                                cashbackViewModel.copyFromPreviousMonth { copiedCount ->
                                    if (copiedCount > 0) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("$copiedFeedback ($copiedCount)")
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    AppDestination.TASKS -> {
                        TasksScreen(
                            uiState = tasksState,
                            onSelectList = tasksViewModel::selectList,
                            onAddTask = tasksViewModel::addTask,
                            onUpdateTaskTitle = tasksViewModel::updateTaskTitle,
                            onToggleTaskDone = tasksViewModel::toggleTaskDone,
                            onDeleteTask = tasksViewModel::deleteTask,
                            onClearCompleted = tasksViewModel::clearCompletedInSelectedList,
                            onOpenListsManager = { showTodoListsSheet = true },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    AppDestination.HUB -> {
                        HubScreen(
                            cashbackState = cashbackState,
                            tasksState = tasksState,
                            onOpenModule = { moduleId ->
                                when (moduleId) {
                                    HubModuleId.CASHBACK -> currentDestination = AppDestination.CASHBACK
                                    HubModuleId.TASKS -> currentDestination = AppDestination.TASKS
                                }
                            },
                            onToggleStartOnCashback = cashbackViewModel::setStartOnCashback,
                            onManageBanksClick = { showBanksSheet = true },
                            onShareCashbackClick = ::shareCurrentMonth,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    if (showEntrySheet) {
        CashbackEntrySheet(
            banks = cashbackState.banks,
            monthTitle = cashbackState.selectedMonth.displayTitleRu(),
            editingItem = editingEntry,
            preselectedBankId = preselectedBankId,
            onDismiss = {
                showEntrySheet = false
                editingEntry = null
            },
            onCreateBankInline = { name, colorHex, onCreated ->
                cashbackViewModel.addBank(name = name, colorHex = colorHex, onCreated = onCreated)
            },
            onSave = { id, bankId, category, percentage, note, keepOpen ->
                cashbackViewModel.saveEntry(
                    id = id,
                    bankId = bankId,
                    category = category,
                    percentage = percentage,
                    note = note,
                )
                if (!keepOpen) {
                    showEntrySheet = false
                    editingEntry = null
                }
            },
            onDelete = { entryId ->
                cashbackViewModel.deleteEntry(entryId)
                showEntrySheet = false
                editingEntry = null
            },
        )
    }

    if (showBanksSheet) {
        BanksManagerSheet(
            banks = cashbackState.banks,
            onDismiss = { showBanksSheet = false },
            onAddBank = { name, colorHex -> cashbackViewModel.addBank(name, colorHex) },
            onUpdateBank = cashbackViewModel::updateBank,
            onDeleteBank = cashbackViewModel::deleteBank,
        )
    }

    if (showTodoListsSheet) {
        TodoListsManagerSheet(
            lists = tasksState.lists,
            onDismiss = { showTodoListsSheet = false },
            onCreateList = tasksViewModel::createList,
            onUpdateList = tasksViewModel::updateList,
            onDeleteList = tasksViewModel::deleteList,
        )
    }
}
