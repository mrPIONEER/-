package com.example.feature.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.data.TodoTaskEntity

@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onSelectList: (Long) -> Unit,
    onAddTask: (String) -> Unit,
    onUpdateTaskTitle: (TodoTaskEntity, String) -> Unit,
    onToggleTaskDone: (TodoTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onClearCompleted: () -> Unit,
    onOpenListsManager: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftTaskTitle by rememberSaveable(uiState.selectedListId) { mutableStateOf("") }
    var editingTask by remember { mutableStateOf<TodoTaskEntity?>(null) }

    val selectedList = uiState.selectedList
    val listAccentColor = selectedList?.let { Color(it.list.colorHex) } ?: MaterialTheme.colorScheme.primary

    fun submitDraft() {
        val cleaned = draftTaskTitle.trim()
        if (cleaned.isNotEmpty()) {
            onAddTask(cleaned)
            draftTaskTitle = ""
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "tasks_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.tasks_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    FilledTonalIconButton(
                        onClick = onOpenListsManager,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("manage_lists_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FormatListBulleted,
                            contentDescription = stringResource(R.string.cd_manage_lists),
                        )
                    }
                }
            }

            if (uiState.lists.isNotEmpty()) {
                item(key = "lists_selector_row") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp),
                    ) {
                        items(uiState.lists, key = { it.list.id }) { summary ->
                            val isSelected = summary.list.id == uiState.selectedListId
                            val chipColor = Color(summary.list.colorHex)
                            val labelText = if (summary.activeCount > 0) {
                                "${summary.list.name} · ${summary.activeCount}"
                            } else {
                                summary.list.name
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectList(summary.list.id) },
                                label = {
                                    Text(
                                        text = labelText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(chipColor),
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor.copy(alpha = 0.16f),
                                    selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.testTag("select_list_chip_${summary.list.id}"),
                            )
                        }
                        item(key = "add_new_list_chip") {
                            FilterChip(
                                selected = false,
                                onClick = onOpenListsManager,
                                label = { Text(stringResource(R.string.tasks_add_list_chip)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                modifier = Modifier.testTag("add_list_chip"),
                            )
                        }
                    }
                }
            }

            if (uiState.isLoaded && uiState.lists.isEmpty()) {
                item(key = "no_lists_empty") {
                    NoListsEmptyCard(onCreateListClick = onOpenListsManager)
                }
            } else if (selectedList != null) {
                item(key = "quick_add_task_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = draftTaskTitle,
                            onValueChange = { draftTaskTitle = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("new_task_input"),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.tasks_input_placeholder),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { submitDraft() },
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = listAccentColor,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            ),
                        )

                        FilledIconButton(
                            onClick = { submitDraft() },
                            enabled = draftTaskTitle.isNotBlank(),
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("add_task_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = listAccentColor,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.tasks_add_task_cd),
                            )
                        }
                    }
                }

                if (uiState.activeTasks.isEmpty() && uiState.completedTasks.isEmpty()) {
                    item(key = "empty_tasks_in_list") {
                        EmptyListTasksCard(listName = selectedList.list.name)
                    }
                } else {
                    if (uiState.activeTasks.isNotEmpty()) {
                        item(key = "active_tasks_card") {
                            TaskGroupCard(
                                tasks = uiState.activeTasks,
                                accentColor = listAccentColor,
                                onToggle = onToggleTaskDone,
                                onEdit = { editingTask = it },
                                onDelete = { onDeleteTask(it.id) },
                            )
                        }
                    }

                    if (uiState.completedTasks.isNotEmpty()) {
                        item(key = "completed_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${stringResource(R.string.tasks_completed_section)} (${uiState.completedTasks.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                TextButton(
                                    onClick = onClearCompleted,
                                    modifier = Modifier.testTag("clear_completed_tasks_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.tasks_clear_completed),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }

                        item(key = "completed_tasks_card") {
                            TaskGroupCard(
                                tasks = uiState.completedTasks,
                                accentColor = listAccentColor,
                                onToggle = onToggleTaskDone,
                                onEdit = { editingTask = it },
                                onDelete = { onDeleteTask(it.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    val taskToEdit = editingTask
    if (taskToEdit != null) {
        EditTaskTitleDialog(
            task = taskToEdit,
            onDismiss = { editingTask = null },
            onSave = { updatedTitle ->
                onUpdateTaskTitle(taskToEdit, updatedTitle)
                editingTask = null
            },
        )
    }
}

@Composable
private fun TaskGroupCard(
    tasks: List<TodoTaskEntity>,
    accentColor: Color,
    onToggle: (TodoTaskEntity) -> Unit,
    onEdit: (TodoTaskEntity) -> Unit,
    onDelete: (TodoTaskEntity) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            tasks.forEachIndexed { index, task ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    )
                }
                TaskRow(
                    task = task,
                    accentColor = accentColor,
                    onToggle = { onToggle(task) },
                    onEdit = { onEdit(task) },
                    onDelete = { onDelete(task) },
                )
            }
        }
    }
}

@Composable
private fun TaskRow(
    task: TodoTaskEntity,
    accentColor: Color,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val checkBgColor by animateColorAsState(
        targetValue = if (task.isDone) accentColor else Color.Transparent,
        label = "task_check_bg",
    )
    val checkBorderColor by animateColorAsState(
        targetValue = if (task.isDone) accentColor else MaterialTheme.colorScheme.outline,
        label = "task_check_border",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
            .testTag("task_row_${task.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggle)
                .testTag("task_toggle_${task.id}"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(checkBgColor)
                    .border(2.dp, checkBorderColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (task.isDone) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }

        Text(
            text = task.title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (task.isDone) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp),
        )

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("task_delete_${task.id}"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.cd_delete_task),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun NoListsEmptyCard(
    onCreateListClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Checklist,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }

            Text(
                text = stringResource(R.string.tasks_empty_no_lists_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(R.string.tasks_empty_no_lists_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onCreateListClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("empty_create_list_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.tasks_empty_no_lists_action))
            }
        }
    }
}

@Composable
private fun EmptyListTasksCard(
    listName: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.tasks_empty_list_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "«$listName» — ${stringResource(R.string.tasks_empty_list_subtitle)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EditTaskTitleDialog(
    task: TodoTaskEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var titleText by remember(task.id) { mutableStateOf(task.title) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tasks_edit_dialog_title)) },
        text = {
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (titleText.isNotBlank()) onSave(titleText)
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_task_dialog_input"),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (titleText.isNotBlank()) onSave(titleText) },
                enabled = titleText.isNotBlank(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
