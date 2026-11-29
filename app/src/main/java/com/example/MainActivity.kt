package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.data.AppDatabase
import com.example.core.data.CashbackRepository
import com.example.core.data.HubPreferencesRepository
import com.example.core.data.TodoRepository
import com.example.feature.cashback.CashbackViewModel
import com.example.feature.tasks.TasksViewModel
import com.example.ui.theme.MyHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val cashbackRepository = CashbackRepository(database.cashbackDao())
        val todoRepository = TodoRepository(database.todoDao())
        val preferences = HubPreferencesRepository(applicationContext)

        val cashbackFactory = CashbackViewModel.Factory(cashbackRepository, preferences)
        val tasksFactory = TasksViewModel.Factory(todoRepository)

        setContent {
            MyHubTheme {
                val cashbackViewModel: CashbackViewModel = viewModel(factory = cashbackFactory)
                val tasksViewModel: TasksViewModel = viewModel(factory = tasksFactory)
                MyHubApp(
                    cashbackViewModel = cashbackViewModel,
                    tasksViewModel = tasksViewModel,
                )
            }
        }
    }
}
