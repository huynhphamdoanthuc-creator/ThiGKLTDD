package com.example.myapplication

import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.navigation.AppNavigation
import com.example.myapplication.viewmodel.AuthViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import java.text.NumberFormat
import java.util.Locale
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import coil.compose.AsyncImage // Thư viện để load ảnh từ link

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            AppNavigation(authViewModel)
        }
    }
}

data class Product(
    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "" // Logic của bạn đã có trường này
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: AuthViewModel, navController: NavHostController) {

    val pinkDark = Color(0xFFAD1457)
    val pinkMedium = Color(0xFFE91E63)
    val pinkLight = Color(0xFFFCE4EC)

    val categoryOptions = listOf("Món ăn", "Đồ uống")
    val database = FirebaseDatabase.getInstance().getReference("products")

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") } // Thêm state để nhập link ảnh
    var expanded by remember { mutableStateOf(false) }
    var price by remember { mutableStateOf(TextFieldValue("")) }

    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var productList by remember { mutableStateOf(listOf<Product>()) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    var nameError by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }

    val formatter = NumberFormat.getNumberInstance(Locale.US)

    LaunchedEffect(Unit) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Product>()
                for (data in snapshot.children) {
                    try {
                        val product = data.getValue(Product::class.java)
                        product?.let { list.add(it) }
                    } catch (_: Exception) {}
                }
                productList = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EAT EAT EAT (Admin)", color = Color.White, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Đăng xuất", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = pinkDark)
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

            // Name input
            TextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = it.isBlank()
                },
                label = { Text("Tên món ăn/đồ uống") },
                isError = nameError,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedLabelColor = pinkDark, focusedIndicatorColor = pinkDark)
            )
            if (nameError) Text("Không được để trống nha!", color = Color.Red)

            Spacer(modifier = Modifier.height(8.dp))

            // Ô NHẬP LINK ẢNH (Mới thêm vào)
            TextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Dán link ảnh từ Google") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedLabelColor = pinkDark, focusedIndicatorColor = pinkDark)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Loại") },
                    isError = categoryError,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedLabelColor = pinkDark, focusedIndicatorColor = pinkDark)
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categoryOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                category = option
                                categoryError = false
                                expanded = false
                            }
                        )
                    }
                }
            }
            if (categoryError) Text("Không được để trống nha!", color = Color.Red)

            Spacer(modifier = Modifier.height(8.dp))

            // Price input
            TextField(
                value = price,
                onValueChange = { input ->
                    val clean = input.text.replace(",", "").replace("đ", "").trim()
                    if (clean.isEmpty()) {
                        price = TextFieldValue("")
                        priceError = false
                        return@TextField
                    }
                    val number = clean.toLongOrNull()
                    if (number != null) {
                        val formatted = formatter.format(number)
                        price = TextFieldValue(formatted, TextRange(formatted.length))
                        priceError = false
                    } else {
                        price = input
                        priceError = true
                    }
                },
                label = { Text("Giá") },
                isError = priceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedLabelColor = pinkDark, focusedIndicatorColor = pinkDark)
            )
            if (priceError) Text("Không được để trống nha!", color = Color.Red)

            Spacer(modifier = Modifier.height(12.dp))

            // Add/update button
            Button(
                onClick = {
                    val priceValue = price.text.replace(",", "").replace("đ", "").toDoubleOrNull()
                    nameError = name.isBlank()
                    categoryError = category.isBlank()
                    priceError = priceValue == null
                    if (nameError || categoryError || priceError) return@Button

                    if (selectedProduct == null) {
                        val id = database.push().key ?: return@Button
                        // Thêm imageUrl vào đây
                        val product = Product(id, name, category, priceValue!!, imageUrl)
                        database.child(id).setValue(product)
                    } else {
                        // Cập nhật cả imageUrl
                        val updatedProduct = Product(selectedProduct!!.id, name, category, priceValue!!, imageUrl)
                        database.child(selectedProduct!!.id).setValue(updatedProduct)
                        selectedProduct = null
                    }

                    name = ""
                    category = ""
                    price = TextFieldValue("")
                    imageUrl = "" // Reset link ảnh
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pinkMedium)
            ) {
                Text(if (selectedProduct == null) "THÊM SẢN PHẨM" else "CẬP NHẬT", fontWeight = FontWeight.Bold)
            }

            if (selectedProduct != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        selectedProduct = null
                        name = ""
                        category = ""
                        price = TextFieldValue("")
                        imageUrl = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = pinkDark)
                ) { Text("HUỶ SỬA") }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Danh sách sản phẩm", style = MaterialTheme.typography.titleMedium, color = pinkDark, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                itemsIndexed(productList) { index, product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        elevation = CardDefaults.cardElevation(6.dp),
                        colors = CardDefaults.cardColors(containerColor = pinkLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // DÙNG ASYNCIMAGE ĐỂ LOAD LINK GOOGLE
                            AsyncImage(
                                model = product.imageUrl,
                                contentDescription = "Product Image",
                                modifier = Modifier.size(70.dp),
                                // Nếu link trống hoặc lỗi thì hiện ảnh mặc định từ drawable của bạn
                                error = painterResource(id = R.drawable.banhmi),
                                placeholder = painterResource(id = R.drawable.banhmi)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text("Tên: ${product.name}", fontWeight = FontWeight.Bold, color = pinkDark)
                                Text("Giá: ${formatter.format(product.price.toLong())} đ")
                                Text("Loại: ${product.category}")
                            }

                            Column {
                                IconButton(onClick = {
                                    selectedProduct = product
                                    name = product.name
                                    category = product.category
                                    imageUrl = product.imageUrl // Lấy link ảnh cũ để sửa
                                    price = TextFieldValue(
                                        formatter.format(product.price.toLong()),
                                        TextRange(formatter.format(product.price.toLong()).length)
                                    )
                                    nameError = false
                                    categoryError = false
                                    priceError = false
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = pinkDark)
                                }

                                IconButton(onClick = {
                                    productToDelete = product
                                    showDeleteDialog = true
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && productToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xác nhận xóa") },
            text = { Text("Bạn có chắc chắn muốn xóa món '${productToDelete!!.name}' này?") },
            confirmButton = {
                TextButton(onClick = {
                    database.child(productToDelete!!.id).removeValue()
                    showDeleteDialog = false
                    productToDelete = null
                }) { Text("Xóa", color = Color.Red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    productToDelete = null
                }) { Text("Huỷ") }
            }
        )
    }
}