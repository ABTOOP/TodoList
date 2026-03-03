package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        val repository = TodoRepository(db)

        setContent {
            TodoNavGraph(repository = repository)
        }
    }
}

@Composable
fun TodoNavGraph(repository: TodoRepository) {

    val navController = rememberNavController()
    val context = LocalContext.current
    val userId = getSession(context)

    NavHost(
        navController = navController,
        startDestination = if (userId != -1) "home/$userId" else "login"
    ) {

        composable("login") {
            LoginScreen(navController, repository)
        }

        composable("signup") {
            SignUpScreen(navController, repository)
        }

        composable("home/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments
                ?.getString("userId")?.toInt() ?: 0

            HomeScreen(navController, repository, userId)
        }

        composable("edit/{taskId}/{userId}") { backStackEntry ->
            val taskId = backStackEntry.arguments
                ?.getString("taskId")?.toInt() ?: 0

            val userId = backStackEntry.arguments
                ?.getString("userId")?.toInt() ?: 0

            EditTaskScreen(navController, repository, userId, taskId)
        }

        composable(
            route = "detail/{taskId}/{userId}",
            arguments = listOf(
                navArgument("taskId") { type = NavType.IntType },
                navArgument("userId") { type = NavType.IntType }
            )
        ) { backStackEntry ->

            val taskId = backStackEntry.arguments?.getInt("taskId") ?: 0
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0

            DetailScreen(
                taskId = taskId,
                userId = userId,
                repository = repository,
                navController = navController
            )
        }

        composable("search/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments
                ?.getString("userId")?.toInt() ?: 0

            SearchScreen(
                navController = navController,
                repository = repository,
                userId = userId
            )
        }



    }
}