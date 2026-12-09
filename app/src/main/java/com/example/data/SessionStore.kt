package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SubscriptionPlan
import com.example.model.SupabaseSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.viralDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "viralia_session_store"
)

class SessionStore(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("supabase_access_token")
        val REFRESH_TOKEN = stringPreferencesKey("supabase_refresh_token")
        val USER_ID = stringPreferencesKey("supabase_user_id")
        val USER_EMAIL = stringPreferencesKey("supabase_user_email")
        val HAS_SEEN_LANDING = booleanPreferencesKey("has_seen_landing")
        val PLAN_ID = stringPreferencesKey("subscription_plan_id")
        val CREATIONS_USED = intPreferencesKey("creations_used_count")
    }

    val sessionFlow: Flow<SupabaseSession?> = context.viralDataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN]
        val refresh = prefs[Keys.REFRESH_TOKEN]
        val userId = prefs[Keys.USER_ID]
        val email = prefs[Keys.USER_EMAIL]
        if (!token.isNullOrBlank() && !userId.isNullOrBlank()) {
            SupabaseSession(
                accessToken = token,
                refreshToken = refresh.orEmpty(),
                userId = userId,
                email = email.orEmpty()
            )
        } else {
            null
        }
    }

    val hasSeenLandingFlow: Flow<Boolean> = context.viralDataStore.data.map { prefs ->
        prefs[Keys.HAS_SEEN_LANDING] ?: false
    }

    val localPlanFlow: Flow<Pair<SubscriptionPlan, Int>> = context.viralDataStore.data.map { prefs ->
        val plan = SubscriptionPlan.fromId(prefs[Keys.PLAN_ID])
        val used = prefs[Keys.CREATIONS_USED] ?: 0
        plan to used
    }

    suspend fun saveSession(session: SupabaseSession) {
        context.viralDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = session.accessToken
            prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.USER_EMAIL] = session.email
            prefs[Keys.HAS_SEEN_LANDING] = true
        }
    }

    suspend fun clearSession() {
        context.viralDataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_EMAIL)
        }
    }

    suspend fun setHasSeenLanding(seen: Boolean) {
        context.viralDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_LANDING] = seen
        }
    }

    suspend fun savePlanUsage(planId: String, used: Int) {
        context.viralDataStore.edit { prefs ->
            prefs[Keys.PLAN_ID] = planId
            prefs[Keys.CREATIONS_USED] = used
        }
    }

    suspend fun getSession(): SupabaseSession? = sessionFlow.first()
}
