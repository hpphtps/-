package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActiveBeat
import com.example.game.ClapTarget
import com.example.game.GameUiState
import com.example.game.HitQuality
import com.example.game.RoundBoost
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.DeepIndigoBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoodHitAmber
import com.example.ui.theme.MissRose
import com.example.ui.theme.NeonCyanEye
import com.example.ui.theme.NeonLilac
import com.example.ui.theme.OnDarkPrimary
import com.example.ui.theme.OnDarkSecondary
import com.example.ui.theme.SpirogyraBright
import com.example.ui.theme.SpirogyraEmerald
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.VividViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClapControlsZone(
    state: GameUiState,
    onLeftPalmPressed: () -> Unit,
    onRightPalmPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val beat = state.activeBeat
    val relaxBoost = state.activeBoost == RoundBoost.CHLOROPHYLL_RELAX

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live feedback banner / Double clap prompt
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                beat != null && !beat.resolved && beat.target == ClapTarget.BOTH -> {
                    Surface(
                        color = VividViolet,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        val promptText = when {
                            beat.leftDone && !beat.rightDone -> "ЖМИ ПРАВУЮ!"
                            beat.rightDone && !beat.leftDone -> "ЖМИ ЛЕВУЮ!"
                            else -> "ОБЕ ЛАДОШКИ! ЛАДУШКИ!"
                        }
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.labelLarge,
                            color = OnDarkPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
                state.hitFeedback != null -> {
                    AnimatedContent(
                        targetState = state.hitFeedback,
                        transitionSpec = {
                            (fadeIn(tween(110)) + scaleIn(initialScale = 0.8f, animationSpec = tween(140))) togetherWith
                                fadeOut(tween(120))
                        },
                        label = "hit_feedback"
                    ) { fb ->
                        val color = when (fb.quality) {
                            HitQuality.PERFECT -> SpirogyraBright
                            HitQuality.GOOD -> GoodHitAmber
                            HitQuality.SHIELDED -> NeonCyanEye
                            HitQuality.MISS -> MissRose
                        }
                        val suffix = if (fb.pointsDelta > 0) "  +${fb.pointsDelta}" else ""
                        Text(
                            text = "${fb.label}$suffix",
                            style = MaterialTheme.typography.titleLarge,
                            color = color,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {
                    Text(
                        text = "ХЛОПАЙ В ЗЕЛЁНОЕ КОЛЬЦО!",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnDarkSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Left & Right interactive palm pads
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val leftActive = beat != null && !beat.resolved &&
                (beat.target == ClapTarget.LEFT || (beat.target == ClapTarget.BOTH && !beat.leftDone))
            val leftCompleted = beat != null && !beat.resolved && beat.target == ClapTarget.BOTH && beat.leftDone

            val rightActive = beat != null && !beat.resolved &&
                (beat.target == ClapTarget.RIGHT || (beat.target == ClapTarget.BOTH && !beat.rightDone))
            val rightCompleted = beat != null && !beat.resolved && beat.target == ClapTarget.BOTH && beat.rightDone

            ClapPalmPad(
                isLeft = true,
                label = "ЛЕВАЯ",
                contentDesc = stringResource(R.string.cd_left_palm),
                testTag = "left_palm_button",
                isActive = leftActive,
                isAlreadyLocked = leftCompleted,
                beatProgress = if (leftActive) beat?.progress ?: 0f else 0f,
                relaxBoost = relaxBoost,
                pulseTrigger = state.leftPalmPulse,
                onPressed = onLeftPalmPressed
            )

            ClapPalmPad(
                isLeft = false,
                label = "ПРАВАЯ",
                contentDesc = stringResource(R.string.cd_right_palm),
                testTag = "right_palm_button",
                isActive = rightActive,
                isAlreadyLocked = rightCompleted,
                beatProgress = if (rightActive) beat?.progress ?: 0f else 0f,
                relaxBoost = relaxBoost,
                pulseTrigger = state.rightPalmPulse,
                onPressed = onRightPalmPressed
            )
        }
    }
}

@Composable
private fun ClapPalmPad(
    isLeft: Boolean,
    label: String,
    contentDesc: String,
    testTag: String,
    isActive: Boolean,
    isAlreadyLocked: Boolean,
    beatProgress: Float,
    relaxBoost: Boolean,
    pulseTrigger: Long,
    onPressed: () -> Unit
) {
    val scaleAnim = remember { Animatable(1f) }
    val sparkAnim = remember { Animatable(0f) }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0L) {
            scaleAnim.snapTo(0.84f)
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        }
    }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0L) {
            sparkAnim.snapTo(0.05f)
            sparkAnim.animateTo(1f, animationSpec = tween(240))
            sparkAnim.snapTo(0f)
        }
    }

    val perfectWindow = if (relaxBoost) 0.22f else 0.15f
    val inPerfectZone = isActive && abs(beatProgress - 1.0f) <= perfectWindow
    val inGoodZone = isActive && beatProgress >= (if (relaxBoost) 0.52f else 0.62f)

    val ringColor = when {
        isAlreadyLocked -> SpirogyraBright
        inPerfectZone -> SpirogyraBright
        inGoodZone -> NeonCyanEye
        beatProgress > 1.12f -> MissRose
        else -> NeonLilac
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(144.dp)
                .testTag(testTag)
                .semantics {
                    contentDescription = contentDesc
                    role = Role.Button
                    onClick {
                        onPressed()
                        true
                    }
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        onPressed()
                    }
                }
                .scale(scaleAnim.value),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val targetRadius = size.minDimension * 0.34f
                val maxRingRadius = size.minDimension * 0.49f

                // Outer glow when active
                if (isActive || isAlreadyLocked) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                ringColor.copy(alpha = if (inPerfectZone) 0.42f else 0.22f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxRingRadius
                        ),
                        radius = maxRingRadius,
                        center = center
                    )
                }

                // Target bullseye ring (static reference circle)
                drawCircle(
                    color = when {
                        isAlreadyLocked -> SpirogyraBright
                        inPerfectZone -> SpirogyraBright
                        isActive -> ElectricBlue
                        else -> SurfaceCardElevated
                    },
                    radius = targetRadius,
                    center = center,
                    style = Stroke(width = if (inPerfectZone) 5.dp.toPx() else 3.dp.toPx())
                )

                // Inner tactile pad fill
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = if (isActive) {
                            listOf(
                                if (inPerfectZone) SpirogyraEmerald.copy(alpha = 0.55f) else VividViolet.copy(alpha = 0.62f),
                                SurfaceCardDark
                            )
                        } else {
                            listOf(SurfaceCardElevated, SurfaceCardDark)
                        },
                        center = center,
                        radius = targetRadius
                    ),
                    radius = targetRadius - 2.dp.toPx(),
                    center = center
                )

                // Shrinking rhythm timing ring!
                if (isActive) {
                    val clampedProgress = beatProgress.coerceIn(0f, 1.24f)
                    // At progress = 0 -> maxRingRadius; at progress = 1.0 -> targetRadius!
                    val currentRadius = (maxRingRadius - (maxRingRadius - targetRadius) * clampedProgress)
                        .coerceAtLeast(targetRadius * 0.72f)
                    drawCircle(
                        color = ringColor,
                        radius = currentRadius,
                        center = center,
                        style = Stroke(width = 4.5.dp.toPx())
                    )
                }

                // Clap burst sparks on tap
                if (sparkAnim.value > 0f) {
                    val p = sparkAnim.value
                    val sparkAlpha = (1f - p).coerceIn(0f, 1f)
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * PI / 180.0
                        val rStart = targetRadius * (0.7f + p * 0.35f)
                        val rEnd = targetRadius * (0.95f + p * 0.55f)
                        drawLine(
                            color = (if (i % 2 == 0) NeonCyanEye else SpirogyraBright).copy(alpha = sparkAlpha),
                            start = Offset(
                                center.x + cos(angle).toFloat() * rStart,
                                center.y + sin(angle).toFloat() * rStart
                            ),
                            end = Offset(
                                center.x + cos(angle).toFloat() * rEnd,
                                center.y + sin(angle).toFloat() * rEnd
                            ),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Stylized crisp cartoon palm silhouette inside the target pad
                val palmColor = when {
                    isAlreadyLocked -> SpirogyraBright
                    inPerfectZone -> Color.White
                    isActive -> OnDarkPrimary
                    else -> OnDarkSecondary.copy(alpha = 0.72f)
                }
                val dir = if (isLeft) 1f else -1f
                val palmW = targetRadius * 0.72f
                val palmH = targetRadius * 0.66f

                // Palm base
                drawRoundRect(
                    color = palmColor,
                    topLeft = Offset(center.x - palmW / 2f, center.y - palmH * 0.16f),
                    size = Size(palmW, palmH * 0.78f),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )

                // 4 Fingers
                val fingerSpacing = palmW / 4.2f
                val fingerHeights = floatArrayOf(0.50f, 0.64f, 0.60f, 0.45f)
                for (f in 0 until 4) {
                    val fx = center.x - palmW * 0.36f + f * fingerSpacing
                    val fh = palmH * fingerHeights[f]
                    drawLine(
                        color = palmColor,
                        start = Offset(fx, center.y - palmH * 0.08f),
                        end = Offset(fx, center.y - palmH * 0.08f - fh),
                        strokeWidth = 6.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Thumb pointing inward (left palm thumb on right, right palm thumb on left)
                drawLine(
                    color = palmColor,
                    start = Offset(center.x + dir * palmW * 0.36f, center.y + palmH * 0.25f),
                    end = Offset(center.x + dir * palmW * 0.64f, center.y - palmH * 0.04f),
                    strokeWidth = 6.8.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Inner glowing highlight dot on palm
                drawCircle(
                    color = if (isActive) ElectricBlue.copy(alpha = 0.6f) else DeepIndigoBg.copy(alpha = 0.35f),
                    radius = 5.dp.toPx(),
                    center = Offset(center.x, center.y + palmH * 0.22f)
                )
            }
        }

        Text(
            text = if (isAlreadyLocked) "ГОТОВО!" else label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isActive || isAlreadyLocked) OnDarkPrimary else OnDarkSecondary,
            fontSize = 12.sp
        )
    }
}
