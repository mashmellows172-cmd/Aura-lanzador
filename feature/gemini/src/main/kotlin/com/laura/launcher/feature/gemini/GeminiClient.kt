package com.laura.launcher.feature.gemini

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class GeminiRequest(val contents: List<GeminiContent>)

@Serializable
private data class GeminiContent(val parts: List<GeminiPart>)

@Serializable
private data class GeminiPart(val text: String)

@Serializable
private data class GeminiResponse(val candidates: List<GeminiCandidate> = emptyList())

@Serializable
private data class GeminiCandidate(val content: GeminiContent? = null)

@Serializable
private data class DeepSeekRequest(
    val model: String,
    val messages: List<DeepSeekMessage>,
)

@Serializable
private data class DeepSeekMessage(
    val role: String,
    val content: String,
)

@Serializable
private data class DeepSeekResponse(
    val choices: List<DeepSeekChoice> = emptyList(),
)

@Serializable
private data class DeepSeekChoice(
    val message: DeepSeekMessage? = null,
)

@Singleton
class GeminiClient @Inject constructor() {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ask(
        apiKey: String,
        model: String,
        prompt: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = apiKey.trim()
            val useDeepSeek = cleanKey.startsWith("sk-")
            if (useDeepSeek) {
                val dsModel = if (model.startsWith("deepseek", ignoreCase = true)) model else "deepseek-chat"
                val payload = DeepSeekRequest(
                    model = dsModel,
                    messages = listOf(DeepSeekMessage(role = "user", content = prompt)),
                )
                val body = json.encodeToString(payload)
                    .toRequestBody("application/json; charset=utf-8".toMediaType())
                val req = Request.Builder()
                    .url("https://api.deepseek.com/chat/completions")
                    .header("Authorization", "Bearer $cleanKey")
                    .post(body)
                    .build()
                http.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (resp.code == 401) {
                        error("Clave de DeepSeek inválida. Verifica tu clave sk-... en Ajustes o toca 'APP OFICIAL'.")
                    }
                    if (!resp.isSuccessful) {
                        error(
                            when (resp.code) {
                                402 -> "Sin saldo disponible en tu cuenta de DeepSeek. Revisa tu crédito o toca 'APP OFICIAL'."
                                429 -> "Límite de solicitudes de DeepSeek alcanzado. Intenta de nuevo en unos segundos."
                                in 500..599 -> "El servicio de DeepSeek no está disponible temporalmente. Intenta más tarde."
                                else -> "No se pudo obtener respuesta de DeepSeek (código ${resp.code})."
                            },
                        )
                    }
                    val parsed = json.decodeFromString<DeepSeekResponse>(raw)
                    parsed.choices.firstOrNull()?.message?.content?.ifBlank { null } ?: "Sin respuesta."
                }
            } else {
                val payload = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))),
                )
                val bodyJson = json.encodeToString(payload)
                val primary = if (model.startsWith("gemini", ignoreCase = true)) model else "gemini-2.5-flash"
                val candidates = listOf(
                    primary,
                    "gemini-2.5-flash",
                    "gemini-2.5-flash-lite",
                    "gemini-2.0-flash",
                ).distinct()

                var lastError: String? = null
                var answer: String? = null
                for (candidateModel in candidates) {
                    val url = "https://generativelanguage.googleapis.com/v1beta/models/$candidateModel:generateContent?key=$cleanKey"
                    val body = bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType())
                    val req = Request.Builder().url(url).post(body).build()
                    val (code, raw) = http.newCall(req).execute().use { resp ->
                        resp.code to resp.body?.string().orEmpty()
                    }
                    if (code in 200..299) {
                        val parsed = json.decodeFromString<GeminiResponse>(raw)
                        answer = parsed.candidates.firstOrNull()?.content?.parts?.joinToString("\n") { it.text }
                            ?.ifBlank { null }
                            ?: "Sin respuesta."
                        break
                    } else {
                        lastError = when (code) {
                            401, 403 -> "Clave de Gemini inválida. Pega una clave válida de AI Studio o DeepSeek (sk-...) en Ajustes, o toca 'APP OFICIAL'."
                            404 -> "El modelo de Gemini seleccionado no está disponible. Prueba otro en Ajustes."
                            429 -> "Límite de uso de Gemini alcanzado. Intenta de nuevo en unos momentos."
                            in 500..599 -> "El servicio de Gemini no está disponible temporalmente. Intenta más tarde."
                            else -> "No se pudo obtener respuesta de Gemini (código $code)."
                        }
                        if (code !in listOf(404, 429, 500, 503)) break
                    }
                }
                answer ?: error(lastError ?: "No se pudo conectar con Gemini.")
            }
        }
    }
}
