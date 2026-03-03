package com.example.todolist


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    taskId: Int,
    userId: Int,
    repository: TodoRepository,
    navController: NavController
) {

    val viewModel = remember {
        HomeViewModel(repository, userId)
    }

    val tasks by viewModel.activeTasks.collectAsState()
    val task = tasks.find { it.id == taskId.toInt() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Detail") },
                navigationIcon = {
                    TextButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->

        if (task == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("Task not found")
            }
        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text("Category: ${task.category}")
                Text("Date: ${task.dateTime}")

                Divider()

                Text(
                    text = "Note",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(task.note)
            }
        }
    }
}