
package com.example.gymud.data.repository

import com.example.gymud.data.model.Finances
import com.example.gymud.data.model.Inventory
import com.example.gymud.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AdminRepository {

    private val firestore = FirebaseFirestore.getInstance()

    // Listen to all registered users in real time
    fun getUsersStream(): Flow<List<User>> = callbackFlow {
        val listener = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val users = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(
                        uid = doc.id
                    )
                } ?: emptyList()

                trySend(users)
            }

        awaitClose {
            listener.remove()
        }
    }

    // Update a user's role
    suspend fun updateUserRole(uid: String, newRole: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .update(
                    mapOf(
                        "role" to newRole,
                        "trainerId" to null
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Assign a trainer to a client
    suspend fun assignTrainer(
        userId: String,
        trainerId: String?
    ): Result<Unit> {
        return try {
            val userRef = firestore.collection("users").document(userId)

            if (trainerId != null) {
                val trainerDocument = firestore.collection("users")
                    .document(trainerId)
                    .get()
                    .await()

                if (!trainerDocument.exists() ||
                    trainerDocument.getString("role") != "TRAINER"
                ) {
                    return Result.failure(
                        Exception("El usuario seleccionado no es un entrenador válido")
                    )
                }
            }

            userRef.update("trainerId", trainerId).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Activate or deactivate membership
    suspend fun toggleUserMembership(
        uid: String,
        isActive: Boolean
    ): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .update(
                    mapOf(
                        "membershipActive" to isActive,
                        "isMembershipActive" to isActive
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Listen to inventory in real time
    fun getInventoryStream(): Flow<List<Inventory>> = callbackFlow {
        val listener = firestore.collection("inventory")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Inventory::class.java)?.copy(
                        id = doc.id
                    )
                } ?: emptyList()

                trySend(items)
            }

        awaitClose {
            listener.remove()
        }
    }

    // Add a new inventory item
    suspend fun addInventoryItem(
        name: String,
        category: String
    ): Result<Unit> {
        return try {
            val docRef = firestore.collection("inventory").document()

            val newItem = Inventory(
                id = docRef.id,
                name = name,
                category = category,
                isDamaged = false,
                reportDetail = ""
            )

            docRef.set(newItem).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Update equipment condition and report details
    suspend fun reportInventoryDamage(
        itemId: String,
        isDamaged: Boolean,
        reportDetail: String = ""
    ): Result<Unit> {
        return try {
            firestore.collection("inventory").document(itemId)
                .set(
                    mapOf(
                        "isDamaged" to isDamaged,
                        "reportDetail" to reportDetail
                    ),
                    SetOptions.merge()
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleInventoryStatus(
        itemId: String,
        isDamaged: Boolean
    ): Result<Unit> {
        return reportInventoryDamage(itemId, isDamaged, "")
    }

    // Listen to gym finances in real time
    fun getFinancesStream(): Flow<List<Finances>> = callbackFlow {
        val listener = firestore.collection("finances")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Finances::class.java)?.copy(
                        id = doc.id
                    )
                } ?: emptyList()

                trySend(items)
            }

        awaitClose {
            listener.remove()
        }
    }
}
