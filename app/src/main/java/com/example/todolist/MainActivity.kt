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

        // สร้าง instance ของ Room Database
        val db = AppDatabase.getDatabase(this)

        // สร้าง Repository เพื่อใช้เชื่อม ViewModel กับ Database
        val repository = TodoRepository(db)

        setContent {
            TodoNavGraph(repository = repository)
        }
    }
}

@Composable
fun TodoNavGraph(repository: TodoRepository) {
    // สร้างตัวควบคุม navigation
    val navController = rememberNavController()
    val context = LocalContext.current
    // ดึง userId จาก session (SharedPreferences)
    val userId = getSession(context)

    NavHost(
        navController = navController,

        // ถ้ามี userId → ไปหน้า home
        // ถ้าไม่มี → ไปหน้า login
        startDestination = if (userId != -1) "home/$userId" else "login"
    ) {

        composable("login") {
            LoginScreen(navController, repository)
        }

        composable("signup") {
            SignUpScreen(navController, repository)
        }

        // รับค่า userId จาก route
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

        //หน้า Detail (แบบกำหนด type ชัดเจน)
        composable(
            route = "detail/{taskId}/{userId}",
            arguments = listOf(
                navArgument("taskId") { type = NavType.IntType },//ระบุ type เป็น IntType ปลอดภัยกว่า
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