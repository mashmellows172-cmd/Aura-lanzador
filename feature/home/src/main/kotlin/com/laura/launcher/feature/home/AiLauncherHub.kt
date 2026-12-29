package com.laura.launcher.feature.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.laura.launcher.core.data.model.AppEntry
import com.laura.launcher.core.designsystem.theme.LocalBodyFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMonoFontFamily
import com.laura.launcher.core.designsystem.theme.LocalMotionConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AiProviderOption(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val packages: List<String>,
    val webUrl: String,
    val brandAccent: Color,
) {
    CLAUDE(
        id = "CLAUDE",
        displayName = "Claude",
        shortLabel = "CLAUDE",
        packages = listOf("com.anthropic.claude"),
        webUrl = "https://claude.ai/new",
        brandAccent = Color(0xFFD97757),
    ),
    CHATGPT(
        id = "CHATGPT",
        displayName = "ChatGPT",
        shortLabel = "CHATGPT",
        packages = listOf("com.openai.chatgpt"),
        webUrl = "https://chatgpt.com",
        brandAccent = Color(0xFF10A37F),
    ),
    GEMINI(
        id = "GEMINI",
        displayName = "Gemini",
        shortLabel = "GEMINI",
        packages = listOf("com.google.android.apps.bard", "com.google.android.googlequicksearchbox"),
        webUrl = "https://gemini.google.com/app",
        brandAccent = Color(0xFF4285F4),
    ),
    DEEPSEEK(
        id = "DEEPSEEK",
        displayName = "DeepSeek",
        shortLabel = "DEEPSEEK",
        packages = listOf("com.deepseek.chat"),
        webUrl = "https://chat.deepseek.com",
        brandAccent = Color(0xFF4D6BFE),
    ),
    PERPLEXITY(
        id = "PERPLEXITY",
        displayName = "Perplexity",
        shortLabel = "PERPLEX",
        packages = listOf("ai.perplexity.app.android"),
        webUrl = "https://www.perplexity.ai",
        brandAccent = Color(0xFF20B8CD),
    ),
    COPILOT(
        id = "COPILOT",
        displayName = "Copilot",
        shortLabel = "COPILOT",
        packages = listOf("com.microsoft.copilot"),
        webUrl = "https://copilot.microsoft.com",
        brandAccent = Color(0xFF0078D4),
    );

    companion object {
        fun fromId(id: String?): AiProviderOption =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CLAUDE
    }
}

internal fun resolveInstalledAiPackage(
    context: Context,
    allApps: List<AppEntry>,
    provider: AiProviderOption,
): String? {
    val appSet = allApps.asSequence().map { it.packageName }.toHashSet()
    for (pkg in provider.packages) {
        if (pkg in appSet) return pkg
        val hasIntent = runCatching {
            context.packageManager.getLaunchIntentForPackage(pkg) != null
        }.getOrDefault(false)
        if (hasIntent) return pkg
    }
    return null
}

internal fun launchOfficialAiApp(
    context: Context,
    allApps: List<AppEntry>,
    provider: AiProviderOption,
) {
    val installedPkg = resolveInstalledAiPackage(context, allApps, provider)
    if (installedPkg != null) {
        val launched = runCatching {
            context.packageManager.getLaunchIntentForPackage(installedPkg)
                ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ?.let { context.startActivity(it); true } ?: false
        }.getOrDefault(false)
        if (launched) return
    }
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(provider.webUrl))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}

/**
 * Crisp bespoke vector brand logos for all 6 official AIs rendered in Compose Canvas.
 */
