package com.example.gymud.data.repository

import com.example.gymud.data.model.Finances
import com.example.gymud.data.model.MembershipPaymentHistory
import com.example.gymud.data.model.MembershipPlan
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MembershipRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val currentUid: String?
        get() = auth.currentUser?.uid

    // Comprar o renovar membresía con fechas consecutivas y límite de 2 membresías activas/programadas
    suspend fun purchaseOrRenewMembership(
        plan: MembershipPlan,
        paymentMethod: String,
        userId: String = "",
        userName: String = "Usuario"
    ): Result<Unit> {
        val uidToUse = if (userId.isNotEmpty()) userId else (currentUid ?: return Result.failure(Exception("Sesión no iniciada")))
        return try {
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val currentDate = Date()

            // 1. Obtener historial para verificar membresías vigentes (activas o programadas)
            val historyDocs = firestore.collection("users")
                .document(uidToUse)
                .collection("membership_history")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            val historyList = historyDocs.toObjects(MembershipPaymentHistory::class.java)

            // Filtrar las membresías cuya fecha final aún no ha vencido
            val activeOrQueued = historyList.filter { payment ->
                try {
                    val endDate = dateFormat.parse(payment.endDate)
                    endDate != null && endDate.after(Date(currentDate.time - 24 * 60 * 60 * 1000))
                } catch (e: Exception) {
                    false
                }
            }

            // REGLA: Máximo 2 membresías (1 activa + 1 programada)
            if (activeOrQueued.size >= 2) {
                return Result.failure(
                    Exception("LÍMITE ALCANZADO: Ya tienes 2 membresías registradas (una activa y una programada). No puedes adquirir más hasta que venza tu plan actual.")
                )
            }

            // 2. Determinar la Fecha de Inicio y Estado
            val startDate: Date
            val status: String

            if (activeOrQueued.isNotEmpty()) {
                // Si ya tiene una membresía activa, la nueva iniciará justo el día que termine la más lejana
                val latestEndDate = activeOrQueued.mapNotNull {
                    try { dateFormat.parse(it.endDate) } catch (e: Exception) { null }
                }.maxOrNull() ?: currentDate

                startDate = latestEndDate
                status = "PROGRAMADA"
            } else {
                // Si no tiene ninguna membresía activa, inicia el día de hoy
                startDate = currentDate
                status = "ACTIVA"
            }

            // Calcular fecha de vencimiento según la duración del plan
            val calendar = Calendar.getInstance()
            calendar.time = startDate

            when (plan.id) {
                "plan_daily" -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                "plan_monthly" -> calendar.add(Calendar.MONTH, 1)
                "plan_quarterly" -> calendar.add(Calendar.MONTH, 3)
                "plan_semiannual" -> calendar.add(Calendar.MONTH, 6)
                else -> calendar.add(Calendar.YEAR, 1)
            }

            val startDateStr = dateFormat.format(startDate)
            val endDateStr = dateFormat.format(calendar.time)
            val paymentId = "pay_${System.currentTimeMillis()}"

            // 3. Crear el registro en el historial de pagos
            val paymentHistory = MembershipPaymentHistory(
                id = paymentId,
                userId = uidToUse,
                planId = plan.id,
                planName = plan.name,
                amountDisplay = plan.priceDisplay,
                amount = plan.priceAmount,
                paymentDate = dateFormat.format(currentDate),
                startDate = startDateStr,
                endDate = endDateStr,
                paymentMethod = paymentMethod,
                status = status,
                timestamp = System.currentTimeMillis()
            )

            firestore.collection("users")
                .document(uidToUse)
                .collection("membership_history")
                .document(paymentId)
                .set(paymentHistory)
                .await()

            // 4. Actualizar estado del usuario en la colección 'users'
            val updateData = mutableMapOf<String, Any>(
                "membershipActive" to true,
                "isMembershipActive" to true,
                "lastPaymentAmount" to plan.priceAmount,
                "activePlanExpiry" to endDateStr
            )

            // Si es la primera membresía activa, guardar el nombre del plan
            if (activeOrQueued.isEmpty()) {
                updateData["activePlanName"] = plan.name
            }

            firestore.collection("users")
                .document(uidToUse)
                .update(updateData)
                .await()

            // 5. Registrar el ingreso financiero para el Admin Dashboard
            val financeDocRef = firestore.collection("finances").document()
            val financeEntry = Finances(
                id = financeDocRef.id,
                type = "INCOME",
                amount = plan.priceAmount,
                concept = "Membresía ${plan.name} - $userName ($status)",
                date = Timestamp.now(),
                userId = uidToUse
            )
            financeDocRef.set(financeEntry).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Escuchar historial de pagos en tiempo real
    fun getPaymentHistoryStream(userId: String = ""): Flow<List<MembershipPaymentHistory>> = callbackFlow {
        val uidToUse = if (userId.isNotEmpty()) userId else currentUid
        if (uidToUse.isNullOrEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(uidToUse)
            .collection("membership_history")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(MembershipPaymentHistory::class.java)
                } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    // Obtener información de la membresía activa del usuario desde Firestore
    fun getActiveMembershipStream(userId: String = ""): Flow<Pair<String, String>> = callbackFlow {
        val uidToUse = if (userId.isNotEmpty()) userId else currentUid
        if (uidToUse.isNullOrEmpty()) {
            trySend(Pair("Sin membresía activa", "---"))
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(uidToUse)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) {
                    trySend(Pair("Sin membresía activa", "---"))
                    return@addSnapshotListener
                }
                val isActive = snapshot.getBoolean("isMembershipActive") ?: snapshot.getBoolean("membershipActive") ?: false
                val planName = snapshot.getString("activePlanName") ?: if (isActive) "Plan Activo" else "Sin membresía activa"
                val expiry = snapshot.getString("activePlanExpiry") ?: "---"
                trySend(Pair(planName, expiry))
            }
        awaitClose { listener.remove() }
    }
}
