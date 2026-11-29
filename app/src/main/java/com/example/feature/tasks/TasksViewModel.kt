package com.example.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.TodoListEntity
import com.example.core.data.TodoRepository
import com.example.core.data.TodoTaskEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TasksViewModel(
    private val repository: TodoRepository,
) : ViewModel() {

    private val selectedListIdFlow = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<TasksUiState> = combine(
        repository.lists,
        repository.allTasks,
        selectedListIdFlow,
    ) { lists, allTasks, requestedListId ->
        val tasksByListId = allTasks.groupBy { it.listId }
        val summaries = lists.map { list ->
            val tasks = tasksByListId[list.id].orEmpty()
            TodoListSummaryUi(
                list = list,
                activeCount = tasks.count { !it.isDone },
                completedCount = tasks.count { it.isDone },
            )
        }

        val effectiveListId = when {
            requestedListId != null && lists.any { it.id == requestedListId } -> requestedListId
            else -> lists.firstOrNull()?.id
        }

        val currentListTasks = if (effectiveListId != null) {
            tasksByListId[effectiveListId].orEmpty()
        } else {
            emptyList()
        }

        TasksUiState(
            lists = summaries,
            selectedListId = effectiveListId,
            activeTasks = currentListTasks.filter { !it.isDone },
            completedTasks = currentListTasks.filter { it.isDone },
            totalActiveTasksCount = allTasks.count { !it.isDone },
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
    )

    fun selectList(listId: Long) {
        selectedListIdFlow.value = listId
    }

    fun createList(name: String, colorHex: Long) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val newId = repository.createList(name = cleaned, colorHex = colorHex)
            selectedListIdFlow.value = newId
        }
    }

    fun updateList(list: TodoListEntity) {
        viewModelScope.launch {
            repository.updateList(list)
        }
    }

    fun deleteList(listId: Long) {
        viewModelScope.launch {
            repository.deleteList(listId)
            if (selectedListIdFlow.value == listId) {
                selectedListIdFlow.value = null
            }
        }
    }

    fun addTask(title: String) {
        val listId = uiState.value.selectedListId ?: return
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.addTask(listId = listId, title = cleaned)
        }
    }

    fun updateTaskTitle(task: TodoTaskEntity, newTitle: String) {
        val cleaned = newTitle.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.updateTaskTitle(task = task, newTitle = cleaned)
        }
    }

    fun toggleTaskDone(task: TodoTaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskDone(taskId = task.id, isDone = !task.isDone)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun clearCompletedInSelectedList() {
        val listId = uiState.value.selectedListId ?: return
        viewModelScope.launch {
            repository.clearCompleted(listId)
        }
    }

    class Factory(
        private val repository: TodoRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TasksViewModel(repository) as T
        }
    }
}
