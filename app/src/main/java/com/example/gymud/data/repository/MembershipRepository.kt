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

    // Comprar o renovar membresía y registrar el ingreso financiero en Firestore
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
            val calendar = Calendar.getInstance()
            calendar.time = currentDate

            when (plan.id) {
                "plan_daily" -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                "plan_monthly" -> calendar.add(Calendar.MONTH, 1)
                "plan_quarterly" -> calendar.add(Calendar.MONTH, 3)
                "plan_semiannual" -> calendar.add(Calendar.MONTH, 6)
                else -> calendar.add(Calendar.YEAR, 1)
            }

            val startDateStr = dateFormat.format(currentDate)
            val endDateStr = dateFormat.format(calendar.time)
            val paymentId = "pay_${System.currentTimeMillis()}"

            // 1. Crear objeto de historial de pago
            val paymentHistory = MembershipPaymentHistory(
                id = paymentId,
                userId = uidToUse,
                planId = plan.id,
                planName = plan.name,
                amountDisplay = plan.priceDisplay,
                amount = plan.priceAmount,
                paymentDate = startDateStr,
                startDate = startDateStr,
                endDate = endDateStr,
                paymentMethod = paymentMethod,
                status = "ACTIVA",
                timestamp = System.currentTimeMillis()
            )

            // Guardar historial en la subcolección del usuario
            firestore.collection("users")
                .document(uidToUse)
                .collection("membership_history")
                .document(paymentId)
                .set(paymentHistory)
                .await()

            // 2. Actualizar estado del usuario en la colección 'users'
            firestore.collection("users")
                .document(uidToUse)
                .update(
                    mapOf(
                        "membershipActive" to true,
                        "isMembershipActive" to true,
                        "activePlanName" to plan.name,
                        "activePlanExpiry" to endDateStr,
                        "lastPaymentAmount" to plan.priceAmount
                    )
                )
                .await()

            // 3. Registrar el INGRESO en la colección 'finances' para el tablero Admin
            val financeDocRef = firestore.collection("finances").document()
            val financeEntry = Finances(
                id = financeDocRef.id,
                type = "INCOME",
                amount = plan.priceAmount,
                concept = "Membresía ${plan.name} - $userName",
                date = Timestamp.now(),
                userId = uidToUse
            )
            financeDocRef.set(financeEntry).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Escuchar el historial de pagos del usuario en tiempo real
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

    // Obtener membresía activa del usuario desde Firestore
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
