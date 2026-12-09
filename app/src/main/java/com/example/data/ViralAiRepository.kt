package com.example.data

import android.util.Log
import com.example.model.ContentType
import com.example.model.PlatformOption
import com.example.model.ToneOption
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "ViralAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ViralAiRepository {

    private val systemPrompt = content {
        text(
            """
            Eres ViralIA, el copiloto de marketing digital para emprendedores de República Dominicana y Latinoamérica.
            Reglas obligatorias de redacción:
            1. Escribe siempre en español natural, humano, cercano y persuasivo de República Dominicana y Latinoamérica. Nunca suenes robótico, corporativo acartonado ni traducido del inglés.
            2. Usa frases cortas, ritmo ágil para lectura en celular, emojis estratégicos (sin saturar) y llamados a la acción claros.
            3. Respeta exactamente el tono elegido por el usuario. Si el tono es "Dominicano", usa sabor dominicano auténtico y cálido que conecte con el público local sin caer en caricatura.
            4. Entrega el contenido listo para copiar y publicar, bien estructurado y sin introducciones innecesarias tipo "Claro, aquí tienes...".
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun buildPrompt(
        contentType: ContentType,
        businessName: String,
        whatYouSell: String,
        targetAudience: String,
        tone: ToneOption,
        platform: PlatformOption,
        city: String
    ): String {
        val locationHint = if (city.isNotBlank()) "Ubicación del negocio: $city." else ""
        return """
            Formato solicitado: ${contentType.title}
            Objetivo del formato: ${contentType.promptInstruction}

            Datos del emprendimiento:
            - Nombre del negocio: $businessName
            - Qué vende: $whatYouSell
            - A quién le vende (público objetivo): $targetAudience
            - Plataforma: ${platform.label}
            - Tono deseado: ${tone.label} (${tone.styleHint})
            $locationHint

            Genera ahora el contenido completo optimizado para ${platform.label}.
        """.trimIndent()
    }

    fun streamContent(
        contentType: ContentType,
        businessName: String,
        whatYouSell: String,
        targetAudience: String,
        tone: ToneOption,
        platform: PlatformOption,
        city: String
    ): Flow<String> = flow {
        val prompt = buildPrompt(
            contentType = contentType,
            businessName = businessName,
            whatYouSell = whatYouSell,
            targetAudience = targetAudience,
            tone = tone,
            platform = platform,
            city = city
        )

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("La IA devolvió una respuesta vacía. Intenta de nuevo.")
            }
        }
    }
}
