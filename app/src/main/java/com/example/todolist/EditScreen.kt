package com.example.todolist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.app.DatePickerDialog
import android.app.TimePickerDialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    navController: NavController,      // ใช้สำหรับเปลี่ยนหน้าจอ (Navigation)
    repository: TodoRepository,        // ใช้ติดต่อกับฐานข้อมูลผ่าน Repository
    userId: Int,                       // id ของผู้ใช้ที่ login อยู่
    taskId: Int                        // id ของ task ที่ต้องการแก้ไข
) {

    // Coroutine scope สำหรับรันงาน async เช่น update database
    val scope = rememberCoroutineScope()

    // ใช้ context สำหรับเรียก dialog เช่น DatePicker
    val context = LocalContext.current

    // state เก็บข้อมูลของ task เพื่อแสดงในช่องกรอกข้อมูล
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }

    // ทำงานครั้งแรกตอนที่หน้าจอถูกสร้าง
    LaunchedEffect(Unit) {

        // ดึงข้อมูล task จาก database ตาม taskId
        val task = repository.getTaskById(taskId)

        // ถ้ามี task ให้เอาข้อมูลมาใส่ใน state
        task?.let {
            title = it.title
            category = it.category
            note = it.note
            dateTime = it.dateTime
        }
    }

    // Scaffold ใช้เป็น layout หลักของหน้าจอ
    Scaffold(
        topBar = {

            // แถบด้านบน
            TopAppBar(title = { Text("Edit Task") })
        }
    ) { padding ->

        // layout หลักของหน้าจอ
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            // ช่องแก้ไข Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it }, // update state เมื่อผู้ใช้พิมพ์
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            // ช่องแก้ไข Category
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth()
            )

            // ช่องแก้ไข Note
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ส่วนเลือกวันและเวลา
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {

                        // สร้าง calendar สำหรับใช้เป็นค่าเริ่มต้น
                        val calendar = java.util.Calendar.getInstance()

                        // เปิด DatePickerDialog
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->

                                // เอาเวลาเริ่มต้นจาก calendar
                                val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
                                val minute = calendar.get(java.util.Calendar.MINUTE)

                                // เปิด TimePickerDialog หลังจากเลือกวันที่
                                TimePickerDialog(
                                    context,
                                    { _, selectedHour, selectedMinute ->

                                        // บันทึกวันและเวลาที่เลือก
                                        dateTime =
                                            "$day/${month + 1}/$year  $selectedHour:$selectedMinute"
                                    },
                                    hour,
                                    minute,
                                    true
                                ).show()

                            },
                            calendar.get(java.util.Calendar.YEAR),
                            calendar.get(java.util.Calendar.MONTH),
                            calendar.get(java.util.Calendar.DAY_OF_MONTH)
                        ).show()
                    }
            ) {

                // แสดงวันที่และเวลาที่เลือก
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = if (dateTime.isEmpty())
                            "Tap to select Date & Time"
                        else
                            dateTime
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ปุ่ม Save สำหรับบันทึกการแก้ไข
            Button(
                onClick = {

                    // ใช้ coroutine เพื่อ update database
                    scope.launch {

                        repository.updateTask(

                            // ส่งข้อมูล task ที่แก้ไขไป update
                            TaskEntity(
                                id = taskId,
                                userId = userId,
                                title = title,
                                category = category,
                                note = note,
                                dateTime = dateTime
                            )
                        )

                        // กลับไปหน้าก่อนหน้า
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}