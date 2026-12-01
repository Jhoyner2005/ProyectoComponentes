package com.example.gymud.data.repository

import com.example.gymud.data.model.MembershipPaymentHistory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class MembershipRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val uid: String?
        get() = auth.currentUser?.uid

    suspend fun saveMembershipPurchase(payment: MembershipPaymentHistory): Result<Unit> {
        val currentUid = uid ?: return Result.failure(Exception("Sesión no iniciada"))
        return try {
            val paymentData = payment.copy(userId = currentUid)

            firestore.collection("users")
                .document(currentUid)
                .collection("membership_history")
                .document(paymentData.id)
                .set(paymentData)
                .await()

            firestore.collection("users")
                .document(currentUid)
                .update(
                    mapOf(
                        "activePlanName" to paymentData.planName,
                        "activePlanExpiry" to paymentData.endDate,
                        "membershipStatus" to "ACTIVA"
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserPaymentHistory(): List<MembershipPaymentHistory> {
        val currentUid = uid ?: return emptyList()
        return try {
            firestore.collection("users")
                .document(currentUid)
                .collection("membership_history")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
                .toObjects(MembershipPaymentHistory::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getActiveMembership(): Pair<String, String> {
        val currentUid = uid ?: return Pair("Sin membresía activa", "---")
        return try {
            val doc = firestore.collection("users").document(currentUid).get().await()
            val planName = doc.getString("activePlanName") ?: "Sin membresía activa"
            val expiry = doc.getString("activePlanExpiry") ?: "---"
            Pair(planName, expiry)
        } catch (e: Exception) {
            Pair("Sin membresía activa", "---")
        }
    }
}