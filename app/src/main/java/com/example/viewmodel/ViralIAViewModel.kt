package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SessionStore
import com.example.data.SupabaseClient
import com.example.data.SupabaseNotConfiguredException
import com.example.data.ViralAiRepository
import com.example.model.BusinessProfile
import com.example.model.ContentType
import com.example.model.CreationItem
import com.example.model.PlatformOption
import com.example.model.SubscriptionPlan
import com.example.model.SupabaseSession
import com.example.model.ToneOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "ViralIAViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String, val savedToCloud: Boolean) : AiUiState
    data class Error(val message: String) : AiUiState
}

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val message: String) : AuthUiState
}

data class ViralIAUiState(
    val isSupabaseConfigured: Boolean = false,
    val session: SupabaseSession? = null,
    val hasSeenLanding: Boolean = false,
    val authState: AuthUiState = AuthUiState.Idle,
    val businessProfile: BusinessProfile = BusinessProfile(),
    val isSavingBusiness: Boolean = false,
    val businessFeedback: String? = null,
    val creations: List<CreationItem> = emptyList(),
    val isLoadingCreations: Boolean = false,
    val currentPlan: SubscriptionPlan = SubscriptionPlan.FREE,
    val creationsUsed: Int = 0,
    val aiState: AiUiState = AiUiState.Idle,
    val selectedContentType: ContentType = ContentType.POST,
    val selectedTone: ToneOption = ToneOption.DOMINICANO,
    val selectedPlatform: PlatformOption = PlatformOption.INSTAGRAM,
    val studioBusinessName: String = "",
    val studioWhatYouSell: String = "",
    val studioTargetAudience: String = "",
    val snackbarMessage: String? = null
)

class ViralIAViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = SessionStore(application.applicationContext)
    private val supabaseClient = SupabaseClient(sessionStore)
    private val aiRepository = ViralAiRepository()

    private val _uiState = MutableStateFlow(
        ViralIAUiState(isSupabaseConfigured = supabaseClient.isConfigured)
    )
    val uiState: StateFlow<ViralIAUiState> = _uiState.asStateFlow()

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            sessionStore.hasSeenLandingFlow.collect { seen ->
                _uiState.update { it.copy(hasSeenLanding = seen) }
            }
        }
        viewModelScope.launch {
            sessionStore.localPlanFlow.collect { (plan, used) ->
                _uiState.update { state ->
                    if (state.session == null) {
                        state.copy(currentPlan = plan, creationsUsed = used)
                    } else {
                        state
                    }
                }
            }
        }
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { session ->
                _uiState.update { it.copy(session = session) }
                if (session != null && supabaseClient.isConfigured) {
                    syncCloudData(session)
                }
            }
        }
    }

    fun markLandingSeen() {
        viewModelScope.launch {
            sessionStore.setHasSeenLanding(true)
        }
    }

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.length < 6) {
            _uiState.update {
                it.copy(authState = AuthUiState.Error("Ingresa un correo válido y contraseña de al menos 6 caracteres."))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authState = AuthUiState.Loading) }
            val result = supabaseClient.signIn(email, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update { it.copy(session = session, authState = AuthUiState.Idle) }
                    syncCloudData(session)
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(authState = AuthUiState.Error(error.message ?: "Error al iniciar sesión."))
                    }
                }
            )
        }
    }

    fun signUp(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.length < 6) {
            _uiState.update {
                it.copy(authState = AuthUiState.Error("Ingresa un correo válido y contraseña de al menos 6 caracteres."))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(authState = AuthUiState.Loading) }
            val result = supabaseClient.signUp(email, password)
            result.fold(
                onSuccess = { session ->
                    _uiState.update { it.copy(session = session, authState = AuthUiState.Idle) }
                    syncCloudData(session)
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(authState = AuthUiState.Error(error.message ?: "No se pudo crear tu cuenta."))
                    }
                }
            )
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authState = AuthUiState.Idle) }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            supabaseClient.signOut(_uiState.value.session)
            _uiState.update {
                it.copy(
                    session = null,
                    creations = emptyList(),
                    businessProfile = BusinessProfile(),
                    aiState = AiUiState.Idle,
                    snackbarMessage = "Sesión cerrada"
                )
            }
            onSignedOut()
        }
    }

    fun refreshCloudData() {
        val session = _uiState.value.session ?: return
        viewModelScope.launch {
            syncCloudData(session)
        }
    }

    private suspend fun syncCloudData(session: SupabaseSession) {
        _uiState.update { it.copy(isLoadingCreations = true) }

        supabaseClient.fetchBusiness(session).onSuccess { business ->
            if (business != null) {
                _uiState.update { state ->
                    state.copy(
                        businessProfile = business,
                        studioBusinessName = state.studioBusinessName.ifBlank { business.businessName },
                        studioWhatYouSell = state.studioWhatYouSell.ifBlank { business.whatYouSell },
                        studioTargetAudience = state.studioTargetAudience.ifBlank { business.targetAudience },
                        selectedTone = ToneOption.entries.firstOrNull {
                            it.label.equals(business.communicationStyle, ignoreCase = true)
                        } ?: state.selectedTone
                    )
                }
            }
        }

        supabaseClient.fetchCreations(session).onSuccess { list ->
            _uiState.update { it.copy(creations = list, isLoadingCreations = false) }
        }.onFailure {
            _uiState.update { it.copy(isLoadingCreations = false) }
        }

        supabaseClient.fetchSubscription(session).onSuccess { (plan, used) ->
            _uiState.update { it.copy(currentPlan = plan, creationsUsed = used) }
            sessionStore.savePlanUsage(plan.id, used)
        }
    }

    fun prepareStudioForType(type: ContentType) {
        _uiState.update { state ->
            state.copy(
                selectedContentType = type,
                studioBusinessName = state.studioBusinessName.ifBlank { state.businessProfile.businessName },
                studioWhatYouSell = state.studioWhatYouSell.ifBlank { state.businessProfile.whatYouSell },
                studioTargetAudience = state.studioTargetAudience.ifBlank { state.businessProfile.targetAudience }
            )
        }
    }

    fun updateStudioInputs(
        businessName: String? = null,
        whatYouSell: String? = null,
        targetAudience: String? = null,
        tone: ToneOption? = null,
        platform: PlatformOption? = null,
        contentType: ContentType? = null
    ) {
        _uiState.update { state ->
            state.copy(
                studioBusinessName = businessName ?: state.studioBusinessName,
                studioWhatYouSell = whatYouSell ?: state.studioWhatYouSell,
                studioTargetAudience = targetAudience ?: state.studioTargetAudience,
                selectedTone = tone ?: state.selectedTone,
                selectedPlatform = platform ?: state.selectedPlatform,
                selectedContentType = contentType ?: state.selectedContentType
            )
        }
    }

    fun generateContentWithAi() {
        val state = _uiState.value
        val businessName = state.studioBusinessName.trim()
        val whatYouSell = state.studioWhatYouSell.trim()
        val targetAudience = state.studioTargetAudience.trim()

        if (businessName.isBlank() || whatYouSell.isBlank() || targetAudience.isBlank()) {
            _uiState.update {
                it.copy(aiState = AiUiState.Error("Completa el nombre de tu negocio, qué vendes y a quién le vendes."))
            }
            return
        }

        if (state.creationsUsed >= state.currentPlan.monthlyLimit) {
            _uiState.update {
                it.copy(
                    aiState = AiUiState.Error(
                        "Alcanzaste el límite de ${state.currentPlan.limitLabel} de tu plan ${state.currentPlan.displayName}. Mejora tu suscripción para seguir creando."
                    )
                )
            }
            return
        }

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _uiState.update { it.copy(aiState = AiUiState.Loading) }
            try {
                var latestText = ""
                aiRepository.streamContent(
                    contentType = state.selectedContentType,
                    businessName = businessName,
                    whatYouSell = whatYouSell,
                    targetAudience = targetAudience,
                    tone = state.selectedTone,
                    platform = state.selectedPlatform,
                    city = state.businessProfile.city
                ).collect { partial ->
                    latestText = partial
                    _uiState.update { it.copy(aiState = AiUiState.Streaming(partial)) }
                }

                if (latestText.isBlank()) {
                    _uiState.update {
                        it.copy(aiState = AiUiState.Error("La IA no devolvió texto. Intenta nuevamente."))
                    }
                    return@launch
                }

                val newItem = CreationItem(
                    id = UUID.randomUUID().toString(),
                    userId = state.session?.userId,
                    contentType = state.selectedContentType,
                    businessName = businessName,
                    platform = state.selectedPlatform,
                    tone = state.selectedTone,
                    generatedText = latestText,
                    createdAt = currentIsoTimestamp()
                )

                var savedToCloud = false
                var persistedItem = newItem
                val activeSession = _uiState.value.session
                if (activeSession != null && supabaseClient.isConfigured) {
                    supabaseClient.insertCreation(activeSession, newItem).onSuccess { saved ->
                        persistedItem = saved
                        savedToCloud = true
                    }.onFailure { err ->
                        Log.w(TAG, "Creation generated but failed saving to Supabase", err)
                    }
                }

                val updatedCount = _uiState.value.creationsUsed + 1
                sessionStore.savePlanUsage(_uiState.value.currentPlan.id, updatedCount)
                if (activeSession != null && supabaseClient.isConfigured) {
                    supabaseClient.upsertSubscription(
                        activeSession,
                        _uiState.value.currentPlan,
                        updatedCount
                    )
                }

                _uiState.update { current ->
                    current.copy(
                        aiState = AiUiState.Success(latestText, savedToCloud),
                        creations = listOf(persistedItem) + current.creations,
                        creationsUsed = updatedCount
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _uiState.update {
                    it.copy(aiState = AiUiState.Error("Tiempo de espera agotado. Revisa tu conexión e intenta de nuevo."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _uiState.update {
                    it.copy(aiState = AiUiState.Error(e.localizedMessage ?: "Error generando contenido con IA."))
                }
            }
        }
    }

    fun saveBusinessProfile(
        businessName: String,
        whatYouSell: String,
        city: String,
        communicationStyle: String,
        targetAudience: String = _uiState.value.businessProfile.targetAudience
    ) {
        if (businessName.isBlank() || whatYouSell.isBlank()) {
            _uiState.update {
                it.copy(businessFeedback = "Escribe al menos el nombre del negocio y qué vendes.")
            }
            return
        }

        val updatedProfile = _uiState.value.businessProfile.copy(
            businessName = businessName.trim(),
            whatYouSell = whatYouSell.trim(),
            city = city.trim(),
            communicationStyle = communicationStyle.trim(),
            targetAudience = targetAudience.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingBusiness = true, businessFeedback = null) }
            val session = _uiState.value.session
            if (session != null && supabaseClient.isConfigured) {
                supabaseClient.saveBusiness(session, updatedProfile).fold(
                    onSuccess = { saved ->
                        _uiState.update { state ->
                            state.copy(
                                businessProfile = saved,
                                studioBusinessName = saved.businessName,
                                studioWhatYouSell = saved.whatYouSell,
                                isSavingBusiness = false,
                                businessFeedback = "Negocio guardado en Supabase"
                            )
                        }
                    },
                    onFailure = { error ->
                        val msg = if (error is SupabaseNotConfiguredException) {
                            error.message
                        } else {
                            "Error al guardar en Supabase: ${error.localizedMessage}"
                        }
                        _uiState.update {
                            it.copy(isSavingBusiness = false, businessFeedback = msg)
                        }
                    }
                )
            } else {
                val feedback = if (!supabaseClient.isConfigured) {
                    "Perfil aplicado en sesión actual. Configura Supabase en Secrets para guardarlo en la nube."
                } else {
                    "Inicia sesión con Supabase para guardar tu negocio en la nube."
                }
                _uiState.update {
                    it.copy(
                        businessProfile = updatedProfile,
                        studioBusinessName = updatedProfile.businessName,
                        studioWhatYouSell = updatedProfile.whatYouSell,
                        isSavingBusiness = false,
                        businessFeedback = feedback
                    )
                }
            }
        }
    }

    fun deleteCreation(creation: CreationItem) {
        viewModelScope.launch {
            val session = _uiState.value.session
            if (session != null && supabaseClient.isConfigured) {
                supabaseClient.deleteCreation(session, creation.id).onFailure { err ->
                    _uiState.update {
                        it.copy(snackbarMessage = "No se pudo borrar de Supabase: ${err.localizedMessage}")
                    }
                    return@launch
                }
            }
            _uiState.update { state ->
                state.copy(
                    creations = state.creations.filterNot { it.id == creation.id },
                    snackbarMessage = "Creación eliminada"
                )
            }
        }
    }

    fun selectSubscriptionPlan(plan: SubscriptionPlan) {
        viewModelScope.launch {
            val used = _uiState.value.creationsUsed
            sessionStore.savePlanUsage(plan.id, used)
            val session = _uiState.value.session
            if (session != null && supabaseClient.isConfigured) {
                supabaseClient.upsertSubscription(session, plan, used)
            }
            _uiState.update {
                it.copy(
                    currentPlan = plan,
                    snackbarMessage = "Plan ${plan.displayName} activado"
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun clearBusinessFeedback() {
        _uiState.update { it.copy(businessFeedback = null) }
    }

    private fun currentIsoTimestamp(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        return formatter.format(Date())
    }
}
