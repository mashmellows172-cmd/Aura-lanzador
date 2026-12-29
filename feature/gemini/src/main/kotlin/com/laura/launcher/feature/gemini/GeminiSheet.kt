package com.laura.launcher.feature.gemini

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.designsystem.components.DotMatrixSparkle
import com.laura.launcher.core.designsystem.components.DotMatrixText
import com.laura.launcher.core.designsystem.theme.LocalNothingPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class ChatMessage(val isUser: Boolean, val text: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeminiChatScreen(
    hasApiKey: Boolean,
    apiKeyProvider: () -> String?,
    model: String,
    startWithVoice: Boolean,
    initialPrompt: String? = null,
    notificationSummaryProvider: () -> String,
    geminiClient: GeminiClient,
    onSaveApiKey: (String) -> Unit,
    onOpenOfficialGemini: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalNothingPalette.current
    val scope = rememberCoroutineScope()
    val isDeepSeek = model.startsWith("deepseek", ignoreCase = true)
    val providerName = if (isDeepSeek) "DeepSeek" else "Gemini"
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var keyDraft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    fun friendlyError(error: Throwable): String = when (error) {
        is SocketTimeoutException -> "Tiempo de espera agotado al conectar con $providerName. Intenta de nuevo."
        is UnknownHostException -> "Sin conexión a internet. Verifica tu red e inténtalo de nuevo."
        is IOException -> "Error de red al conectar con $providerName. Intenta de nuevo."
        else -> {
            val msg = error.message?.trim().orEmpty()
            if (msg.isBlank() || msg.contains("{") || msg.contains("HTTP ", ignoreCase = true)) {
                "No se pudo conectar con $providerName. Intenta de nuevo o toca 'APP OFICIAL'."
            } else {
                msg
            }
        }
    }

    fun send(textToSend: String) {
        val clean = textToSend.trim()
        if (clean.isEmpty() || loading) return
        val key = apiKeyProvider()
        if (key.isNullOrBlank()) {
            messages.add(ChatMessage(false, "Pega tu clave de API de Gemini o DeepSeek (sk-...) abajo para responder aquí directo, o toca 'APP OFICIAL'."))
            return
        }
        messages.add(ChatMessage(true, clean))
        input = ""
        loading = true
        scope.launch {
            val wantsNotifications = clean.contains("notificacion", ignoreCase = true) ||
                clean.contains("notificación", ignoreCase = true)
            val finalPrompt = if (wantsNotifications) {
                "Responde en español, breve y directo.\n\n$clean\n\nNotificaciones actuales:\n${notificationSummaryProvider()}"
            } else {
                "Responde en español, breve y directo.\n\n$clean"
            }
            val res = geminiClient.ask(key, model, finalPrompt)
            loading = false
            messages.add(
                ChatMessage(
                    isUser = false,
                    text = res.getOrElse { friendlyError(it) },
                ),
            )
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                send(spoken)
            }
        }
    }

    LaunchedEffect(startWithVoice, initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            send(initialPrompt)
        } else if (startWithVoice) {
            delay(150)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
            }
            runCatching { voiceLauncher.launch(intent) }
        }
    }

    // Bottom sheet overlay with scrim (matching NIAGARA PURE)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.scrim)
            .clickable(onClick = onBack),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .clickable(enabled = false) {}
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            // Drag handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.textTertiary),
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DotMatrixSparkle()
                    DotMatrixText(
                        text = if (isDeepSeek) "DEEPSEEK" else "GEMINI",
                        dotSize = 2.2.dp,
                        dotGap = 1.1.dp,
                        charGap = 3.5.dp,
                    )
                    Text(
                        text = "· DIRECTO",
                        color = palette.textSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "APP OFICIAL",
                        color = palette.textSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.surfaceElevated)
                            .clickable { onOpenOfficialGemini() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Text(
                        text = "ESC",
                        color = palette.textPrimary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.surfaceElevated)
                            .clickable { onBack() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!hasApiKey) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceElevated)
                        .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        text = if (isDeepSeek) "CONEXIÓN DIRECTA DE DEEPSEEK" else "CONEXIÓN DIRECTA DE GEMINI",
                        color = palette.accentRed,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isDeepSeek) {
                            "Pega tu clave de DeepSeek (sk-...) aquí para conversar al instante, o abre la app oficial."
                        } else {
                            "Pega tu clave de Google AI Studio aquí para conversar al instante, o abre la app oficial."
                        },
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.background)
                                .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            if (keyDraft.isEmpty()) {
                                Text(
                                    text = if (isDeepSeek) "sk-..." else "AIza...",
                                    color = palette.textSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                )
                            }
                            BasicTextField(
                                value = keyDraft,
                                onValueChange = { keyDraft = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = palette.textPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                ),
                                cursorBrush = SolidColor(palette.accentRed),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Text(
                            text = "ACTIVAR",
                            color = palette.background,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.textPrimary)
                                .clickable {
                                    if (keyDraft.isNotBlank()) {
                                        onSaveApiKey(keyDraft)
                                        keyDraft = ""
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceElevated)
                        .padding(12.dp),
                ) {
                    Text(
                        text = "Hola. Puedo resumir tus notificaciones pendientes, organizar tu día o responder al instante.",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Resume mis notificaciones", "Planifica mi día", "Ideas rápidas").forEach { chip ->
                        Text(
                            text = chip,
                            color = palette.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                                .clickable { send(chip) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(messages) { msg ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (msg.isUser) palette.surfaceElevated else palette.background)
                            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = msg.text,
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                        )
                    }
                }
                if (loading) {
                    item {
                        Text(
                            text = "··· PENSANDO",
                            color = palette.accentRed,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, palette.border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (input.isEmpty()) {
                        Text(
                            text = "Pregunta a $providerName...",
                            color = palette.textSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                        )
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                        ),
                        cursorBrush = SolidColor(palette.accentRed),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = "VOZ",
                    color = palette.textSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    modifier = Modifier.clickable {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
                        }
                        runCatching { voiceLauncher.launch(intent) }
                    },
                )
                Text(
                    text = "ENVIAR",
                    color = palette.background,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.textPrimary)
                        .clickable { send(input) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}
