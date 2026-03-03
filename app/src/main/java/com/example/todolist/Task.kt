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

fun ActiveTaskScreen(
    viewModel: HomeViewModel,
    navController: NavController,
    userId: Int,
    padding: PaddingValues
) {

    val tasks by viewModel.activeTasks.collectAsState()


    LazyColumn (
        contentPadding = padding
    ) {

        items(tasks, key = { it.id }) { task ->

            TaskCard(
                task = task,
                onChecked = { viewModel.completeTask(task) },
                onDelete = { viewModel.deleteTask(task) },
                onDetail = {
                    navController.navigate("detail/${task.id}/$userId")
                },
                onEdit = {
                    navController.navigate("edit/${task.id}/$userId")
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: TaskEntity,
    onChecked: () -> Unit,
    onDelete: () -> Unit,
    onDetail: () -> Unit,
    onEdit: () -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val maxSwipe = -320f   // 👈 ระยะเลื่อนให้เห็นปุ่มเต็ม ๆ

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        // ปุ่มด้านหลัง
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
                    onEdit()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit"
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            IconButton(
                onClick = {
                    scope.launch { offsetX.animateTo(0f) }
                    onDelete()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete"
                )
            }
        }

        // 🟢 การ์ดด้านหน้า
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val newOffset = (offsetX.value + dragAmount)
                                    .coerceIn(maxSwipe, 0f)
                                offsetX.snapTo(newOffset)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value < maxSwipe / 2) {
                                    offsetX.animateTo(maxSwipe)
                                } else {
                                    offsetX.animateTo(0f)
                                }
                            }
                        }
                    )
                }
                .clickable(enabled = offsetX.value == 0f) {
                    onDetail()
                }
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {

                Checkbox(
                    checked = false,
                    onCheckedChange = { onChecked() }
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        CategoryBadge(task.category)

                        Spacer(modifier = Modifier.width(10.dp))

                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.Gray
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = task.dateTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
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

    FloatingActionButton (
        onClick = { showDialog = true }
    ) {
        Icon(Icons.Default.Add, null)
    }

    if (showDialog) {
        AddTaskDialog(
            onDismiss = { showDialog = false },
            onSave = { title, category, note, date ->
                viewModel.addTask(title, category, note, date)
                showDialog = false
            }
        )
    }
}
