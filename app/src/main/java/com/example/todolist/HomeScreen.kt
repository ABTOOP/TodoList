package com.example.todolist


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun HomeScreen(
    navController: NavController,   // ใช้สำหรับเปลี่ยนหน้าจอ
    repository: TodoRepository,     // ใช้ติดต่อฐานข้อมูล
    userId: Int                     // id ของ user ที่ login อยู่
) {

    // ใช้ context ของ Android เช่น SharedPreferences
    val context = LocalContext.current

    // สร้าง ViewModel และจำค่าไว้ (ไม่สร้างใหม่ทุกครั้งที่ recomposition)
    val viewModel = remember { HomeViewModel(repository, userId) }

    // ตัวแปรเก็บ tab ที่เลือก
    // 0 = Tasks
    // 1 = History
    var selectedTab by remember { mutableStateOf(0) }


    Scaffold(

        topBar = {
            TopAppBar(
                title = {

                    Row (verticalAlignment = Alignment.CenterVertically) {

                        // ไอคอนเช็ค
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF6A0DAD)
                        )


                        Spacer(modifier = Modifier.width(8.dp))


                        Text(
                            "My Tasks",
                            style = MaterialTheme.typography.titleLarge,

                        )
                    }
                },

                // ปุ่มด้านขวา
                actions = {

                    // ปุ่ม logout
                    IconButton(
                        onClick = {

                            // ลบ session login
                            clearSession(context)

                            // กลับไปหน้า login
                            navController.navigate("login") {

                                // ลบ stack ของหน้าก่อนหน้า
                                popUpTo(0)
                            }
                        }
                    ) {

                        // ไอคอน logout
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },


        bottomBar = {

            NavigationBar {

                // TAB 1 : Tasks
                NavigationBarItem(
                    selected = selectedTab == 0,        // ถ้า tab = 0 แสดงว่าเลือกอยู่
                    onClick = { selectedTab = 0 },      // เมื่อกดเปลี่ยน tab
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Tasks") }
                )

                // TAB 2 : History
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.History, null) },
                    label = { Text("History") }
                )
            }
        },


        floatingActionButton = {

            // ปุ่ม Add Task จะโชว์เฉพาะหน้า Tasks
            if (selectedTab == 0) {
                AddTaskFAB(viewModel)
            }
        }

    ) { padding ->

        // เนื้อหาหลักของหน้าจอ
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {



            // แสดงเฉพาะหน้า Tasks
            if (selectedTab == 0) {

                Card (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),

                    shape = RoundedCornerShape(16.dp),

                    elevation = CardDefaults.cardElevation(4.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()

                            // เมื่อกด search จะไปหน้า search
                            .clickable {
                                navController.navigate("search/$userId")
                            }

                            .padding(16.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // ไอคอนค้นหา
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // ข้อความในช่องค้นหา
                        Text(
                            "Search tasks...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }


            // when = เหมือน switch case
            when (selectedTab) {

                // TAB 0 = Active Tasks
                0 -> ActiveTaskScreen(
                    viewModel = viewModel,
                    navController = navController,
                    userId = userId,
                    padding = PaddingValues(bottom = 80.dp)
                )

                // TAB 1 = History (task ที่เสร็จแล้ว)
                1 -> HistoryScreen(
                    viewModel = viewModel,
                    padding = PaddingValues(bottom = 80.dp)
                )
            }
        }
    }
}


