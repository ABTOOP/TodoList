package com.example.todolist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SignUpScreen(
    navController: NavController,
    repository: TodoRepository
) {

    // สร้าง coroutine scope สำหรับเรียก suspend function เช่น database
    val scope = rememberCoroutineScope()

    // ตัวแปรเก็บค่า email ที่ผู้ใช้พิมพ์
    var email by remember { mutableStateOf("") }

    // ตัวแปรเก็บ password
    var password by remember { mutableStateOf("") }

    // ใช้ควบคุมการแสดง/ซ่อน password
    var passwordVisible by remember { mutableStateOf(false) }

    // ตัวแปรเก็บข้อความ error เช่น password สั้นเกิน
    var error by remember { mutableStateOf("") }

    // กล่องหลักของหน้าจอ
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7F8))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {

        // Card คือกล่อง UI
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {

            // Column ใช้จัดเรียง component ในแนวตั้ง
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Logo
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            Color(0xFF197FE6).copy(alpha = 0.1f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    // Icon สมัครสมาชิก
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = Color(0xFF6A0DAD
                        ),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))


                Text(
                    text = "Create Account",
                    style = MaterialTheme.typography.headlineMedium
                )


                Text(
                    text = "Start organizing your tasks",
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 🔹 ช่องกรอก Email
                OutlinedTextField(
                    value = email, // ค่าปัจจุบันของ email
                    onValueChange = { email = it }, // เมื่อผู้ใช้พิมพ์ค่าใหม่
                    label = { Text("Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ช่องกรอก Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),

                    // ซ่อน password
                    visualTransformation =
                        if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),

                    // ปุ่มเปิด/ปิดการมองเห็น password
                    trailingIcon = {
                        IconButton(onClick = {
                            passwordVisible = !passwordVisible
                        }) {
                            Icon(
                                imageVector =
                                    if (passwordVisible)
                                        Icons.Default.VisibilityOff
                                    else
                                        Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // แสดง error ถ้ามี
                if (error.isNotEmpty()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ปุ่มสมัครสมาชิก
                Button(
                    onClick = {

                        // ใช้ coroutine เพื่อเรียก database
                        scope.launch {

                            // ตรวจสอบ email ต้องมี @
                            if (!email.contains("@")) {
                                error = "Email must contain @"
                                return@launch
                            }

                            // ตรวจสอบ password ต้อง >= 6 ตัว
                            if (password.length < 6) {
                                error = "Password must be at least 6 characters"
                                return@launch
                            }

                            // เรียก repository เพื่อบันทึก user ลง database
                            repository.register(email, password)

                            // กลับไปหน้า login
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),

                    // สีปุ่ม
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6A0DAD
                        )
                    )
                ) {
                    Text("Sign Up", fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ลิงก์กลับไปหน้า login
                Row {


                    Text("Already have an account? ")

                    // ปุ่ม Sign In
                    Text(
                        text = "Sign In",
                        color = Color(0xFF6A0DAD
                        ),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {

                            // กลับไปหน้า login
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
