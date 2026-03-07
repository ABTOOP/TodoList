package com.example.todolist


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    taskId: Int,                 // รับ id ของ task ที่ต้องการดูรายละเอียด
    userId: Int,                 // รับ id ของ user ที่ login อยู่
    repository: TodoRepository,  // repository สำหรับติดต่อกับ database
    navController: NavController // ใช้สำหรับควบคุมการ navigation ระหว่างหน้าจอ
) {

    // สร้าง ViewModel โดยใช้ remember เพื่อไม่ให้สร้างใหม่ทุกครั้งที่ recomposition
    val viewModel = remember {
        HomeViewModel(repository, userId)
    }

    // ดึงรายการ task ที่ยังไม่เสร็จจาก ViewModel
    // collectAsState ใช้แปลง Flow ให้เป็น State เพื่อให้ UI update อัตโนมัติ
    val tasks by viewModel.activeTasks.collectAsState()

    // ค้นหา task ที่มี id ตรงกับ taskId ที่ส่งเข้ามา
    val task = tasks.find { it.id == taskId }

    // Scaffold ใช้สร้าง layout หลักของหน้าจอ เช่น TopBar, BottomBar
    Scaffold(
        topBar = {

            // แถบด้านบนของหน้าจอ
            TopAppBar(
                title = {
                    // แสดงหัวข้อของหน้า
                    Text(
                        "Task Detail",
                        fontWeight = FontWeight.Bold
                    )
                },

                // ปุ่มย้อนกลับ
                navigationIcon = {
                    TextButton(
                        onClick = { navController.popBackStack() } // กลับไปหน้าก่อนหน้า
                    ) {
                        Text(
                            "Back",
                            color = Color(0xFF6366F1) // สีหลักของแอป
                        )
                    }
                }
            )
        }
    ) { padding ->

        // ถ้าไม่พบ task ที่ต้องการ
        if (task == null) {

            // แสดงข้อความตรงกลางหน้าจอ
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Task not found")
            }

        } else {

            // ถ้ามี task ให้แสดงรายละเอียด
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()), // ทำให้เลื่อนหน้าจอได้
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                /* ------------------ TASK TITLE SECTION ------------------ */

                Column {

                    // หัวข้อ label
                    Text(
                        text = "Task Title",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6366F1),
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // แสดงชื่อ task
                    Text(
                        text = task.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                /* ------------------ METADATA SECTION ------------------ */

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // Card แสดงหมวดหมู่ของ task
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF5F3FF)
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // กล่องไอคอน
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        Color(0xFF6366F1),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Book,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // แสดงข้อมูล category
                            Column {
                                Text(
                                    text = "Category",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = task.category,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Card แสดงวันและเวลา
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8FAFC)
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // กล่องไอคอนปฏิทิน
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        Color(0xFFE2E8F0),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = Color.DarkGray
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // แสดงวันและเวลา
                            Column {
                                Text(
                                    text = "Due Date",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = task.dateTime,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // เส้นคั่น section
                Divider(color = Color(0xFFF1F5F9))

                /* ------------------ NOTES SECTION ------------------ */

                Column {

                    // หัวข้อ Notes
                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color.Gray
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "Notes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Card แสดงรายละเอียดของ task
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {

                        Text(
                            text = task.note,
                            modifier = Modifier.padding(20.dp),
                            color = Color.DarkGray,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
        }
    }
}