package com.example.feature.tasks

import com.example.core.data.TodoListEntity
import com.example.core.data.TodoTaskEntity

data class TodoListSummaryUi(
    val list: TodoListEntity,
    val activeCount: Int,
    val completedCount: Int,
)

data class TasksUiState(
    val lists: List<TodoListSummaryUi> = emptyList(),
    val selectedListId: Long? = null,
    val activeTasks: List<TodoTaskEntity> = emptyList(),
    val completedTasks: List<TodoTaskEntity> = emptyList(),
    val totalActiveTasksCount: Int = 0,
    val isLoaded: Boolean = false,
) {
    val selectedList: TodoListSummaryUi?
        get() = lists.firstOrNull { it.list.id == selectedListId }
}

data class ListColorSwatch(
    val name: String,
    val hex: Long,
)

object TasksPresets {
    val listColors: List<ListColorSwatch> = listOf(
        ListColorSwatch("Изумруд", 0xFF0B6E4F),
        ListColorSwatch("Янтарь", 0xFFC97A10),
        ListColorSwatch("Терракота", 0xFFB84D27),
        ListColorSwatch("Синий", 0xFF155EEF),
        ListColorSwatch("Фиолет", 0xFF7A38D4),
        ListColorSwatch("Бирюза", 0xFF0E8388),
        ListColorSwatch("Алый", 0xFFD92D20),
        ListColorSwatch("Графит", 0xFF334155),
    )

    val quickListNames: List<String> = listOf(
        "Покупки",
        "Дом",
        "Работа",
        "Личное",
        "Поездка",
    )
}
