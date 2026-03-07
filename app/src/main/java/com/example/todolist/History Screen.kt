package com.example.todolist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun HistoryScreen(
    viewModel: HomeViewModel, // มาใช้ดึงข้อมูลและจัดการ logic
    padding: PaddingValues // รับ padding จาก Scaffold เพื่อไม่ให้ UI ทับกับ BottomBar
) {

    // ดึงรายการ task ที่ทำเสร็จแล้วจาก ViewModel
    // collectAsState() ทำให้ UI อัปเดตอัตโนมัติเมื่อข้อมูลเปลี่ยน
    val tasks by viewModel.completedTasks.collectAsState()

    // List ที่เลื่อนขึ้นลงได้และจะสร้าง item
    LazyColumn(contentPadding = padding) {

        // items ใช้สำหรับวนลูปแสดงรายการ task แต่ละตัว
        // key = { it.id } ใช้ id เป็น key เพื่อช่วยให้ Compose จัดการ list ได้มีประสิทธิภาพ
        items(tasks, key = { it.id }) { task ->

            // Card ใช้เป็นกล่อง UI ครอบข้อมูลแต่ละ task
            Card(
                modifier = Modifier
                    .fillMaxWidth() // ให้ Card กว้างเต็มหน้าจอ
                    .padding(8.dp) // เว้นระยะรอบ Card
            ) {

                // Row จัด layout แนวนอน
                Row (
                    modifier = Modifier
                        .fillMaxWidth() // ให้ Row กว้างเต็ม
                        .padding(16.dp), // padding ภายใน card
                    horizontalArrangement = Arrangement.SpaceBetween // กระจายซ้ายขวา
                ) {

                    // Column จัด layout แนวตั้ง ใช้แสดงรายละเอียด task
                    Column {


                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium
                        )


                        Text(text = task.category)


                        Text(text = task.dateTime)
                    }


                    IconButton (
                        onClick = {
                            viewModel.deleteTask(task)

                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFFFF0000)
                        )
                    }
                }
            }
        }
    }
}

