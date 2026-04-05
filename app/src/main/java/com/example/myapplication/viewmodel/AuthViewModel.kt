package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.example.myapplication.model.User

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference("users")

    var currentUserRole by mutableStateOf<String?>(null)
        private set

    // Sửa: Thêm role vào callback để màn hình Login biết đường điều hướng
//    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
//        auth.signInWithEmailAndPassword(email, password)
//            .addOnSuccessListener {
//                val uid = auth.currentUser?.uid ?: return@addOnSuccessListener
//
//                // Lấy role XONG MỚI trả về kết quả thành công
//                db.child(uid).child("role").get().addOnSuccessListener { snapshot ->
//                    val role = snapshot.value.toString()
//                    currentUserRole = role
//                    onResult(true, role)
//                }.addOnFailureListener {
//                    onResult(false, null)
//                }
//            }
//            .addOnFailureListener {
//                onResult(false, null)
//            }
//    }
    fun login(email: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = auth.currentUser?.uid ?: ""
                // Bước quan trọng: Đọc role từ Realtime Database
                FirebaseDatabase.getInstance().getReference("users").child(uid)
                    .get().addOnSuccessListener { snapshot ->
                        val role = snapshot.child("role").value.toString()
                        onResult(true, role) // Trả về true và role (admin hoặc user)
                    }.addOnFailureListener {
                        onResult(true, "user") // Nếu lỗi database, mặc định là user
                    }
            } else {
                onResult(false, null)
            }
        }
    }

    // Sửa: Thêm callback để màn hình Register hiển thị thông báo hoặc chuyển trang
    fun register(email: String, password: String, name: String, onResult: (Boolean, String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { task ->
                val uid = task.user?.uid ?: ""
                // Tạo object user khớp với hình database bạn gửi (có name, email, role)
                val user = mapOf(
                    "uid" to uid,
                    "email" to email,
                    "name" to name,
                    "role" to "user" // Mặc định đăng ký là user thường
                )
                db.child(uid).setValue(user).addOnCompleteListener {
                    if (it.isSuccessful) {
                        onResult(true, "Đăng ký thành công!")
                    } else {
                        onResult(false, "Lỗi lưu database")
                    }
                }
            }
            .addOnFailureListener {
                onResult(false, it.message ?: "Lỗi đăng ký")
            }
    }

    fun checkUser() {
        val user = auth.currentUser
        if (user != null && currentUserRole == null) {
            getRole(user.uid)
        }
    }

    private fun getRole(uid: String) {
        db.child(uid).child("role").get().addOnSuccessListener {
            currentUserRole = it.value.toString()
        }
    }

    fun logout() {
        auth.signOut()
        currentUserRole = null
    }
}