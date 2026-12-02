package com.example.gymud.data.repository

import com.example.gymud.data.model.Routine
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class RoutineRepository {
    private val firestore = FirebaseFirestore.getInstance()

    // Listen to routines assigned to a user in real time
    fun getRoutinesForUserStream(userId: String): Flow<List<Routine>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("routines")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val routines = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Routine::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                trySend(routines)
            }

        awaitClose { listener.remove() }
    }

    // Save or assign a routine
    suspend fun saveRoutine(routine: Routine): Result<Unit> {
        return try {
            val docRef = if (routine.id.isBlank()) {
                firestore.collection("routines").document()
            } else {
                firestore.collection("routines").document(routine.id)
            }

            val routineToSave = routine.copy(id = docRef.id)
            docRef.set(routineToSave).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Delete a routine
    suspend fun deleteRoutine(routineId: String): Result<Unit> {
        return try {
            firestore.collection("routines").document(routineId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
