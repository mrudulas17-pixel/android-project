package com.example.kutirakushala

data class Business(
    val businessId: String = "",
    val name: String = "",
    val ownerName: String = "",
    val skillArea: String = "",
    val location: String = "",           // District, Karnataka
    val phoneNumber: String = "",
    val description: String = "",
    val isAvailable: Boolean = true,
    val capacityUnits: Int = 0,
    val capacityPeriod: String = "this week",
    val category: String = "",           // Food | Craft | Textile | Other
    val profileImageUrl: String = "",
    val tags: List<String> = emptyList() // e.g. ["Handwoven", "B2B Wholesale"]
)
