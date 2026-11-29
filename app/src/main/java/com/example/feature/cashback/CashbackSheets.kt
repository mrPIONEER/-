package com.example.feature.cashback

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.BankEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashbackEntrySheet(
    banks: List<BankEntity>,
    monthTitle: String,
    editingItem: CashbackItemUi?,
    preselectedBankId: Long?,
    onDismiss: () -> Unit,
    onCreateBankInline: (name: String, colorHex: Long, onCreated: (Long) -> Unit) -> Unit,
    onSave: (id: Long, bankId: Long, category: String, percentage: Double, note: String, keepOpen: Boolean) -> Unit,
    onDelete: (entryId: Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedBankId by remember(editingItem, preselectedBankId, banks) {
        mutableStateOf(
            editingItem?.bankId
                ?: preselectedBankId
                ?: banks.firstOrNull()?.id,
        )
    }
    var showInlineBankCreator by remember(banks) { mutableStateOf(banks.isEmpty()) }
    var newBankName by remember { mutableStateOf("") }
    var newBankColor by remember { mutableLongStateOf(CashbackPresets.bankColors.first().hex) }

    var category by remember(editingItem) { mutableStateOf(editingItem?.category ?: "") }
    var percentText by remember(editingItem) {
        mutableStateOf(
            editingItem?.let {
                if (it.percentage % 1.0 == 0.0) it.percentage.toLong().toString()
                else it.percentage.toString()
            } ?: "5",
        )
    }
    var note by remember(editingItem) { mutableStateOf(editingItem?.note ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val errorSelectBank = stringResource(R.string.error_select_bank)
    val errorEnterCategory = stringResource(R.string.error_enter_category)
    val errorEnterPercent = stringResource(R.string.error_enter_percent)

    fun submit(keepOpen: Boolean) {
        val bankId = selectedBankId
        val cleanedCategory = category.trim()
        val parsedPercent = percentText.trim().replace(',', '.').toDoubleOrNull()

        when {
            bankId == null -> validationError = errorSelectBank
            cleanedCategory.isEmpty() -> validationError = errorEnterCategory
            parsedPercent == null || parsedPercent <= 0.0 || parsedPercent > 100.0 -> {
                validationError = errorEnterPercent
            }
            else -> {
                validationError = null
                onSave(
                    editingItem?.id ?: 0L,
                    bankId,
                    cleanedCategory,
                    parsedPercent,
                    note.trim(),
                    keepOpen,
                )
                if (keepOpen) {
                    category = ""
                    note = ""
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(
                        if (editingItem == null) R.string.cashback_add_entry_title
                        else R.string.cashback_edit_entry_title,
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // Bank selector section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.field_bank),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp),
                ) {
                    items(banks, key = { it.id }) { bank ->
                        val isSelected = selectedBankId == bank.id
                        val bankColor = Color(bank.colorHex)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedBankId = bank.id
                                showInlineBankCreator = false
                                validationError = null
                            },
                            label = { Text(bank.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(bankColor),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = bankColor.copy(alpha = 0.16f),
                                selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            modifier = Modifier.testTag("select_bank_chip_${bank.id}"),
                        )
                    }
                    item(key = "add_bank_inline_chip") {
                        FilterChip(
                            selected = showInlineBankCreator,
                            onClick = { showInlineBankCreator = !showInlineBankCreator },
                            label = { Text(stringResource(R.string.field_new_bank_short)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier.testTag("toggle_inline_bank_button"),
                        )
                    }
                }

                if (showInlineBankCreator) {
                    InlineBankCreatorCard(
                        bankName = newBankName,
                        selectedColorHex = newBankColor,
                        onNameChange = { newBankName = it },
                        onColorSelected = { newBankColor = it },
                        onCreate = {
                            if (newBankName.isNotBlank()) {
                                onCreateBankInline(newBankName.trim(), newBankColor) { createdId ->
                                    selectedBankId = createdId
                                    newBankName = ""
                                    showInlineBankCreator = false
                                    validationError = null
                                }
                            }
                        },
                    )
                }
            }

            // Category section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {
                        category = it
                        validationError = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_category_input"),
                    label = { Text(stringResource(R.string.field_category)) },
                    placeholder = { Text(stringResource(R.string.field_category_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(14.dp),
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(CashbackPresets.popularCategories) { preset ->
                        SuggestionChip(
                            onClick = {
                                category = preset
                                validationError = null
                            },
                            label = { Text(preset, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
            }

            // Percentage section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = percentText,
                    onValueChange = { input ->
                        if (input.length <= 5) {
                            percentText = input.filter { it.isDigit() || it == '.' || it == ',' }
                            validationError = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_percent_input"),
                    label = { Text(stringResource(R.string.field_percentage)) },
                    suffix = { Text("%", fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(CashbackPresets.quickPercentages) { pct ->
                        val isMatch = percentText.replace(',', '.').toDoubleOrNull() == pct
                        FilterChip(
                            selected = isMatch,
                            onClick = {
                                percentText = pct.toLong().toString()
                                validationError = null
                            },
                            label = { Text(formatPercent(pct)) },
                        )
                    }
                }
            }

            // Optional note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("entry_note_input"),
                label = { Text(stringResource(R.string.field_note)) },
                placeholder = { Text(stringResource(R.string.field_note_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            // Action buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (editingItem != null) {
                    OutlinedButton(
                        onClick = { onDelete(editingItem.id) },
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("entry_delete_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_delete))
                    }
                } else {
                    OutlinedButton(
                        onClick = { submit(keepOpen = true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("entry_save_more_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(stringResource(R.string.action_save_and_more))
                    }
                }

                Button(
                    onClick = { submit(keepOpen = false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("entry_save_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
        }
    }
}

@Composable
private fun InlineBankCreatorCard(
    bankName: String,
    selectedColorHex: Long,
    onNameChange: (String) -> Unit,
    onColorSelected: (Long) -> Unit,
    onCreate: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.banks_quick_presets),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CashbackPresets.popularBanks) { preset ->
                    SuggestionChip(
                        onClick = {
                            onNameChange(preset.name)
                            onColorSelected(preset.colorHex)
                        },
                        label = { Text(preset.name, style = MaterialTheme.typography.labelMedium) },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.colorHex)),
                            )
                        },
                    )
                }
            }

            OutlinedTextField(
                value = bankName,
                onValueChange = onNameChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_bank_name_input"),
                placeholder = { Text(stringResource(R.string.banks_name_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(12.dp),
            )

            BankColorSwatchRow(
                selectedColorHex = selectedColorHex,
                onColorSelected = onColorSelected,
            )

            Button(
                onClick = onCreate,
                enabled = bankName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("inline_bank_create_button"),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(stringResource(R.string.action_add))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanksManagerSheet(
    banks: List<BankEntity>,
    onDismiss: () -> Unit,
    onAddBank: (name: String, colorHex: Long) -> Unit,
    onUpdateBank: (BankEntity) -> Unit,
    onDeleteBank: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingBank by remember { mutableStateOf<BankEntity?>(null) }
    var bankName by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableLongStateOf(CashbackPresets.bankColors.first().hex) }
    var bankPendingDelete by remember { mutableStateOf<BankEntity?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.banks_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Add or edit form
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (editingBank == null) R.string.banks_add_title
                            else R.string.banks_edit_title,
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    if (editingBank == null) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(CashbackPresets.popularBanks) { preset ->
                                SuggestionChip(
                                    onClick = {
                                        bankName = preset.name
                                        selectedColorHex = preset.colorHex
                                    },
                                    label = { Text(preset.name, style = MaterialTheme.typography.labelMedium) },
                                    icon = {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(preset.colorHex)),
                                        )
                                    },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = bankName,
                        onValueChange = { bankName = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bank_name_input"),
                        placeholder = { Text(stringResource(R.string.banks_name_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                    )

                    Text(
                        text = stringResource(R.string.banks_color_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    BankColorSwatchRow(
                        selectedColorHex = selectedColorHex,
                        onColorSelected = { selectedColorHex = it },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (editingBank != null) {
                            OutlinedButton(
                                onClick = {
                                    editingBank = null
                                    bankName = ""
                                    selectedColorHex = CashbackPresets.bankColors.first().hex
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(stringResource(R.string.action_cancel))
                            }
                        }
                        Button(
                            onClick = {
                                val cleaned = bankName.trim()
                                if (cleaned.isNotEmpty()) {
                                    val target = editingBank
                                    if (target == null) {
                                        onAddBank(cleaned, selectedColorHex)
                                    } else {
                                        onUpdateBank(
                                            target.copy(
                                                name = cleaned,
                                                colorHex = selectedColorHex,
                                            ),
                                        )
                                    }
                                    editingBank = null
                                    bankName = ""
                                    selectedColorHex = CashbackPresets.bankColors.first().hex
                                }
                            },
                            enabled = bankName.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("save_bank_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                stringResource(
                                    if (editingBank == null) R.string.action_add
                                    else R.string.action_save,
                                ),
                            )
                        }
                    }
                }
            }

            if (banks.isEmpty()) {
                Text(
                    text = stringResource(R.string.banks_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        banks.forEachIndexed { index, bank ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(Color(bank.colorHex)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = bank.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                        )
                                    }
                                    Text(
                                        text = bank.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                Row {
                                    IconButton(
                                        onClick = {
                                            editingBank = bank
                                            bankName = bank.name
                                            selectedColorHex = bank.colorHex
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("edit_bank_${bank.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = stringResource(R.string.cd_edit_bank),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { bankPendingDelete = bank },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("delete_bank_${bank.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = stringResource(R.string.cd_delete_bank),
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    val pending = bankPendingDelete
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { bankPendingDelete = null },
            title = { Text(stringResource(R.string.banks_delete_confirm_title)) },
            text = { Text("${pending.name}: ${stringResource(R.string.banks_delete_confirm_body)}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteBank(pending.id)
                        if (editingBank?.id == pending.id) {
                            editingBank = null
                            bankName = ""
                        }
                        bankPendingDelete = null
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { bankPendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun BankColorSwatchRow(
    selectedColorHex: Long,
    onColorSelected: (Long) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CashbackPresets.bankColors.forEach { swatch ->
            val isSelected = swatch.hex == selectedColorHex
            val swatchColor = Color(swatch.hex)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                        shape = CircleShape,
                    )
                    .clickable { onColorSelected(swatch.hex) },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = swatch.name,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
