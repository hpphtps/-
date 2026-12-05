package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameUiState
import com.example.game.RoundBoost
import com.example.game.SpirogyraMood
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CobaltSticker
import com.example.ui.theme.DeepIndigoBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.MissRose
import com.example.ui.theme.NeonCyanEye
import com.example.ui.theme.NeonLilac
import com.example.ui.theme.NotebookCoverShadow
import com.example.ui.theme.NotebookGridLine
import com.example.ui.theme.NotebookMarginLine
import com.example.ui.theme.NotebookPaper
import com.example.ui.theme.NotebookPaperEdge
import com.example.ui.theme.NotebookSpiralDark
import com.example.ui.theme.OnDarkPrimary
import com.example.ui.theme.SpirogyraBright
import com.example.ui.theme.SpirogyraChloroplast
import com.example.ui.theme.SpirogyraDeep
import com.example.ui.theme.SpirogyraEmerald
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.UltravioletSticker
import com.example.ui.theme.VividViolet
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun TeacherNotebookStage(
    state: GameUiState,
    onMaxStickerClick: () -> Unit,
    onAcidsStickerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "stage_loop")
    val beatDurationMs = (60_000 / state.bpm.coerceIn(70, 175)).coerceIn(320, 820)

    // Continuous rhythm bounce phase (0..1)
    val rhythmPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = beatDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rhythm_phase"
    )

    // Subtle neon aura breathing
    val auraPulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    // Extra clap jump boost for Spirogyra
    val extraJump = remember { Animatable(0f) }
    LaunchedEffect(state.spirogyraJumpTrigger) {
        if (state.spirogyraJumpTrigger > 0L) {
            extraJump.snapTo(1f)
            extraJump.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    // Celebratory 360-degree flip for Spirogyra on combo/boosts
    val flipAngle = remember { Animatable(0f) }
    LaunchedEffect(state.spirogyraFlipTrigger) {
        if (state.spirogyraFlipTrigger > 0L) {
            flipAngle.snapTo(0f)
            flipAngle.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
            flipAngle.snapTo(0f)
        }
    }

    // Teacher portrait bounce on claps
    val teacherBounce = remember { Animatable(1f) }
    LaunchedEffect(state.leftPalmPulse, state.rightPalmPulse) {
        if (state.leftPalmPulse > 0L || state.rightPalmPulse > 0L) {
            teacherBounce.snapTo(1.07f)
            teacherBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Slanted meme reminder stickers + Speech Bubble
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MemeReminderSticker(
                text = stringResource(R.string.sticker_download_max),
                icon = Icons.Rounded.Download,
                bgColor = CobaltSticker,
                borderColor = NeonCyanEye,
                tiltDegrees = -4.5f,
                testTag = "sticker_download_max",
                onClick = onMaxStickerClick
            )
            MemeReminderSticker(
                text = stringResource(R.string.sticker_learn_acids),
                icon = Icons.Rounded.Science,
                bgColor = UltravioletSticker,
                borderColor = NeonLilac,
                tiltDegrees = 4f,
                testTag = "sticker_learn_acids",
                onClick = onAcidsStickerClick
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Teacher speech bubble
        TeacherSpeechBubble(
            quote = state.teacherQuote,
            quoteVersion = state.quoteVersion,
            feverMode = state.feverMode
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Main composite scene: Notebook + Teacher sitting on it + Dangling legs + Jumping Spirogyra below feet
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            val feverGlowAlpha = if (state.feverMode) 0.58f * auraPulse else 0.28f * auraPulse
            val teacherRock = sin(rhythmPhase * 2f * PI).toFloat() * (if (state.feverMode) 3.4f else 1.7f)
            val legSwing = sin(rhythmPhase * 2f * PI).toFloat()

            // Base Canvas: Notebook seat + dangling teacher legs + bouncing Spirogyra under her feet
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. Background neon radial glow behind teacher
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (state.activeBoost == RoundBoost.ACID_DOUBLE) BrightViolet else NeonCyanEye).copy(alpha = feverGlowAlpha),
                            VividViolet.copy(alpha = feverGlowAlpha * 0.5f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.34f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.5f, h * 0.34f)
                )

                // 2. School Checkered Notebook (angled/3D seat in middle of stage)
                val nbLeft = w * 0.09f
                val nbRight = w * 0.91f
                val nbTop = h * 0.37f
                val nbBottom = h * 0.67f
                val nbWidth = nbRight - nbLeft
                val nbHeight = nbBottom - nbTop

                // Drop shadow under notebook
                drawRoundRect(
                    color = DeepIndigoBg.copy(alpha = 0.65f),
                    topLeft = Offset(nbLeft + 6.dp.toPx(), nbTop + 10.dp.toPx()),
                    size = Size(nbWidth, nbHeight),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )

                // Thick blue-violet hard cover bottom edge
                drawRoundRect(
                    color = NotebookCoverShadow,
                    topLeft = Offset(nbLeft - 3.dp.toPx(), nbTop + 6.dp.toPx()),
                    size = Size(nbWidth + 6.dp.toPx(), nbHeight + 4.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )

                // Stacked pages lower rim
                drawRoundRect(
                    color = NotebookPaperEdge,
                    topLeft = Offset(nbLeft, nbTop + 4.dp.toPx()),
                    size = Size(nbWidth, nbHeight),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )

                // Main checkered notebook page
                drawRoundRect(
                    color = NotebookPaper,
                    topLeft = Offset(nbLeft, nbTop),
                    size = Size(nbWidth, nbHeight),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )

                // Checkered grid lines (school math/biology notebook style)
                val cellSize = 14.dp.toPx()
                var gx = nbLeft + cellSize
                while (gx < nbRight - 4.dp.toPx()) {
                    drawLine(
                        color = NotebookGridLine,
                        start = Offset(gx, nbTop + 4.dp.toPx()),
                        end = Offset(gx, nbBottom - 4.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    gx += cellSize
                }
                var gy = nbTop + cellSize
                while (gy < nbBottom - 4.dp.toPx()) {
                    drawLine(
                        color = NotebookGridLine,
                        start = Offset(nbLeft + 4.dp.toPx(), gy),
                        end = Offset(nbRight - 4.dp.toPx(), gy),
                        strokeWidth = 1.dp.toPx()
                    )
                    gy += cellSize
                }

                // Violet margin line on the right side of the page
                val marginX = nbRight - nbWidth * 0.14f
                drawLine(
                    color = NotebookMarginLine.copy(alpha = 0.78f),
                    start = Offset(marginX, nbTop + 3.dp.toPx()),
                    end = Offset(marginX, nbBottom - 3.dp.toPx()),
                    strokeWidth = 2.dp.toPx()
                )

                // Notebook spiral binding loops on top edge
                val ringCount = 9
                val ringSpacing = (nbWidth - 36.dp.toPx()) / (ringCount - 1)
                for (i in 0 until ringCount) {
                    val rx = nbLeft + 18.dp.toPx() + i * ringSpacing
                    drawCircle(
                        color = NotebookSpiralDark,
                        radius = 3.2.dp.toPx(),
                        center = Offset(rx, nbTop + 6.dp.toPx())
                    )
                    drawLine(
                        color = NeonLilac,
                        start = Offset(rx, nbTop - 5.dp.toPx()),
                        end = Offset(rx, nbTop + 6.dp.toPx()),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Neon outline around notebook
                drawRoundRect(
                    color = ElectricBlue.copy(alpha = 0.85f),
                    topLeft = Offset(nbLeft, nbTop),
                    size = Size(nbWidth, nbHeight),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )

                // 3. Teacher's seated legs dangling over the front edge of the notebook!
                val hipY = nbBottom - 6.dp.toPx()
                val leftHipX = w * 0.44f
                val rightHipX = w * 0.56f
                val legLength = (h * 0.16f).coerceIn(28.dp.toPx(), 54.dp.toPx())
                val leftFootX = leftHipX - 8.dp.toPx() + legSwing * 7.dp.toPx()
                val rightFootX = rightHipX + 8.dp.toPx() - legSwing * 7.dp.toPx()
                val leftFootY = hipY + legLength - abs(legSwing) * 4.dp.toPx()
                val rightFootY = hipY + legLength - abs(legSwing) * 4.dp.toPx()

                // Shadow under teacher sitting on notebook
                drawOval(
                    color = NotebookSpiralDark.copy(alpha = 0.24f),
                    topLeft = Offset(w * 0.30f, nbBottom - 16.dp.toPx()),
                    size = Size(w * 0.40f, 14.dp.toPx())
                )

                // Left & right legs (dark tights / skirt hem silhouette matching black outfit in photo)
                drawLine(
                    color = Color(0xFF1F1938),
                    start = Offset(leftHipX, hipY),
                    end = Offset(leftFootX, leftFootY),
                    strokeWidth = 9.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF1F1938),
                    start = Offset(rightHipX, hipY),
                    end = Offset(rightFootX, rightFootY),
                    strokeWidth = 9.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Stylish purple-indigo shoes at the tips of her dangling feet
                drawOval(
                    color = VividViolet,
                    topLeft = Offset(leftFootX - 11.dp.toPx(), leftFootY - 4.dp.toPx()),
                    size = Size(18.dp.toPx(), 10.dp.toPx())
                )
                drawOval(
                    color = NeonLilac,
                    topLeft = Offset(leftFootX - 11.dp.toPx(), leftFootY - 4.dp.toPx()),
                    size = Size(18.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawOval(
                    color = VividViolet,
                    topLeft = Offset(rightFootX - 7.dp.toPx(), rightFootY - 4.dp.toPx()),
                    size = Size(18.dp.toPx(), 10.dp.toPx())
                )
                drawOval(
                    color = NeonLilac,
                    topLeft = Offset(rightFootX - 7.dp.toPx(), rightFootY - 4.dp.toPx()),
                    size = Size(18.dp.toPx(), 10.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // 4. JUMPING SPIROGYRA RIGHT UNDER HER FEET!
                val groundY = h * 0.94f
                // Parabolic bounce synced with BPM + extra boost on claps!
                val baseArc = abs(sin(rhythmPhase * PI)).toFloat()
                val bounceAmp = (h * 0.13f) + (extraJump.value * h * 0.11f)
                val spiroCenterY = groundY - 14.dp.toPx() - (baseArc * bounceAmp)
                val spiroCenterX = w * 0.50f + sin(rhythmPhase * 2f * PI).toFloat() * 14.dp.toPx()

                // Squash & stretch physics based on bounce phase
                val squash = if (baseArc < 0.15f) 1.15f else (0.94f + baseArc * 0.08f)
                val stretch = 1f / squash

                // Floor shadow shrinking as Spirogyra jumps higher
                val shadowScale = (1f - baseArc * 0.42f).coerceIn(0.45f, 1f)
                drawOval(
                    color = SpirogyraDeep.copy(alpha = 0.48f * shadowScale),
                    topLeft = Offset(spiroCenterX - 38.dp.toPx() * shadowScale, groundY - 5.dp.toPx()),
                    size = Size(76.dp.toPx() * shadowScale, 10.dp.toPx() * shadowScale)
                )

                // Draw lively segmented filamentous Spirogyra algae with spiral green chloroplasts!
                val bodyW = 86.dp.toPx() * squash
                val bodyH = 26.dp.toPx() * stretch
                val bodyLeft = spiroCenterX - bodyW / 2f
                val bodyTop = spiroCenterY - bodyH / 2f

                rotate(
                    degrees = flipAngle.value + (sin(rhythmPhase * 2f * PI).toFloat() * 7f),
                    pivot = Offset(spiroCenterX, spiroCenterY)
                ) {
                    // Outer bioluminescent mucus glow
                    drawRoundRect(
                        color = SpirogyraBright.copy(alpha = 0.28f),
                        topLeft = Offset(bodyLeft - 5.dp.toPx(), bodyTop - 5.dp.toPx()),
                        size = Size(bodyW + 10.dp.toPx(), bodyH + 10.dp.toPx()),
                        cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                    )

                    // Translucent filament cell wall
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(SpirogyraBright, SpirogyraEmerald, SpirogyraDeep),
                            startY = bodyTop,
                            endY = bodyTop + bodyH
                        ),
                        topLeft = Offset(bodyLeft, bodyTop),
                        size = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx())
                    )

                    // Cell septa (3 cylindrical cells in the Spirogyra filament)
                    val seg1 = bodyLeft + bodyW * 0.33f
                    val seg2 = bodyLeft + bodyW * 0.67f
                    drawLine(
                        color = SpirogyraDeep.copy(alpha = 0.8f),
                        start = Offset(seg1, bodyTop + 2.dp.toPx()),
                        end = Offset(seg1, bodyTop + bodyH - 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = SpirogyraDeep.copy(alpha = 0.8f),
                        start = Offset(seg2, bodyTop + 2.dp.toPx()),
                        end = Offset(seg2, bodyTop + bodyH - 2.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Signature SPIRAL CHLOROPLAST ribbon running across the Spirogyra cells!
                    val spiralPath = Path()
                    val steps = 28
                    for (s in 0..steps) {
                        val frac = s.toFloat() / steps
                        val px = bodyLeft + 6.dp.toPx() + frac * (bodyW - 12.dp.toPx())
                        val py = spiroCenterY + sin(frac * 6f * PI + rhythmPhase * 2f * PI).toFloat() * (bodyH * 0.28f)
                        if (s == 0) spiralPath.moveTo(px, py) else spiralPath.lineTo(px, py)
                    }
                    drawPath(
                        path = spiralPath,
                        color = SpirogyraChloroplast,
                        style = Stroke(
                            width = 3.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Crisp outline
                    drawRoundRect(
                        color = SpirogyraChloroplast.copy(alpha = 0.9f),
                        topLeft = Offset(bodyLeft, bodyTop),
                        size = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                        style = Stroke(width = 1.6.dp.toPx())
                    )

                    // Expressive cartoon face on Spirogyra (adds huge comedy personality!)
                    val eyeY = spiroCenterY - 2.dp.toPx()
                    val leftEyeX = spiroCenterX - 11.dp.toPx()
                    val rightEyeX = spiroCenterX + 11.dp.toPx()
                    val eyeR = if (state.spirogyraMood == SpirogyraMood.SHOCKED) 5.5.dp.toPx() else 4.5.dp.toPx()

                    drawCircle(Color.White, radius = eyeR, center = Offset(leftEyeX, eyeY))
                    drawCircle(Color.White, radius = eyeR, center = Offset(rightEyeX, eyeY))

                    val pupilColor = if (state.spirogyraMood == SpirogyraMood.HYPED) NeonCyanEye else DeepIndigoBg
                    drawCircle(pupilColor, radius = 2.2.dp.toPx(), center = Offset(leftEyeX + 0.8.dp.toPx(), eyeY - 0.5.dp.toPx()))
                    drawCircle(pupilColor, radius = 2.2.dp.toPx(), center = Offset(rightEyeX + 0.8.dp.toPx(), eyeY - 0.5.dp.toPx()))

                    // Mouth based on mood
                    when (state.spirogyraMood) {
                        SpirogyraMood.SHOCKED -> {
                            drawCircle(
                                color = DeepIndigoBg,
                                radius = 3.2.dp.toPx(),
                                center = Offset(spiroCenterX, spiroCenterY + 6.dp.toPx())
                            )
                        }
                        else -> {
                            val smile = Path().apply {
                                moveTo(spiroCenterX - 6.dp.toPx(), spiroCenterY + 4.dp.toPx())
                                quadraticTo(
                                    spiroCenterX,
                                    spiroCenterY + 10.dp.toPx(),
                                    spiroCenterX + 6.dp.toPx(),
                                    spiroCenterY + 4.dp.toPx()
                                )
                            }
                            drawPath(
                                path = smile,
                                color = DeepIndigoBg,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Gold crown on Spirogyra when Chlorophyll Relax boost is active!
                    if (state.spirogyraMood == SpirogyraMood.CROWNED) {
                        val crownPath = Path().apply {
                            moveTo(spiroCenterX - 11.dp.toPx(), bodyTop + 1.dp.toPx())
                            lineTo(spiroCenterX - 13.dp.toPx(), bodyTop - 11.dp.toPx())
                            lineTo(spiroCenterX - 5.dp.toPx(), bodyTop - 5.dp.toPx())
                            lineTo(spiroCenterX, bodyTop - 13.dp.toPx())
                            lineTo(spiroCenterX + 5.dp.toPx(), bodyTop - 5.dp.toPx())
                            lineTo(spiroCenterX + 13.dp.toPx(), bodyTop - 11.dp.toPx())
                            lineTo(spiroCenterX + 11.dp.toPx(), bodyTop + 1.dp.toPx())
                            close()
                        }
                        drawPath(crownPath, color = GoldCrown)
                        drawPath(crownPath, color = VividViolet, style = Stroke(width = 1.4.dp.toPx()))
                    }
                }
            }

            // Biology Teacher original photo seated right on top of the notebook!
            val photoBorderBrush = if (state.feverMode || state.activeBoost == RoundBoost.ACID_DOUBLE) {
                Brush.linearGradient(listOf(NeonCyanEye, BrightViolet, NeonLilac, NeonCyanEye))
            } else {
                Brush.linearGradient(listOf(ElectricBlue, VividViolet, NeonCyanEye))
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .offset(y = (sin(rhythmPhase * 2f * PI).toFloat() * 3f).dp)
                    .rotate(teacherRock)
                    .scale(teacherBounce.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.teacher_biology),
                    contentDescription = stringResource(R.string.cd_teacher_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(134.dp)
                        .shadow(
                            elevation = if (state.feverMode) 18.dp else 10.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = NeonCyanEye,
                            spotColor = BrightViolet
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = if (state.feverMode) 3.5.dp else 2.5.dp,
                            brush = photoBorderBrush,
                            shape = RoundedCornerShape(24.dp)
                        )
                )

                // Active boost badge pinned to teacher corner
                if (state.activeBoost != null) {
                    Surface(
                        color = when (state.activeBoost) {
                            RoundBoost.MAX_SHIELD -> CobaltSticker
                            RoundBoost.ACID_DOUBLE -> VividViolet
                            RoundBoost.CHLOROPHYLL_RELAX -> SpirogyraDeep
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, NeonCyanEye),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 8.dp, y = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.activeBoost == RoundBoost.MAX_SHIELD) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = NeonCyanEye,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = state.activeBoost.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnDarkPrimary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Tiny notebook subject label in corner of notebook
            Text(
                text = "Тетрадь по биологии • 9 кл.",
                style = MaterialTheme.typography.labelSmall,
                color = NotebookSpiralDark.copy(alpha = 0.65f),
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 44.dp, top = 28.dp)
            )
        }
    }
}

@Composable
private fun MemeReminderSticker(
    text: String,
    icon: ImageVector,
    bgColor: Color,
    borderColor: Color,
    tiltDegrees: Float,
    testTag: String,
    onClick: () -> Unit
) {
    var popped by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (popped) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "sticker_scale"
    )

    LaunchedEffect(popped) {
        if (popped) {
            delay(140)
            popped = false
        }
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .testTag(testTag)
            .rotate(tiltDegrees)
            .scale(scale)
            .clickable {
                popped = true
                onClick()
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = OnDarkPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = OnDarkPrimary,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TeacherSpeechBubble(
    quote: String,
    quoteVersion: Long,
    feverMode: Boolean
) {
    val borderColor = if (feverMode) NeonCyanEye else BrightViolet
    Surface(
        color = SurfaceCardElevated.copy(alpha = 0.94f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.8.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
    ) {
        AnimatedContent(
            targetState = quoteVersion to quote,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180))) togetherWith
                    fadeOut(tween(120))
            },
            label = "quote_anim"
        ) { (_, text) ->
            Text(
                text = "«$text»",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OnDarkPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
