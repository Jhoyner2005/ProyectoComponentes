package com.example.gymud.data.model

data class MembershipPlan(
    val id: String = "",
    val name: String = "",
    val priceDisplay: String = "",
    val priceAmount: Double = 0.0,
    val durationText: String = "",
    val durationDays: Int = 30,
    val description: String = "",
    val features: List<String> = emptyList(),
    val isPopular: Boolean = false,
    val isBestValue: Boolean = false
)

data class MembershipPaymentHistory(
    val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val planName: String = "",
    val amountDisplay: String = "",
    val amount: Double = 0.0,
    val paymentDate: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val paymentMethod: String = "",
    val status: String = "ACTIVA",
    val timestamp: Long = System.currentTimeMillis()
)