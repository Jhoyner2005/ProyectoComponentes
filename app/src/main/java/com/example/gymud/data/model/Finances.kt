package com.example.gymud.data.model

import com.google.firebase.Timestamp

/**
 * Modelo de datos para gestionar transacciones financieras del gimnasio.
 * Puede registrar Ingresos ("INCOME") o Gastos ("EXPENSE").
 */
data class Finances(
    val id: String = "",
    val type: String = "INCOME",
    val amount: Double = 0.0,
    val concept: String = "",
    val date: Timestamp = Timestamp.now(),
    val userId: String = ""
)
