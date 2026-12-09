package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.example.model.BusinessProfile
import com.example.model.ContentType
import com.example.model.CreationItem
import com.example.model.PlatformOption
import com.example.model.SubscriptionPlan
import com.example.model.SupabaseSession
import com.example.model.ToneOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "SupabaseClient"
private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

class SupabaseNotConfiguredException : Exception(
    "Configura SUPABASE_URL y SUPABASE_ANON_KEY en el panel Secrets de AI Studio para activar la nube."
)

class SupabaseAuthException(message: String) : Exception(message)

class SupabaseClient(
    private val sessionStore: SessionStore
) {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private val baseUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().trimEnd('/')

    private val anonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") &&
            !baseUrl.contains("YOUR_SUPABASE_URL", ignoreCase = true) &&
            anonKey.isNotBlank() &&
            !anonKey.contains("YOUR_SUPABASE_ANON_KEY", ignoreCase = true)

    suspend fun signUp(email: String, password: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
        try {
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/signup")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        SupabaseAuthException(parseSupabaseError(bodyStr, "No se pudo crear la cuenta."))
                    )
                }
                val json = JSONObject(bodyStr)
                val accessToken = json.optString("access_token")
                if (accessToken.isBlank()) {
                    // Email confirmation enabled on project
                    return@withContext Result.failure(
                        SupabaseAuthException("Revisa tu correo para confirmar tu cuenta y luego inicia sesión.")
                    )
                }
                val userObj = json.optJSONObject("user")
                val session = SupabaseSession(
                    accessToken = accessToken,
                    refreshToken = json.optString("refresh_token"),
                    userId = userObj?.optString("id").orEmpty(),
                    email = userObj?.optString("email").orEmpty().ifBlank { email.trim() }
                )
                sessionStore.saveSession(session)
                Result.success(session)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Supabase signUp error", e)
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<SupabaseSession> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
        try {
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=password")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        SupabaseAuthException(parseSupabaseError(bodyStr, "Correo o contraseña incorrectos."))
                    )
                }
                val json = JSONObject(bodyStr)
                val userObj = json.optJSONObject("user")
                val session = SupabaseSession(
                    accessToken = json.getString("access_token"),
                    refreshToken = json.optString("refresh_token"),
                    userId = userObj?.optString("id").orEmpty(),
                    email = userObj?.optString("email").orEmpty().ifBlank { email.trim() }
                )
                sessionStore.saveSession(session)
                Result.success(session)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Supabase signIn error", e)
            Result.failure(e)
        }
    }

    suspend fun signOut(session: SupabaseSession?) = withContext(Dispatchers.IO) {
        if (isConfigured && session != null) {
            try {
                val request = Request.Builder()
                    .url("$baseUrl/auth/v1/logout")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer ${session.accessToken}")
                    .post("{}".toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                httpClient.newCall(request).execute().close()
            } catch (e: Exception) {
                Log.w(TAG, "Logout request failed cleanly", e)
            }
        }
        sessionStore.clearSession()
    }

    private suspend fun refreshSession(session: SupabaseSession): SupabaseSession? = withContext(Dispatchers.IO) {
        if (!isConfigured || session.refreshToken.isBlank()) return@withContext null
        try {
            val payload = JSONObject().apply {
                put("refresh_token", session.refreshToken)
            }
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val json = JSONObject(response.body?.string().orEmpty())
                val userObj = json.optJSONObject("user")
                val refreshed = SupabaseSession(
                    accessToken = json.getString("access_token"),
                    refreshToken = json.optString("refresh_token").ifBlank { session.refreshToken },
                    userId = userObj?.optString("id").orEmpty().ifBlank { session.userId },
                    email = userObj?.optString("email").orEmpty().ifBlank { session.email }
                )
                sessionStore.saveSession(refreshed)
                refreshed
            }
        } catch (e: Exception) {
            Log.w(TAG, "Token refresh failed", e)
            null
        }
    }

    private suspend fun executeAuthenticated(
        session: SupabaseSession,
        buildRequest: (activeToken: String) -> Request
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        httpClient.newCall(buildRequest(session.accessToken)).execute().use { firstResp ->
            val firstBody = firstResp.body?.string().orEmpty()
            if (firstResp.code == 401) {
                val refreshed = refreshSession(session)
                if (refreshed != null) {
                    httpClient.newCall(buildRequest(refreshed.accessToken)).execute().use { retryResp ->
                        return@withContext retryResp.code to retryResp.body?.string().orEmpty()
                    }
                }
            }
            firstResp.code to firstBody
        }
    }

    suspend fun fetchBusiness(session: SupabaseSession): Result<BusinessProfile?> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
        try {
            val encodedId = URLEncoder.encode(session.userId, "UTF-8")
            val (code, body) = executeAuthenticated(session) { token ->
                Request.Builder()
                    .url("$baseUrl/rest/v1/businesses?user_id=eq.$encodedId&limit=1")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer $token")
                    .get()
                    .build()
            }
            if (code !in 200..299) {
                return@withContext Result.failure(Exception(parseSupabaseError(body, "Error cargando negocio ($code)")))
            }
            val arr = JSONArray(body)
            if (arr.length() == 0) return@withContext Result.success(null)
            val obj = arr.getJSONObject(0)
            Result.success(
                BusinessProfile(
                    id = obj.optString("id").takeIf { it.isNotBlank() },
                    userId = obj.optString("user_id"),
                    businessName = obj.optString("business_name"),
                    whatYouSell = obj.optString("what_you_sell"),
                    targetAudience = obj.optString("target_audience"),
                    city = obj.optString("city"),
                    communicationStyle = obj.optString("communication_style").ifBlank { ToneOption.DOMINICANO.label }
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "fetchBusiness failed", e)
            Result.failure(e)
        }
    }

    suspend fun saveBusiness(session: SupabaseSession, profile: BusinessProfile): Result<BusinessProfile> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
            try {
                val payload = JSONObject().apply {
                    put("user_id", session.userId)
                    put("business_name", profile.businessName.trim())
                    put("what_you_sell", profile.whatYouSell.trim())
                    put("target_audience", profile.targetAudience.trim())
                    put("city", profile.city.trim())
                    put("communication_style", profile.communicationStyle.trim())
                }
                val isUpdate = !profile.id.isNullOrBlank()
                val url = if (isUpdate) {
                    val enc = URLEncoder.encode(profile.id, "UTF-8")
                    "$baseUrl/rest/v1/businesses?id=eq.$enc"
                } else {
                    "$baseUrl/rest/v1/businesses"
                }
                val (code, body) = executeAuthenticated(session) { token ->
                    val builder = Request.Builder()
                        .url(url)
                        .addHeader("apikey", anonKey)
                        .addHeader("Authorization", "Bearer $token")
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Prefer", "return=representation")
                    val reqBody = payload.toString().toRequestBody(JSON_MEDIA_TYPE)
                    if (isUpdate) builder.patch(reqBody).build() else builder.post(reqBody).build()
                }
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        Exception(parseSupabaseError(body, "No se pudo guardar tu negocio ($code)"))
                    )
                }
                val arr = JSONArray(body)
                val savedId = if (arr.length() > 0) arr.getJSONObject(0).optString("id") else profile.id
                Result.success(profile.copy(id = savedId, userId = session.userId))
            } catch (e: Exception) {
                Log.e(TAG, "saveBusiness failed", e)
                Result.failure(e)
            }
        }

    suspend fun fetchCreations(session: SupabaseSession): Result<List<CreationItem>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
            try {
                val encodedId = URLEncoder.encode(session.userId, "UTF-8")
                val (code, body) = executeAuthenticated(session) { token ->
                    Request.Builder()
                        .url("$baseUrl/rest/v1/creations?user_id=eq.$encodedId&order=created_at.desc")
                        .addHeader("apikey", anonKey)
                        .addHeader("Authorization", "Bearer $token")
                        .get()
                        .build()
                }
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        Exception(parseSupabaseError(body, "Error cargando creaciones ($code)"))
                    )
                }
                val arr = JSONArray(body)
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            CreationItem(
                                id = obj.optString("id"),
                                userId = obj.optString("user_id"),
                                contentType = ContentType.fromId(obj.optString("content_type")),
                                businessName = obj.optString("business_name"),
                                platform = PlatformOption.entries.firstOrNull {
                                    it.label.equals(obj.optString("platform"), ignoreCase = true)
                                } ?: PlatformOption.INSTAGRAM,
                                tone = ToneOption.entries.firstOrNull {
                                    it.label.equals(obj.optString("tone"), ignoreCase = true)
                                } ?: ToneOption.DOMINICANO,
                                generatedText = obj.optString("generated_text"),
                                createdAt = obj.optString("created_at")
                            )
                        )
                    }
                }
                Result.success(list)
            } catch (e: Exception) {
                Log.e(TAG, "fetchCreations failed", e)
                Result.failure(e)
            }
        }

    suspend fun insertCreation(session: SupabaseSession, item: CreationItem): Result<CreationItem> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
            try {
                val payload = JSONObject().apply {
                    put("user_id", session.userId)
                    put("content_type", item.contentType.id)
                    put("business_name", item.businessName)
                    put("platform", item.platform.label)
                    put("tone", item.tone.label)
                    put("generated_text", item.generatedText)
                }
                val (code, body) = executeAuthenticated(session) { token ->
                    Request.Builder()
                        .url("$baseUrl/rest/v1/creations")
                        .addHeader("apikey", anonKey)
                        .addHeader("Authorization", "Bearer $token")
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Prefer", "return=representation")
                        .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                        .build()
                }
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        Exception(parseSupabaseError(body, "Error guardando creación ($code)"))
                    )
                }
                val arr = JSONArray(body)
                if (arr.length() > 0) {
                    val saved = arr.getJSONObject(0)
                    Result.success(
                        item.copy(
                            id = saved.optString("id").ifBlank { item.id },
                            userId = session.userId,
                            createdAt = saved.optString("created_at").ifBlank { item.createdAt }
                        )
                    )
                } else {
                    Result.success(item)
                }
            } catch (e: Exception) {
                Log.e(TAG, "insertCreation failed", e)
                Result.failure(e)
            }
        }

    suspend fun deleteCreation(session: SupabaseSession, creationId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
            try {
                val encId = URLEncoder.encode(creationId, "UTF-8")
                val encUser = URLEncoder.encode(session.userId, "UTF-8")
                val (code, body) = executeAuthenticated(session) { token ->
                    Request.Builder()
                        .url("$baseUrl/rest/v1/creations?id=eq.$encId&user_id=eq.$encUser")
                        .addHeader("apikey", anonKey)
                        .addHeader("Authorization", "Bearer $token")
                        .delete()
                        .build()
                }
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        Exception(parseSupabaseError(body, "No se pudo borrar ($code)"))
                    )
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "deleteCreation failed", e)
                Result.failure(e)
            }
        }

    suspend fun fetchSubscription(session: SupabaseSession): Result<Pair<SubscriptionPlan, Int>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
            try {
                val encUser = URLEncoder.encode(session.userId, "UTF-8")
                val (code, body) = executeAuthenticated(session) { token ->
                    Request.Builder()
                        .url("$baseUrl/rest/v1/user_subscriptions?user_id=eq.$encUser&limit=1")
                        .addHeader("apikey", anonKey)
                        .addHeader("Authorization", "Bearer $token")
                        .get()
                        .build()
                }
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        Exception(parseSupabaseError(body, "Error leyendo suscripción ($code)"))
                    )
                }
                val arr = JSONArray(body)
                if (arr.length() == 0) {
                    return@withContext Result.success(SubscriptionPlan.FREE to 0)
                }
                val obj = arr.getJSONObject(0)
                val plan = SubscriptionPlan.fromId(obj.optString("plan_id"))
                val used = obj.optInt("creations_used", 0)
                Result.success(plan to used)
            } catch (e: Exception) {
                Log.e(TAG, "fetchSubscription failed", e)
                Result.failure(e)
            }
        }

    suspend fun upsertSubscription(
        session: SupabaseSession,
        plan: SubscriptionPlan,
        creationsUsed: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(SupabaseNotConfiguredException())
        try {
            val payload = JSONObject().apply {
                put("user_id", session.userId)
                put("plan_id", plan.id)
                put("creations_used", creationsUsed)
            }
            val (code, body) = executeAuthenticated(session) { token ->
                Request.Builder()
                    .url("$baseUrl/rest/v1/user_subscriptions?on_conflict=user_id")
                    .addHeader("apikey", anonKey)
                    .addHeader("Authorization", "Bearer $token")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "resolution=merge-duplicates,return=representation")
                    .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()
            }
            if (code !in 200..299) {
                return@withContext Result.failure(
                    Exception(parseSupabaseError(body, "Error actualizando plan ($code)"))
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "upsertSubscription failed", e)
            Result.failure(e)
        }
    }

    private fun parseSupabaseError(rawBody: String, fallback: String): String {
        return try {
            val json = JSONObject(rawBody)
            json.optString("error_description").takeIf { it.isNotBlank() }
                ?: json.optString("msg").takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
