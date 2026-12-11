package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.EasyPictogram
import com.example.model.PictogramSignCatalog
import com.example.model.SignPose
import com.example.ui.theme.AccentEnfoque
import com.example.ui.theme.LocalNexoColors

@Composable
fun SignGestureArtwork(
    pose: SignPose,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    val handFill = if (nexo.isDark) Color(0xFFE7E2D8) else Color(0xFF2B3038)
    val motionColor = accentColor

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Soft background halo
        drawCircle(
            color = accentColor.copy(alpha = 0.14f),
            radius = minOf(w, h) * 0.45f,
            center = Offset(cx, cy)
        )

        when (pose) {
            SignPose.WAVE_HELLO -> {
                drawOpenHand(cx - w * 0.03f, cy + h * 0.05f, minOf(w, h) * 0.56f, handFill)
                drawArcArrow(cx + w * 0.22f, cy - h * 0.24f, w * 0.18f, motionColor, right = true)
                drawArcArrow(cx - w * 0.26f, cy - h * 0.24f, w * 0.18f, motionColor, right = false)
            }
            SignPose.CHIN_THANK_YOU -> {
                // Face chin arc + hand moving forward
                drawCircle(
                    color = handFill.copy(alpha = 0.28f),
                    radius = w * 0.14f,
                    center = Offset(cx - w * 0.14f, cy - h * 0.14f),
                    style = Stroke(width = 4f)
                )
                drawOpenHand(cx + w * 0.06f, cy + h * 0.08f, minOf(w, h) * 0.44f, handFill)
                drawMotionArrow(Offset(cx - w * 0.04f, cy - h * 0.04f), Offset(cx + w * 0.28f, cy + h * 0.06f), motionColor)
            }
            SignPose.PALMS_PLEASE -> {
                drawRoundedPalm(cx - w * 0.1f, cy, w * 0.16f, h * 0.36f, handFill)
                drawRoundedPalm(cx + w * 0.1f, cy, w * 0.16f, h * 0.36f, handFill.copy(alpha = 0.78f))
                drawCircle(
                    color = motionColor,
                    radius = w * 0.22f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }
            SignPose.PALMS_HELP -> {
                // Flat base palm + fist lifted
                drawRoundRect(
                    color = handFill.copy(alpha = 0.7f),
                    topLeft = Offset(cx - w * 0.24f, cy + h * 0.12f),
                    size = Size(w * 0.48f, h * 0.12f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawCircle(
                    color = handFill,
                    radius = w * 0.12f,
                    center = Offset(cx, cy - h * 0.02f)
                )
                drawMotionArrow(Offset(cx, cy - h * 0.12f), Offset(cx, cy - h * 0.34f), motionColor)
            }
            SignPose.INDEX_SILENCE -> {
                // Lips horizontal line + vertical index finger
                drawLine(
                    color = handFill.copy(alpha = 0.55f),
                    start = Offset(cx - w * 0.16f, cy - h * 0.12f),
                    end = Offset(cx + w * 0.16f, cy - h * 0.12f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = handFill,
                    topLeft = Offset(cx - w * 0.045f, cy - h * 0.28f),
                    size = Size(w * 0.09f, h * 0.46f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawCircle(
                    color = motionColor,
                    radius = w * 0.1f,
                    center = Offset(cx, cy - h * 0.12f),
                    style = Stroke(width = 4f)
                )
            }
            SignPose.HANDS_PAUSE_CALM -> {
                drawRoundRect(
                    color = handFill,
                    topLeft = Offset(cx - w * 0.32f, cy - h * 0.06f),
                    size = Size(w * 0.26f, h * 0.12f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = handFill,
                    topLeft = Offset(cx + w * 0.06f, cy - h * 0.06f),
                    size = Size(w * 0.26f, h * 0.12f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawMotionArrow(Offset(cx - w * 0.19f, cy + h * 0.1f), Offset(cx - w * 0.19f, cy + h * 0.32f), motionColor)
                drawMotionArrow(Offset(cx + w * 0.19f, cy + h * 0.1f), Offset(cx + w * 0.19f, cy + h * 0.32f), motionColor)
            }
            SignPose.EAR_NO_HEAR, SignPose.EAR_NOISE -> {
                // Ear curve + wave or cross
                drawArc(
                    color = handFill,
                    startAngle = -75f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.14f, cy - h * 0.22f),
                    size = Size(w * 0.26f, h * 0.42f),
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
                if (pose == SignPose.EAR_NO_HEAR) {
                    drawLine(
                        color = motionColor,
                        start = Offset(cx - w * 0.22f, cy + h * 0.22f),
                        end = Offset(cx + w * 0.24f, cy - h * 0.22f),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                } else {
                    drawArc(
                        color = motionColor,
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(cx + w * 0.05f, cy - h * 0.18f),
                        size = Size(w * 0.24f, h * 0.34f),
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                }
            }
            SignPose.EYE_BRIGHT_LIGHT -> {
                // Eye + visor hand
                drawOval(
                    color = handFill,
                    topLeft = Offset(cx - w * 0.18f, cy - h * 0.06f),
                    size = Size(w * 0.36f, h * 0.18f),
                    style = Stroke(width = 5f)
                )
                drawCircle(color = handFill, radius = w * 0.05f, center = Offset(cx, cy + h * 0.03f))
                drawRoundRect(
                    color = motionColor,
                    topLeft = Offset(cx - w * 0.26f, cy - h * 0.24f),
                    size = Size(w * 0.52f, h * 0.09f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
            SignPose.THUMBS_YES -> {
                drawCircle(color = handFill, radius = w * 0.14f, center = Offset(cx, cy + h * 0.06f))
                drawRoundRect(
                    color = motionColor,
                    topLeft = Offset(cx - w * 0.04f, cy - h * 0.26f),
                    size = Size(w * 0.09f, h * 0.26f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
            SignPose.SHAKE_NO -> {
                drawRoundRect(
                    color = handFill,
                    topLeft = Offset(cx - w * 0.045f, cy - h * 0.26f),
                    size = Size(w * 0.09f, h * 0.44f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawMotionArrow(Offset(cx - w * 0.08f, cy - h * 0.15f), Offset(cx - w * 0.28f, cy - h * 0.15f), motionColor)
                drawMotionArrow(Offset(cx + w * 0.08f, cy - h * 0.15f), Offset(cx + w * 0.28f, cy - h * 0.15f), motionColor)
            }
            SignPose.HAND_WAIT, SignPose.INDEX_SLOW -> {
                drawOpenHand(cx, cy - h * 0.02f, minOf(w, h) * 0.48f, handFill)
                drawMotionArrow(Offset(cx, cy + h * 0.15f), Offset(cx, cy + h * 0.36f), motionColor)
            }
            SignPose.CUP_WATER -> {
                val path = Path().apply {
                    moveTo(cx - w * 0.16f, cy - h * 0.2f)
                    lineTo(cx - w * 0.11f, cy + h * 0.22f)
                    lineTo(cx + w * 0.11f, cy + h * 0.22f)
                    lineTo(cx + w * 0.16f, cy - h * 0.2f)
                }
                drawPath(path, color = handFill, style = Stroke(width = 6f, join = StrokeJoin.Round, cap = StrokeCap.Round))
                drawLine(motionColor, Offset(cx - w * 0.12f, cy), Offset(cx + w * 0.12f, cy), strokeWidth = 6f)
            }
            SignPose.WC_BATHROOM -> {
                drawCircle(color = motionColor, radius = w * 0.18f, center = Offset(cx, cy), style = Stroke(width = 5f))
                drawCircle(color = handFill, radius = w * 0.08f, center = Offset(cx, cy - h * 0.1f))
                drawRoundRect(
                    color = handFill,
                    topLeft = Offset(cx - w * 0.08f, cy + h * 0.02f),
                    size = Size(w * 0.16f, h * 0.18f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
            SignPose.EAT_FOOD -> {
                drawCircle(color = handFill.copy(alpha = 0.35f), radius = w * 0.15f, center = Offset(cx, cy - h * 0.14f), style = Stroke(width = 5f))
                drawRoundedPalm(cx, cy + h * 0.12f, w * 0.15f, h * 0.24f, handFill)
                drawMotionArrow(Offset(cx, cy + h * 0.12f), Offset(cx, cy - h * 0.08f), motionColor)
            }
            SignPose.BOOK_STUDY -> {
                val left = Path().apply {
                    moveTo(cx, cy - h * 0.12f)
                    lineTo(cx - w * 0.26f, cy - h * 0.2f)
                    lineTo(cx - w * 0.26f, cy + h * 0.18f)
                    lineTo(cx, cy + h * 0.24f)
                    close()
                }
                val right = Path().apply {
                    moveTo(cx, cy - h * 0.12f)
                    lineTo(cx + w * 0.26f, cy - h * 0.2f)
                    lineTo(cx + w * 0.26f, cy + h * 0.18f)
                    lineTo(cx, cy + h * 0.24f)
                    close()
                }
                drawPath(left, color = handFill, style = Stroke(width = 5f, join = StrokeJoin.Round))
                drawPath(right, color = motionColor, style = Stroke(width = 5f, join = StrokeJoin.Round))
            }
            SignPose.ROOF_HOME, SignPose.SCHOOL_HOUSE -> {
                val roof = Path().apply {
                    moveTo(cx - w * 0.28f, cy + h * 0.02f)
                    lineTo(cx, cy - h * 0.26f)
                    lineTo(cx + w * 0.28f, cy + h * 0.02f)
                }
                drawPath(roof, color = motionColor, style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawRect(
                    color = handFill,
                    topLeft = Offset(cx - w * 0.18f, cy + h * 0.04f),
                    size = Size(w * 0.36f, h * 0.24f),
                    style = Stroke(width = 5f)
                )
            }
            SignPose.HEART_GOOD -> {
                drawOpenHand(cx, cy + h * 0.04f, minOf(w, h) * 0.45f, handFill)
                drawCircle(color = motionColor, radius = w * 0.1f, center = Offset(cx, cy - h * 0.02f))
            }
            SignPose.CROSS_BAD -> {
                drawLine(motionColor, Offset(cx - w * 0.22f, cy - h * 0.22f), Offset(cx + w * 0.22f, cy + h * 0.22f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(handFill, Offset(cx + w * 0.22f, cy - h * 0.22f), Offset(cx - w * 0.22f, cy + h * 0.22f), strokeWidth = 8f, cap = StrokeCap.Round)
            }
            SignPose.HEAD_NOT_UNDERSTAND -> {
                drawCircle(color = handFill, radius = w * 0.2f, center = Offset(cx, cy), style = Stroke(width = 5f))
                drawCircle(color = motionColor, radius = w * 0.06f, center = Offset(cx + w * 0.16f, cy - h * 0.16f))
            }
        }
    }
}

private fun DrawScope.drawOpenHand(cx: Float, cy: Float, sizePx: Float, color: Color) {
    val palmW = sizePx * 0.46f
    val palmH = sizePx * 0.42f
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - palmW / 2f, cy - palmH / 4f),
        size = Size(palmW, palmH),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // 4 fingers
    val fingerW = palmW * 0.18f
    val gap = (palmW - fingerW * 4f) / 3f
    for (i in 0..3) {
        val fx = cx - palmW / 2f + i * (fingerW + gap)
        val fh = sizePx * if (i == 1 || i == 2) 0.42f else 0.34f
        drawRoundRect(
            color = color,
            topLeft = Offset(fx, cy - palmH / 4f - fh + 4f),
            size = Size(fingerW, fh),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }
}

private fun DrawScope.drawRoundedPalm(cx: Float, cy: Float, w: Float, h: Float, color: Color) {
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - w / 2f, cy - h / 2f),
        size = Size(w, h),
        cornerRadius = CornerRadius(14f, 14f)
    )
}

private fun DrawScope.drawMotionArrow(start: Offset, end: Offset, color: Color) {
    drawLine(color = color, start = start, end = end, strokeWidth = 6f, cap = StrokeCap.Round)
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val headSize = 14f
    val p1 = Offset(end.x - ux * headSize - uy * (headSize * 0.6f), end.y - uy * headSize + ux * (headSize * 0.6f))
    val p2 = Offset(end.x - ux * headSize + uy * (headSize * 0.6f), end.y - uy * headSize - ux * (headSize * 0.6f))
    drawLine(color = color, start = end, end = p1, strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(color = color, start = end, end = p2, strokeWidth = 6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawArcArrow(cx: Float, cy: Float, r: Float, color: Color, right: Boolean) {
    drawArc(
        color = color,
        startAngle = if (right) -40f else 140f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
}

@Composable
fun DactylLetterVisualCard(
    letter: Char,
    isHighlighted: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val nexo = LocalNexoColors.current
    Surface(
        color = if (isHighlighted) accentColor.copy(alpha = 0.2f) else nexo.surfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = if (isHighlighted) accentColor else nexo.borderSubtle
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isHighlighted) accentColor else nexo.surface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.uppercaseChar().toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isHighlighted) Color.White else nexo.textPrimary
                )
            }
            Text(
                text = PictogramSignCatalog.dactylHintFor(letter),
                style = MaterialTheme.typography.labelSmall,
                color = nexo.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(104.dp)
            )
        }
    }
}

@Composable
fun FullScreenPictogramOverlay(
    pictograms: List<EasyPictogram>,
    onSpeakPhrase: (String) -> Unit,
    onClose: () -> Unit
) {
    val nexo = LocalNexoColors.current
    val phrase = pictograms.joinToString(" ") { it.label }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(nexo.background)
                .safeDrawingPadding()
                .padding(20.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Cerrar vista de pictogramas",
                    tint = nexo.textPrimary
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "Lectura fácil · Pictogramas",
                    style = MaterialTheme.typography.labelLarge,
                    color = nexo.textSecondary
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(pictograms) { pic ->
                        Surface(
                            color = nexo.surface,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(2.dp, pic.accentColor)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(pic.accentColor.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = pic.icon,
                                        contentDescription = pic.label,
                                        tint = pic.accentColor,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                                Text(
                                    text = pic.label.uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = nexo.textPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        if (pic != pictograms.last()) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = nexo.textMuted,
                                modifier = Modifier.padding(top = 48.dp)
                            )
                        }
                    }
                }

                Text(
                    text = phrase,
                    style = MaterialTheme.typography.headlineSmall,
                    color = nexo.textPrimary,
                    textAlign = TextAlign.Center
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { onSpeakPhrase(phrase) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentEnfoque)
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Leer en voz alta")
                    }
                    OutlinedButton(onClick = onClose) {
                        Text("Volver")
                    }
                }
            }
        }
    }
}
