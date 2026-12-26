package com.example.banglatranslator.data.billing

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

enum class EntitlementTier(
    val wireValue: String,
    val label: String
) {
    FREE("FREE", "Free"),
    PLUS("PLUS", "Bhasha Plus"),
    INSTITUTIONAL("INSTITUTIONAL", "Institutional");

    companion object {
        fun fromWireValue(raw: String?): EntitlementTier =
            entries.firstOrNull { it.wireValue.equals(raw?.trim(), ignoreCase = true) } ?: FREE
    }
}

data class EntitlementState(
    val tier: EntitlementTier = EntitlementTier.FREE,
    val verifiedFromServer: Boolean = false
)

/**
 * Strictly read-only client reader for server-managed `entitlements/{uid}`.
 * Clients never write entitlement tiers; defaults safely to [EntitlementTier.FREE]
 * when signed out, offline, or unverified.
 */
object EntitlementRepository {

    private val _state = MutableStateFlow(EntitlementState())
    val state: StateFlow<EntitlementState> = _state.asStateFlow()

    suspend fun refreshFromServer(): EntitlementState {
        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            val fallback = EntitlementState(tier = EntitlementTier.FREE, verifiedFromServer = false)
            _state.value = fallback
            return fallback
        }
        return runCatching {
            val doc = FirebaseFirestore.getInstance()
                .collection("entitlements")
                .document(uid)
                .get()
                .await()
            val tier = if (doc.exists()) EntitlementTier.fromWireValue(doc.getString("tier")) else EntitlementTier.FREE
            val next = EntitlementState(tier = tier, verifiedFromServer = doc.exists())
            _state.value = next
            next
        }.getOrElse {
            val fallback = EntitlementState(tier = EntitlementTier.FREE, verifiedFromServer = false)
            _state.value = fallback
            fallback
        }
    }

    internal fun setStateForTest(next: EntitlementState) {
        _state.value = next
    }
}