@Composable
internal fun OfficialAiBrandLogo(
    provider: AiProviderOption,
    size: Dp = 20.dp,
    tintOverride: Color? = null,
    modifier: Modifier = Modifier,
) {
    val logoColor = tintOverride ?: provider.brandAccent
    val path = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.44f
        val stroke = Stroke(width = (w * 0.095f).coerceAtLeast(1.4.dp.toPx()), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (provider) {
            AiProviderOption.CLAUDE -> {
                // Anthropic 12-ray organic starburst
                val ratios = floatArrayOf(1.0f, 0.76f, 0.94f, 0.72f, 0.98f, 0.80f, 1.0f, 0.74f, 0.92f, 0.82f, 0.96f, 0.76f)
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * (PI / 180.0)
                    val len = r * ratios[i]
                    val sx = cx + cos(angle).toFloat() * (r * 0.22f)
                    val sy = cy + sin(angle).toFloat() * (r * 0.22f)
                    val ex = cx + cos(angle).toFloat() * len
                    val ey = cy + sin(angle).toFloat() * len
                    drawLine(
                        color = logoColor,
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = w * 0.085f,
                        cap = StrokeCap.Round,
                    )
                }
                drawCircle(color = logoColor, radius = r * 0.17f, center = Offset(cx, cy))
            }

            AiProviderOption.CHATGPT -> {
                // OpenAI 6-petal interwoven hexagon rosette
                val ringR = r * 0.46f
                val petalR = r * 0.44f
                for (i in 0 until 6) {
                    val a = (i * 60.0 - 90.0) * (PI / 180.0)
                    val px = cx + cos(a).toFloat() * ringR
                    val py = cy + sin(a).toFloat() * ringR
                    drawCircle(
                        color = logoColor,
                        radius = petalR,
                        center = Offset(px, py),
                        style = Stroke(width = w * 0.075f),
                    )
                }
                drawCircle(color = logoColor, radius = r * 0.18f, center = Offset(cx, cy), style = Stroke(width = w * 0.075f))
            }

            AiProviderOption.GEMINI -> {
                // Google Gemini 4-point concave sparkle star
                path.reset()
                path.moveTo(cx, cy - r)
                path.quadraticTo(cx + r * 0.14f, cy - r * 0.14f, cx + r, cy)
                path.quadraticTo(cx + r * 0.14f, cy + r * 0.14f, cx, cy + r)
                path.quadraticTo(cx - r * 0.14f, cy + r * 0.14f, cx - r, cy)
                path.quadraticTo(cx - r * 0.14f, cy - r * 0.14f, cx, cy - r)
                path.close()
                drawPath(path = path, color = logoColor)
            }

            AiProviderOption.DEEPSEEK -> {
                // DeepSeek stylized whale crest + neural wave
                path.reset()
                path.moveTo(cx - r * 0.85f, cy + r * 0.15f)
                path.cubicTo(
                    cx - r * 0.65f, cy - r * 0.78f,
                    cx + r * 0.55f, cy - r * 0.72f,
                    cx + r * 0.86f, cy + r * 0.05f,
                )
                path.cubicTo(
                    cx + r * 0.65f, cy + r * 0.66f,
                    cx - r * 0.35f, cy + r * 0.72f,
                    cx - r * 0.75f, cy + r * 0.35f,
                )
                path.close()
                drawPath(path = path, color = logoColor, style = stroke)
                // Tail fin & eye
                drawLine(
                    color = logoColor,
                    start = Offset(cx - r * 0.82f, cy + r * 0.12f),
                    end = Offset(cx - r * 0.98f, cy - r * 0.25f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = logoColor, radius = r * 0.14f, center = Offset(cx + r * 0.34f, cy - r * 0.12f))
            }

            AiProviderOption.PERPLEXITY -> {
                // Perplexity geometric prism asterisk
                drawLine(color = logoColor, start = Offset(cx, cy - r), end = Offset(cx, cy + r), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color = logoColor, start = Offset(cx - r * 0.85f, cy - r * 0.45f), end = Offset(cx + r * 0.85f, cy + r * 0.45f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(color = logoColor, start = Offset(cx + r * 0.85f, cy - r * 0.45f), end = Offset(cx - r * 0.85f, cy + r * 0.45f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawRoundRect(
                    color = logoColor,
                    topLeft = Offset(cx - r * 0.56f, cy - r * 0.56f),
                    size = Size(r * 1.12f, r * 1.12f),
                    cornerRadius = CornerRadius(r * 0.18f, r * 0.18f),
                    style = Stroke(width = stroke.width * 0.85f),
                )
            }

            AiProviderOption.COPILOT -> {
                // Microsoft Copilot folded infinity ribbon
                path.reset()
                path.moveTo(cx - r * 0.82f, cy + r * 0.1f)
                path.cubicTo(cx - r * 0.82f, cy - r * 0.65f, cx - r * 0.12f, cy - r * 0.65f, cx, cy)
                path.cubicTo(cx + r * 0.12f, cy + r * 0.65f, cx + r * 0.82f, cy + r * 0.65f, cx + r * 0.82f, cy - r * 0.1f)
                path.cubicTo(cx + r * 0.82f, cy - r * 0.65f, cx + r * 0.12f, cy - r * 0.65f, cx, cy)
                path.cubicTo(cx - r * 0.12f, cy + r * 0.65f, cx - r * 0.82f, cy + r * 0.65f, cx - r * 0.82f, cy + r * 0.1f)
                drawPath(path = path, color = logoColor, style = stroke)
            }
        }
    }
}

/**
 * Ultra-compact single-row horizontal AI Switcher Strip right above the dock:
 * Zero text boxes, zero clutter — 1 tap switches the active AI shortcut cleanly.
 */
@Composable
internal fun SharedAiCompactStrip(
    visible: Boolean,
    activeProviderId: String,
    surfaceColor: Color,
    elevatedColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    onSelectProvider: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val motion = LocalMotionConfig.current
    val bodyFont = LocalBodyFontFamily.current
    val activeProvider = AiProviderOption.fromId(activeProviderId)
    val scrollState = rememberScrollState()

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motion.tweenSpec(150)) +
            slideInVertically(motion.springSpec()) { it / 3 } +
            scaleIn(initialScale = 0.94f, animationSpec = motion.springSpec()),
        exit = fadeOut(motion.exitTweenSpec(110)) +
            slideOutVertically(motion.exitTweenSpec(110)) { it / 4 } +
            scaleOut(targetScale = 0.95f, animationSpec = motion.exitTweenSpec(110)),
        modifier = modifier,
    ) {
        val outerShape = RoundedCornerShape(999.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(outerShape)
                .background(surfaceColor, outerShape)
                .border(0.85.dp, borderColor, outerShape)
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AiProviderOption.entries.forEach { option ->
                val isSelected = option == activeProvider
                val itemShape = RoundedCornerShape(999.dp)
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.02f else 1f,
                    animationSpec = motion.springSpec(),
                    label = "ai_chip_scale",
                )
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(itemShape)
                        .background(
                            if (isSelected) option.brandAccent.copy(alpha = 0.18f) else elevatedColor,
                            itemShape,
                        )
                        .border(
                            width = if (isSelected) 1.dp else 0.6.dp,
                            color = if (isSelected) option.brandAccent else borderColor.copy(alpha = 0.6f),
                            shape = itemShape,
                        )
                        .clickable {
                            if (motion.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelectProvider(option.id)
                            onDismiss()
                        }
                        .padding(horizontal = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OfficialAiBrandLogo(provider = option, size = 17.dp)
                    Text(
                        text = option.displayName,
                        color = if (isSelected) textPrimary else textSecondary,
                        fontFamily = bodyFont,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
