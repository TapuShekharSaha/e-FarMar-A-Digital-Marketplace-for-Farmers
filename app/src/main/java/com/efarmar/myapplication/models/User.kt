package com.efarmar.myapplication.models

data class User(
    val name: String,
    val email: String,
    val phone: String,
    val address: String,
    val location: String,
    val profileImage: String? = null,
    val isSeller: Boolean = false
)