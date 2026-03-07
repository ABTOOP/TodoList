package com.example.todolist

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.items
import androidx.navigation.NavController

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Edit

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.rememberCoroutineScope

import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.font.FontWeight
//------TaskScreen-----------------
@Composable
// ประกาศว่า function นี้เป็น Composable ใช้สร้าง UI

fun ActiveTaskScreen(
    viewModel: HomeViewModel, // ViewModel สำหรับจัดการข้อมูล Task
    navController: NavController, // ใช้สำหรับควบคุมการเปลี่ยนหน้าจอ
    userId: Int, // รับ userId ของผู้ใช้
    padding: PaddingValues // padding ที่ส่งมาจาก Scaffold
) {

    val tasks by viewModel.activeTasks.collectAsState()
    // ดึงรายการ task ที่ยังไม่เสร็จจาก ViewModel
    // collectAsState() ทำให้ UI อัปเดตอัตโนมัติเมื่อข้อมูลเปลี่ยน


    LazyColumn (
        contentPadding = padding
        // ใช้ LazyColumn แสดงรายการ task แบบเลื่อนขึ้นลงได้
    ) {

        items(tasks, key = { it.id }) { task ->
            // วนลูปแสดง task ทีละรายการ
            // ใช้ id เป็น key เพื่อให้ Compose จัดการ list ได้ดีขึ้น

            TaskCard(
                task = task, // ส่งข้อมูล task ไปแสดงใน Card

                onChecked = { viewModel.completeTask(task) },
                // เมื่อกด checkbox จะเรียก completeTask เพื่อ mark ว่าเสร็จแล้ว

                onDelete = { viewModel.deleteTask(task) },
                // เมื่อกดลบ จะเรียก ViewModel ลบ task

                onDetail = {
                    navController.navigate("detail/${task.id}/$userId")
                },
                // เมื่อกดดูรายละเอียด จะไปหน้า detail พร้อมส่ง taskId

                onEdit = {
                    navController.navigate("edit/${task.id}/$userId")
                }
                // เมื่อกดแก้ไข จะไปหน้า edit task
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: TaskEntity, // ข้อมูล task
    onChecked: () -> Unit, // function เมื่อกด checkbox
    onDelete: () -> Unit, // function เมื่อลบ
    onDetail: () -> Unit, // function เมื่อเปิดรายละเอียด
    onEdit: () -> Unit // function เมื่อแก้ไข
) {

    val offsetX = remember { Animatable(0f) }
    // ใช้ Animatable เพื่อควบคุมตำแหน่งการเลื่อนของ Card (Swipe)

    val scope = rememberCoroutineScope()
    // ใช้ coroutine สำหรับ animation

    val maxSwipe = -320f
    // กำหนดระยะ swipe ซ้ายสูงสุด


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        // ปุ่มด้านหลัง (Edit / Delete)
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(end = 24.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = {
                    scope.launch { offsetX.animateTo(0f) }
                    // เลื่อนการ์ดกลับตำแหน่งเดิม

                    onEdit()
                    // เรียก function edit
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color(0xFF6A0DAD)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))
            // เว้นระยะระหว่างปุ่ม

            IconButton(
                onClick = {
                    scope.launch { offsetX.animateTo(0f) }
                    // เลื่อน card กลับตำแหน่งเดิม

                    onDelete()
                    // เรียก function ลบ task
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFFF0000)
                )
            }
        }

        // การ์ดด้านหน้า
        Card(
            shape = RoundedCornerShape(16.dp), // กำหนดมุมโค้ง
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            // กำหนดเงา card

            modifier = Modifier
                .fillMaxWidth()

                .offset { IntOffset(offsetX.value.toInt(), 0) }
                // เลื่อนตำแหน่ง card ตามค่า offsetX (ใช้สำหรับ swipe)

                .pointerInput(Unit) {
                    detectHorizontalDragGestures(

                        onHorizontalDrag = { _, dragAmount ->
                            // เมื่อผู้ใช้ลากนิ้ว

                            scope.launch {
                                val newOffset = (offsetX.value + dragAmount)
                                    .coerceIn(maxSwipe, 0f)
                                // จำกัดระยะ swipe

                                offsetX.snapTo(newOffset)
                                // อัปเดตตำแหน่ง card
                            }
                        },

                        onDragEnd = {
                            // เมื่อปล่อยนิ้ว

                            scope.launch {
                                if (offsetX.value < maxSwipe / 2) {
                                    offsetX.animateTo(maxSwipe)
                                    // เปิดปุ่ม Edit/Delete
                                } else {
                                    offsetX.animateTo(0f)
                                    // ปิด swipe
                                }
                            }
                        }
                    )
                }

                .clickable(enabled = offsetX.value == 0f) {
                    onDetail()
                }
            // ถ้าไม่ได้ swipe จะสามารถกดเปิดรายละเอียด
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {

                Checkbox(
                    checked = false,
                    onCheckedChange = { onChecked() }
                )
                // checkbox สำหรับ mark ว่า task เสร็จแล้ว

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    // แสดงชื่อ task

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        CategoryBadge(task.category)
                        // แสดงหมวดหมู่

                        Spacer(modifier = Modifier.width(10.dp))

                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.Gray
                        )
                        // icon วันที่

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = task.dateTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        // แสดงวันเวลา task
                    }
                }
            }
        }
    }
}


@Composable
fun CategoryBadge(category: String) {

    val bgColor = when (category) {
        "Work" -> Color(0xFFE3F2FD)
        "Study" -> Color(0xFFF3E5F5)
        "Personal" -> Color(0xFFFFE0B2)
        else -> Color.LightGray
    }

    val textColor = when (category) {
        "Work" -> Color(0xFF1976D2)
        "Study" -> Color(0xFF8E24AA)
        "Personal" -> Color(0xFFF4511E)
        else -> Color.DarkGray
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = category.uppercase(),
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}
@Composable
fun AddTaskFAB(viewModel: HomeViewModel) {

    var showDialog by remember { mutableStateOf(false) }
    // state สำหรับควบคุมการแสดง dialog

    FloatingActionButton (
        onClick = { showDialog = true }
    ) {
        Icon(Icons.Default.Add, null)
    }
    // ปุ่ม + สำหรับเพิ่ม task

    if (showDialog) {
        AddTaskDialog(
            onDismiss = { showDialog = false },
            // ปิด dialog

            onSave = { title, category, note, date ->
                viewModel.addTask(title, category, note, date)
                // เรียก ViewModel เพื่อเพิ่ม task

                showDialog = false
                // ปิด dialog หลังบันทึก
            }
        )
    }
}

