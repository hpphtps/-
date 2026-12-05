package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GamePhase
import com.example.game.GameViewModel
import com.example.ui.components.BoostQuizOverlay
import com.example.ui.components.BoostSelectOverlay
import com.example.ui.components.ClapControlsZone
import com.example.ui.components.DiaryGameOverOverlay
import com.example.ui.components.GameTopHud
import com.example.ui.components.PauseOverlay
import com.example.ui.components.ReadyStartPanel
import com.example.ui.components.TeacherNotebookStage
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.DeepIndigoBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.NeonCyanEye
import com.example.ui.theme.RoyalIndigoMid
import com.example.ui.theme.VividViolet
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LadushkiGameScreen(
    gameViewModel: GameViewModel = viewModel()
) {
    val state by gameViewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Auto-pause when user backgrounds the app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                gameViewModel.pauseGame()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // System back button pauses active round or resumes from pause
    BackHandler(enabled = state.phase == GamePhase.PLAYING || state.phase == GamePhase.PAUSED) {
        if (state.phase == GamePhase.PLAYING) {
            gameViewModel.pauseGame()
        } else {
            gameViewModel.resumeGame()
        }
    }

    // Comedic micro-shake on miss or wrong quiz answer
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.screenShakeTrigger) {
        if (state.screenShakeTrigger > 0L) {
            val sequence = listOf(-14f, 12f, -9f, 7f, -4f, 0f)
            for (target in sequence) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 36))
            }
        }
    }

    val bgTransition = rememberInfiniteTransition(label = "bg_orbs")
    val drift by bgTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_drift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DeepIndigoBg,
                        RoyalIndigoMid,
                        ElectricIndigo,
                        Color(0xFF211457),
                        DeepIndigoBg
                    )
                )
            )
    ) {
        // Atmospheric animated blue-violet neon bokeh orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val feverBoost = if (state.feverMode) 1.55f else 1f
            val wave1 = sin(drift * 2f * PI).toFloat()
            val wave2 = sin((drift + 0.35f) * 2f * PI).toFloat()

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VividViolet.copy(alpha = 0.24f * feverBoost),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f + wave1 * 22.dp.toPx(), h * 0.20f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.16f + wave1 * 22.dp.toPx(), h * 0.20f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = 0.26f * feverBoost),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f + wave2 * 24.dp.toPx(), h * 0.62f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.85f + wave2 * 24.dp.toPx(), h * 0.62f)
            )
            if (state.feverMode) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyanEye.copy(alpha = 0.18f),
                            BrightViolet.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.44f),
                        radius = w * 0.7f
                    ),
                    radius = w * 0.7f,
                    center = Offset(w * 0.5f, h * 0.44f)
                )
            }
        }

        // Main adaptive game column respecting notches & system bars
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameTopHud(
                state = state,
                onToggleSound = gameViewModel::toggleSound,
                onPauseClick = gameViewModel::pauseGame
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Central interactive stage: Teacher on checkered notebook + jumping Spirogyra + stickers
            TeacherNotebookStage(
                state = state,
                onMaxStickerClick = { gameViewModel.onStickerTapped(isMaxSticker = true) },
                onAcidsStickerClick = { gameViewModel.onStickerTapped(isMaxSticker = false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom area: Start panel on READY, Clapping Pads during game
            when (state.phase) {
                GamePhase.READY -> {
                    ReadyStartPanel(
                        bestScore = state.bestScore,
                        bestCombo = state.bestEverCombo,
                        onStartClick = gameViewModel::startNewGame,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                else -> {
                    ClapControlsZone(
                        state = state,
                        onLeftPalmPressed = { gameViewModel.onPalmPressed(isLeft = true) },
                        onRightPalmPressed = { gameViewModel.onPalmPressed(isLeft = false) },
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
        }

        // Full-screen phase overlays (respecting navigation bar insets)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            when (state.phase) {
                GamePhase.BOOST_SELECT -> {
                    BoostSelectOverlay(
                        roundCompleted = state.round,
                        onSelectBoost = gameViewModel::selectBoostForQuiz,
                        onSkipBoost = gameViewModel::skipBoostAndContinue
                    )
                }
                GamePhase.BOOST_QUIZ -> {
                    val boost = state.selectedBoostForQuiz
                    val quiz = state.currentQuiz
                    if (boost != null && quiz != null) {
                        BoostQuizOverlay(
                            boost = boost,
                            quiz = quiz,
                            selectedOption = state.selectedQuizOption,
                            quizPassed = state.quizPassed,
                            teacherQuote = state.teacherQuote,
                            nextRoundNumber = state.round + 1,
                            onAnswerClick = gameViewModel::submitQuizAnswer,
                            onContinueClick = gameViewModel::proceedAfterQuiz
                        )
                    }
                }
                GamePhase.PAUSED -> {
                    PauseOverlay(
                        soundEnabled = state.soundEnabled,
                        onResume = gameViewModel::resumeGame,
                        onRestart = gameViewModel::startNewGame,
                        onToggleSound = gameViewModel::toggleSound
                    )
                }
                GamePhase.GAME_OVER -> {
                    DiaryGameOverOverlay(
                        state = state,
                        onPlayAgain = gameViewModel::startNewGame
                    )
                }
                else -> Unit
            }
        }
    }
}
