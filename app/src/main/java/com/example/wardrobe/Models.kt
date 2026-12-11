package com.example.wardrobe

data class ClothingItem(
    val id: Int = 0,
    val name: String,
    val category: String,
    val colorHex: String,
    val iconResName: String? = null,
    val photoUri: String? = null,
    val isInLaundry: Boolean = false,
    val isFavorite: Boolean = false
)

data class Outfit(
    val id: Int = 0,
    val title: String,
    val topIcon: String,
    val bottomIcon: String,
    val shoesIcon: String
)
