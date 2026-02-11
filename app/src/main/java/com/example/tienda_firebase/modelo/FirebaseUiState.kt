package com.example.tienda_firebase.modelo

data class FirebaseUiState(
    val email: String="",
    val contrasena: String ="",
    val emailError: Boolean=false
)
data class  Producto(
    var id: String="",
    val nombre:String="",
    val precio: String="",
    val urlImagen:String="",
    val descripcion: String=""
)