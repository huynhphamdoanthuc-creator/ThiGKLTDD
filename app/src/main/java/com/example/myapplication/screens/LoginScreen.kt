package com.example.myapplication.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication.R // QUAN TRỌNG: Import R của project bạn
import com.example.myapplication.viewmodel.AuthViewModel

@Composable
fun LoginScreen(viewModel: AuthViewModel, nav: NavHostController) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    // Dùng Box để xếp chồng hình nền xuống dưới cùng
    Box(modifier = Modifier.fillMaxSize()) {

        // 1. HÌNH NỀN (Nằm dưới cùng)
        Image(
            // Thay 'bg_login' bằng tên hình bạn vừa copy vào drawable
            painter = painterResource(id = R.drawable.login),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            // ContentScale.FillBounds giúp hình lấp đầy toàn bộ màn hình
            contentScale = ContentScale.FillBounds
        )

        // 2. NỘI DUNG (Nằm trên hình nền)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp), // Tăng padding cho thoáng
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Tiêu đề chữ trắng cho nổi trên nền hình
            Text(
                text = "ĐĂNG NHẬP",
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White // Chữ trắng
                )
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Ô nhập Email
            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                // Làm ô nhập hơi trong suốt nhìn cho sang
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.8f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ô nhập Mật khẩu
            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Mật khẩu") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.8f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp),
                    style = TextStyle(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nút Đăng nhập
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        errorMessage = "Vui lòng nhập đầy đủ thông tin!"
                        return@Button
                    }
                    viewModel.login(email, password) { success, role ->
                        if (success) {
                            // MẸO: Ép admin@gmail.com vào màn hình Admin
                            if (role == "admin" || email.trim().lowercase() == "admin@gmail.com") {
                                nav.navigate("admin_home") { popUpTo("login") { inclusive = true } }
                            } else {
                                nav.navigate("user_home") { popUpTo("login") { inclusive = true } }
                            }
                        } else {
                            errorMessage = "Sai email hoặc mật khẩu!"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(25.dp), // Bo tròn nút
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)) // Màu hồng đậm nổi bật
            ) {
                Text("Đăng nhập ngay", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nút chuyển sang Đăng ký
            TextButton(onClick = { nav.navigate("register") }) {
                Text(
                    text = "Chưa có tài khoản? Đăng ký",
                    color = Color.White, // Chữ trắng cho nổi
                    style = TextStyle(fontSize = 16.sp)
                )
            }
        }
    }
}