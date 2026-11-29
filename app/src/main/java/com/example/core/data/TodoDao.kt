package com.example.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_lists ORDER BY createdAt ASC")
    fun observeLists(): Flow<List<TodoListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: TodoListEntity): Long

    @Update
    suspend fun updateList(list: TodoListEntity)

    @Query("DELETE FROM todo_lists WHERE id = :listId")
    suspend fun deleteListById(listId: Long)

    @Query("SELECT * FROM todo_tasks ORDER BY isDone ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TodoTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TodoTaskEntity): Long

    @Update
    suspend fun updateTask(task: TodoTaskEntity)

    @Query("UPDATE todo_tasks SET isDone = :isDone WHERE id = :taskId")
    suspend fun setTaskDone(taskId: Long, isDone: Boolean)

    @Query("DELETE FROM todo_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("DELETE FROM todo_tasks WHERE listId = :listId AND isDone = 1")
    suspend fun deleteCompletedTasksInList(listId: Long)
}
