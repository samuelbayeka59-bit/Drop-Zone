package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.ui.theme.OutfitColors
import com.example.ui.theme.SkinTonePalette
import kotlin.math.sin

/**
 * Stylized realistic-proportioned human character preview rendered smoothly in Compose Canvas
 * (never cubes/low-poly). Supports gender, skin tones, faces, hairstyles, outfits, bags, and victory dance.
 */
@Composable
fun CharacterPreviewCanvas(
    gender: String,
    skinToneIndex: Int,
    faceStyleIndex: Int,
    hairStyleIndex: Int,
    outfitId: String,
    bagId: String,
    isDancing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val anim by rememberInfiniteTransition(label = "char_idle").animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isDancing) 950 else 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val baseY = size.height * 0.88f
        val scale = (minOf(size.width, size.height) / 240f).coerceAtLeast(0.55f)

        val bounce = if (isDancing) sin(anim * 2f) * 8f * scale else sin(anim) * 2.5f * scale
        val armSwing = if (isDancing) sin(anim * 2f) * 22f * scale else sin(anim) * 4f * scale

        val skinColor = SkinTonePalette.getOrElse(skinToneIndex.coerceIn(0, SkinTonePalette.lastIndex)) {
            SkinTonePalette[2]
        }
        val (primaryCoat, accentTrim) = OutfitColors[outfitId]
            ?: Pair(Color(0xFF10B981), Color(0xFFFF8C24))
        val isFemale = gender == "FEMALE"

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(cx - 46f * scale, baseY - 10f * scale),
            size = Size(92f * scale, 20f * scale)
        )

        // Backpack silhouette behind shoulders
        val bagColor = when (bagId) {
            "bag_bastos" -> Color(0xFFF59E0B)
            "bag_emerald" -> Color(0xFF10B981)
            else -> Color(0xFF334155)
        }
        drawRoundRect(
            color = bagColor,
            topLeft = Offset(cx - 28f * scale, baseY - 140f * scale + bounce),
            size = Size(56f * scale, 52f * scale),
            cornerRadius = CornerRadius(12f * scale, 12f * scale)
        )

        // Legs & Tactical Boots
        val legSpread = if (isDancing) 16f * scale else 12f * scale
        val leftLegLift = if (isDancing && sin(anim * 2f) > 0f) -8f * scale else 0f
        val rightLegLift = if (isDancing && sin(anim * 2f) < 0f) -8f * scale else 0f

        drawTacticalLeg(cx - legSpread, baseY - 76f * scale + bounce, baseY + leftLegLift, scale)
        drawTacticalLeg(cx + legSpread, baseY - 76f * scale + bounce, baseY + rightLegLift, scale)

        // Torso / Modern Streetwear Jacket
        val waistWidth = if (isFemale) 40f * scale else 48f * scale
        val shoulderWidth = if (isFemale) 54f * scale else 64f * scale
        val torsoTop = baseY - 148f * scale + bounce
        val torsoBottom = baseY - 72f * scale + bounce

        val torsoPath = Path().apply {
            moveTo(cx - shoulderWidth * 0.5f, torsoTop)
            lineTo(cx + shoulderWidth * 0.5f, torsoTop)
            lineTo(cx + waistWidth * 0.5f, torsoBottom)
            lineTo(cx - waistWidth * 0.5f, torsoBottom)
            close()
        }
        drawPath(
            path = torsoPath,
            brush = Brush.verticalGradient(listOf(primaryCoat, primaryCoat.copy(alpha = 0.85f)))
        )

        // Jacket accent collar & zipper stripe
        drawLine(
            color = accentTrim,
            start = Offset(cx, torsoTop + 4f * scale),
            end = Offset(cx, torsoBottom - 2f * scale),
            strokeWidth = 4f * scale,
            cap = StrokeCap.Round
        )
        drawRoundRect(
            color = accentTrim,
            topLeft = Offset(cx - 16f * scale, torsoTop + 14f * scale),
            size = Size(12f * scale, 8f * scale),
            cornerRadius = CornerRadius(2f * scale, 2f * scale)
        )

        // Arms & Hands
        drawLine(
            color = primaryCoat,
            start = Offset(cx - shoulderWidth * 0.48f, torsoTop + 8f * scale),
            end = Offset(cx - shoulderWidth * 0.72f, torsoTop + 56f * scale - armSwing),
            strokeWidth = 13f * scale,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = skinColor,
            radius = 7f * scale,
            center = Offset(cx - shoulderWidth * 0.72f, torsoTop + 59f * scale - armSwing)
        )

        drawLine(
            color = primaryCoat,
            start = Offset(cx + shoulderWidth * 0.48f, torsoTop + 8f * scale),
            end = Offset(cx + shoulderWidth * 0.72f, torsoTop + 56f * scale + armSwing),
            strokeWidth = 13f * scale,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = skinColor,
            radius = 7f * scale,
            center = Offset(cx + shoulderWidth * 0.72f, torsoTop + 59f * scale + armSwing)
        )

        // Neck & Realistic Head Oval
        drawRect(
            color = skinColor,
            topLeft = Offset(cx - 8f * scale, torsoTop - 12f * scale),
            size = Size(16f * scale, 16f * scale)
        )
        val headCy = torsoTop - 32f * scale
        drawOval(
            color = skinColor,
            topLeft = Offset(cx - 19f * scale, headCy - 24f * scale),
            size = Size(38f * scale, 46f * scale)
        )

        // Facial Features (eyes, brows, mouth based on faceStyleIndex)
        val eyeY = headCy - 2f * scale
        drawCircle(Color(0xFF1E1B18), 2.5f * scale, Offset(cx - 7f * scale, eyeY))
        drawCircle(Color(0xFF1E1B18), 2.5f * scale, Offset(cx + 7f * scale, eyeY))
        drawLine(
            color = Color(0xFF1E1B18),
            start = Offset(cx - 11f * scale, eyeY - 5f * scale),
            end = Offset(cx - 3f * scale, eyeY - (if (faceStyleIndex % 2 == 0) 6f else 4f) * scale),
            strokeWidth = 2f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF1E1B18),
            start = Offset(cx + 3f * scale, eyeY - (if (faceStyleIndex % 2 == 0) 6f else 4f) * scale),
            end = Offset(cx + 11f * scale, eyeY - 5f * scale),
            strokeWidth = 2f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF4A1E1B),
            start = Offset(cx - 5f * scale, headCy + 11f * scale),
            end = Offset(cx + 5f * scale, headCy + (if (faceStyleIndex >= 2) 10f else 11f) * scale),
            strokeWidth = 2.4f * scale,
            cap = StrokeCap.Round
        )

        // Hairstyles (Afro Fade, Braids, Curly Crown, Sleek Cut, Dreadlocks)
        val hairColor = Color(0xFF14110F)
        when (hairStyleIndex % 5) {
            0 -> { // Taper Fade
                drawArc(
                    color = hairColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - 20f * scale, headCy - 30f * scale),
                    size = Size(40f * scale, 26f * scale)
                )
            }
            1 -> { // Braids / Tresses
                drawArc(
                    color = hairColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - 21f * scale, headCy - 30f * scale),
                    size = Size(42f * scale, 26f * scale)
                )
                for (dx in listOf(-17f, -12f, 12f, 17f)) {
                    drawLine(
                        color = hairColor,
                        start = Offset(cx + dx * scale, headCy - 14f * scale),
                        end = Offset(cx + dx * 1.15f * scale, headCy + 24f * scale),
                        strokeWidth = 4.5f * scale,
                        cap = StrokeCap.Round
                    )
                }
            }
            2 -> { // Curly Crown / Afro
                drawCircle(hairColor, 18f * scale, Offset(cx, headCy - 24f * scale))
                drawCircle(hairColor, 13f * scale, Offset(cx - 14f * scale, headCy - 18f * scale))
                drawCircle(hairColor, 13f * scale, Offset(cx + 14f * scale, headCy - 18f * scale))
            }
            3 -> { // Tactical Bandana + Locks
                drawArc(
                    color = accentTrim,
                    startAngle = 185f,
                    sweepAngle = 170f,
                    useCenter = false,
                    topLeft = Offset(cx - 20f * scale, headCy - 26f * scale),
                    size = Size(40f * scale, 20f * scale)
                )
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(cx - 18f * scale, headCy - 32f * scale),
                    size = Size(36f * scale, 14f * scale),
                    cornerRadius = CornerRadius(6f * scale, 6f * scale)
                )
            }
            else -> { // High Top / Styled Bob
                drawRoundRect(
                    color = hairColor,
                    topLeft = Offset(cx - 21f * scale, headCy - 32f * scale),
                    size = Size(42f * scale, 18f * scale),
                    cornerRadius = CornerRadius(8f * scale, 8f * scale)
                )
            }
        }
    }
}

private fun DrawScope.drawTacticalLeg(x: Float, topY: Float, bottomY: Float, scale: Float) {
    drawLine(
        color = Color(0xFF1E293B),
        start = Offset(x, topY),
        end = Offset(x, bottomY - 10f * scale),
        strokeWidth = 14f * scale,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(x - 9f * scale, bottomY - 13f * scale),
        size = Size(19f * scale, 13f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )
}
