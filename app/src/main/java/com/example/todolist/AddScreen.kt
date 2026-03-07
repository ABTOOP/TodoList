package com.example.todolist

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Calendar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(

    // ฟังก์ชันที่จะทำงานเมื่อกดปิด Dialog
    onDismiss: () -> Unit,

    // ฟังก์ชันที่จะทำงานเมื่อกด Save โดยจะส่งค่า 4 ค่าออกไป
    onSave: (String, String, String, String) -> Unit
) {

    // ดึง context ของ Android มาใช้ (จำเป็นสำหรับ DatePickerDialog)
    val context = LocalContext.current
    // state สำหรับเก็บชื่อ Task
    var title by remember { mutableStateOf("") }
    // state สำหรับเก็บ category โดย default คือ Study
    var category by remember { mutableStateOf("Study") }
    // state สำหรับเก็บ note
    var note by remember { mutableStateOf("") }
    // state สำหรับเก็บวันและเวลา
    var dateTime by remember { mutableStateOf("") }
    // list ของ category ที่ให้เลือก
    val categories = listOf("Work", "Study", "Personal", "Health")
    // state สำหรับควบคุมการเปิด/ปิด dropdown menu
    var expanded by remember { mutableStateOf(false) }

    // สร้าง AlertDialog (Dialog popup)
    AlertDialog(

        // ถ้าผู้ใช้แตะนอก Dialog จะเรียก onDismiss
        onDismissRequest = onDismiss,

        // ปุ่ม Save
        confirmButton = {
            Button(
                onClick = {

                    // ส่งค่าทั้งหมดออกไปยังฟังก์ชัน onSave
                    onSave(title, category, note, dateTime)

                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6A0DAD)
                )
            ) {
                Text("Save") // ข้อความบนปุ่ม

            }

        },

        // ปุ่ม Cancel
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },

        // หัวข้อ Dialog
        title = { Text("Add Task") },

        // เนื้อหาหลักของ Dialog
        text = {

            Column(

                // เว้นระยะห่างระหว่าง component 12dp
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {


                // Title Input


                OutlinedTextField(
                    value = title, // ค่าที่แสดงในช่อง
                    onValueChange = { title = it }, // เมื่อพิมพ์จะ update state
                    label = { Text("Title") }, // label ของช่อง
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Dropdown

                ExposedDropdownMenuBox(

                    // dropdown เปิดหรือปิด
                    expanded = expanded,

                    // เมื่อคลิกจะ toggle dropdown
                    onExpandedChange = { expanded = !expanded }
                ) {

                    OutlinedTextField(
                        value = category, // แสดง category ที่เลือก
                        onValueChange = {}, // ไม่ให้แก้ไขโดยการพิมพ์
                        readOnly = true, // อ่านอย่างเดียว
                        label = { Text("Category") },

                        // icon ลูกศร dropdown
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },

                        modifier = Modifier
                            .menuAnchor() // กำหนด anchor ของ dropdown
                            .fillMaxWidth()
                    )

                    // เมนู dropdown
                    ExposedDropdownMenu(

                        // เปิดหรือปิด
                        expanded = expanded,

                        // เมื่อกดออกนอก menu
                        onDismissRequest = { expanded = false }
                    ) {

                        // loop categories list
                        categories.forEach { item ->

                            DropdownMenuItem(

                                // แสดงชื่อ category
                                text = { Text(item) },

                                // เมื่อเลือก category
                                onClick = {

                                    // update ค่า category
                                    category = item

                                    // ปิด dropdown
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )


                Box(

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)


                        .background(Color.LightGray, RoundedCornerShape(8.dp))

                        // เมื่อคลิก
                        .clickable {

                            // สร้าง Calendar object
                            val calendar = Calendar.getInstance()

                            // เปิด DatePickerDialog
                            DatePickerDialog(
                                context,

                                // เมื่อเลือกวันที่
                                { _, year, month, day ->

                                    // เปิด TimePickerDialog ต่อ
                                    TimePickerDialog(
                                        context,

                                        // เมื่อเลือกเวลา
                                        { _, hour, minute ->

                                            // บันทึกวันที่ + เวลา
                                            dateTime =
                                                "$day/${month + 1}/$year  $hour:$minute"
                                        },

                                        // ค่าเริ่มต้นของเวลา
                                        calendar.get(Calendar.HOUR_OF_DAY),
                                        calendar.get(Calendar.MINUTE),

                                        // ใช้เวลาแบบ 24 ชั่วโมง
                                        true
                                    ).show()

                                },

                                // ค่าเริ่มต้นของ date picker
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },

                    contentAlignment = Alignment.CenterStart
                ) {

                    // แสดงข้อความในกล่อง
                    Text(

                        // ถ้ายังไม่เลือกจะแสดงข้อความนี้
                        text = if (dateTime.isEmpty())
                            "Tap to select Date & Time"
                        else
                            dateTime,

                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }
        }
    )
}
