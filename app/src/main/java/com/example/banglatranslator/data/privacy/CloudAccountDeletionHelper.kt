package com.example.banglatranslator.data.privacy

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Deletes the signed-in owner's cloud-synced records across all owner-scoped
 * Firestore subcollections in bounded batches (matching `firestore.rules`).
 * Never fakes success when signed out, offline, or unauthorized.
 */
object CloudAccountDeletionHelper {

    val ownerSubcollections: List<String> = listOf(
        "tutor_profile",
        "tutor_personas",
        "tutor_messages",
        "tutor_errors",
        "tutor_teaching_experience",
        "communication_summary"
    )

    suspend fun deleteSignedInOwnerCloudData(): Result<Int> {
        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Sign in with Google to delete cloud records."))
        }
        return runCatching {
            val db = FirebaseFirestore.getInstance()
            var totalDeleted = 0
            for (subcollection in ownerSubcollections) {
                while (true) {
                    val snapshot = db.collection("users")
                        .document(uid)
                        .collection(subcollection)
                        .limit(400)
                        .get()
                        .await()
                    if (snapshot.isEmpty) break
                    val batch = db.batch()
                    for (doc in snapshot.documents) {
                        batch.delete(doc.reference)
                    }
                    batch.commit().await()
                    totalDeleted += snapshot.documents.size
                    if (snapshot.documents.size < 400) break
                }
            }
            totalDeleted
        }
    }
}
