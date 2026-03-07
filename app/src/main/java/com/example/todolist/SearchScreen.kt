package com.example.todolist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// บอกว่า function นี้เป็น Composable ใช้สร้าง UI ด้วย Jetpack Compose
fun SearchScreen(
    navController: NavController, // ใช้สำหรับควบคุมการเปลี่ยนหน้าจอ (Navigation)
    repository: TodoRepository, // ตัวจัดการข้อมูล เช่น ดึงหรือค้นหา task จาก database
    userId: Int // รับ userId เพื่อใช้กรองข้อมูล task ของผู้ใช้คนนั้น
) {

    val viewModel = remember {
        SearchViewModel(repository, userId)
    }
    // สร้าง SearchViewModel และใช้ remember เพื่อไม่ให้สร้างใหม่ทุกครั้งที่ UI recomposition

    val query by viewModel.query.collectAsState()
    // รับค่าคำค้นหาจาก ViewModel
    // collectAsState() ทำให้ UI อัปเดตอัตโนมัติเมื่อ query เปลี่ยน

    val results by viewModel.results.collectAsState()
    // รับรายการผลลัพธ์ task ที่ค้นหาได้จาก ViewModel
    // UI จะอัปเดตอัตโนมัติเมื่อ results เปลี่ยน

    Scaffold(

        topBar = {
            TopAppBar(
                title = { Text("Search Task") },

                navigationIcon = {
                    IconButton (
                        onClick = { navController.popBackStack() }
                    ) {
                        // เมื่อกดปุ่มนี้ จะกลับไปหน้าก่อนหน้า

                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        // แสดงไอคอนลูกศรย้อนกลับ
                    }
                }
            )
        }
    ) { padding ->

        Column (Modifier.padding(padding)) {


            OutlinedTextField(
                value = query,
                // ค่าที่แสดงในช่องค้นหา

                onValueChange = { viewModel.updateQuery(it) },
                // เมื่อผู้ใช้พิมพ์ข้อความ จะเรียก updateQuery() ใน ViewModel

                label = { Text("Search...") },


                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            LazyColumn {
                // ใช้แสดงรายการข้อมูลแบบเลื่อนขึ้นลงได้

                items(results) { task ->
                    // วนลูปแสดง task แต่ละรายการจากผลลัพธ์การค้นหา

                    Card (
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable {
                                navController.navigate(
                                    "edit/${task.id}/$userId"
                                )
                                // เมื่อกด card จะไปหน้า edit task
                                // พร้อมส่ง task.id และ userId ไปด้วย
                            }
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            // จัดข้อมูลใน card เป็นแนวตั้ง

                            Text(
                                task.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            // แสดงชื่อ task

                            Text(task.category)
                            // แสดงหมวดหมู่ของ task
                        }
                    }
                }
            }
        }
    }
}