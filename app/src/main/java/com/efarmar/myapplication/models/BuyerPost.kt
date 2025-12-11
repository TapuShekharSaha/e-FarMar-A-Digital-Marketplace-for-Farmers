package com.efarmar.myapplication.models

import java.util.Date

data class BuyerPost(
    val id: String,
    val buyerName: String,
    val buyerImage: String,
    val productType: String,
    val priceRange: String,
    val requiredQuantity: String,
    val specialRequirements: String,
    val location: String,
    val timestamp: Date,
    val contactPhone: String
)