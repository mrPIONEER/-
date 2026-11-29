package com.example.core.data

import kotlinx.coroutines.flow.Flow

class TodoRepository(
    private val dao: TodoDao,
) {
    val lists: Flow<List<TodoListEntity>> = dao.observeLists()
    val allTasks: Flow<List<TodoTaskEntity>> = dao.observeAllTasks()

    suspend fun createList(name: String, colorHex: Long): Long {
        val cleaned = name.trim()
        require(cleaned.isNotEmpty()) { "List name cannot be empty" }
        return dao.insertList(
            TodoListEntity(
                name = cleaned,
                colorHex = colorHex,
            ),
        )
    }

    suspend fun updateList(list: TodoListEntity) {
        val cleaned = list.name.trim()
        require(cleaned.isNotEmpty()) { "List name cannot be empty" }
        dao.updateList(list.copy(name = cleaned))
    }

    suspend fun deleteList(listId: Long) {
        dao.deleteListById(listId)
    }

    suspend fun addTask(listId: Long, title: String): Long {
        val cleaned = title.trim()
        require(cleaned.isNotEmpty()) { "Task title cannot be empty" }
        return dao.insertTask(
            TodoTaskEntity(
                listId = listId,
                title = cleaned,
                isDone = false,
            ),
        )
    }

    suspend fun updateTaskTitle(task: TodoTaskEntity, newTitle: String) {
        val cleaned = newTitle.trim()
        require(cleaned.isNotEmpty()) { "Task title cannot be empty" }
        dao.updateTask(task.copy(title = cleaned))
    }

    suspend fun toggleTaskDone(taskId: Long, isDone: Boolean) {
        dao.setTaskDone(taskId, isDone)
    }

    suspend fun deleteTask(taskId: Long) {
        dao.deleteTaskById(taskId)
    }

    suspend fun clearCompleted(listId: Long) {
        dao.deleteCompletedTasksInList(listId)
    }
}
