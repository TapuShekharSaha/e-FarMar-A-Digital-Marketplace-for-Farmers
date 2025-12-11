package com.efarmar.myapplication.models

import android.os.Parcelable
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: String = "",
    val location: String = "",
    val rating: Float = 0.0f,
    val brandName: String = "",
    val imageUrl: String = "",
    val sellerName: String = "",
    val mobileNumber: String = "",
    val whatsappNumber: String = "",
    val category: String = "",
    val description: String = "",
    val minimumOrder: Int = 0,
    val isBestseller: Boolean = false,
    val isTrending: Boolean = false,
    var quantityInCart: Int = 0,
    val sellerId: String = "",
    @ServerTimestamp
    val timestamp: Date? = null
) : Parcelable
