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
    private val http = OkHttpClient()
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
                        error("Clave de DeepSeek inválida (401). Verifica tu clave sk-... en Ajustes o toca 'APP OFICIAL'.")
                    }
                    if (!resp.isSuccessful) {
                        error("DeepSeek HTTP ${resp.code}: ${raw.take(240)}")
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
                    "gemini-3.8-flash",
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
                        lastError = if (code == 401 || code == 403) {
                            "Clave de Gemini inválida ($code). Pega una clave válida de AI Studio o DeepSeek (sk-...) en Ajustes, o toca 'APP OFICIAL'."
                        } else {
                            "Gemini HTTP $code ($candidateModel): ${raw.take(200)}"
                        }
                        if (code !in listOf(404, 429, 500, 503)) break
                    }
                }
                answer ?: error(lastError ?: "Error desconocido de Gemini")
            }
        }
    }
}
