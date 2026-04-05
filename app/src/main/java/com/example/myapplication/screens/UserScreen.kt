package com.example.myapplication.screens

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.google.firebase.database.*
import com.example.myapplication.Product
import com.example.myapplication.R
import com.example.myapplication.viewmodel.AuthViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(viewModel: AuthViewModel, navController: NavHostController) {

    // Định nghĩa bảng màu xanh lá
    val greenDark = Color(0xFF2E7D32)  // Xanh lá đậm (Tiêu đề)
    val greenMedium = Color(0xFF4CAF50) // Xanh lá vừa (Giá tiền)
    val greenLight = Color(0xFFF1F8E9)  // Xanh lá cực nhạt (Nền Card)

    val database = FirebaseDatabase.getInstance().getReference("products")
    var productList by remember { mutableStateOf(listOf<Product>()) }
    val formatter = NumberFormat.getNumberInstance(Locale.US)

    val imageList = listOf(
        R.drawable.banhmi,
        R.drawable.banhcuonnong,
        R.drawable.comnam,
        R.drawable.sandwich,
        R.drawable.banhloc,
        R.drawable.suadaunanh,
        R.drawable.cafemuoi,
        R.drawable.matchalatte
    )

    LaunchedEffect(Unit) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Product>()
                snapshot.children.forEach {
                    val product = it.getValue(Product::class.java)
                    product?.let { list.add(it) }
                }
                productList = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "THỰC ĐƠN (KHÁCH)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }) {
                        // Nút đăng xuất màu trắng cho nổi trên nền xanh
                        Text("Đăng xuất", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = greenDark)
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

            Text(
                "Chào mừng bạn đến với EAT EAT EAT",
                style = MaterialTheme.typography.titleMedium,
                color = greenDark,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                itemsIndexed(productList) { index, product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = greenLight) // Nền card xanh nhạt
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val imageRes = imageList[index % imageList.size]
                            Image(
                                painter = painterResource(id = imageRes),
                                contentDescription = null,
                                modifier = Modifier.size(70.dp)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    product.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    "Giá: ${formatter.format(product.price.toLong())} đ",
                                    color = greenDark, // Giá tiền màu xanh đậm cho dễ nhìn
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Loại: ${product.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}