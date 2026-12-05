package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GamePhase
import com.example.game.GameUiState
import com.example.game.QuizAndQuotesBank
import com.example.game.QuizQuestion
import com.example.game.RoundBoost
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CobaltSticker
import com.example.ui.theme.DeepIndigoBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.GoodHitAmber
import com.example.ui.theme.MissRose
import com.example.ui.theme.NeonCyanEye
import com.example.ui.theme.NeonLilac
import com.example.ui.theme.OnDarkPrimary
import com.example.ui.theme.OnDarkSecondary
import com.example.ui.theme.SpirogyraBright
import com.example.ui.theme.SpirogyraDeep
import com.example.ui.theme.SpirogyraEmerald
import com.example.ui.theme.SurfaceCardBorder
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.VividViolet

@Composable
fun GameTopHud(
    state: GameUiState,
    onToggleSound: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Score + Round chip
            Surface(
                color = SurfaceCardElevated.copy(alpha = 0.92f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, ElectricBlue)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "РАУНД ${state.round} • ${state.bpm} BPM",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyanEye,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "${state.score}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnDarkPrimary
                        )
                    }
                    if (state.combo >= 2) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            color = if (state.feverMode) VividViolet else ElectricBlue,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "x${state.multiplier} (${state.combo})",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnDarkPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Hearts + Shield + Controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (state.phase != GamePhase.READY) {
                    Row(
                        modifier = Modifier.padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until state.maxLives) {
                            val filled = i < state.lives
                            Icon(
                                imageVector = if (filled) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_life_heart),
                                tint = if (filled) MissRose else OnDarkSecondary.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (state.shieldCharges > 0) {
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Щит Макса активен",
                                tint = NeonCyanEye,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = stringResource(
                            if (state.soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                        ),
                        tint = if (state.soundEnabled) NeonCyanEye else OnDarkSecondary
                    )
                }

                if (state.phase == GamePhase.PLAYING) {
                    IconButton(
                        onClick = onPauseClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.cd_pause),
                            tint = OnDarkPrimary
                        )
                    }
                }
            }
        }

        // Round progress bar during active play
        if (state.phase == GamePhase.PLAYING) {
            Spacer(modifier = Modifier.height(6.dp))
            val fraction = (state.clapsCompletedInRound.toFloat() / state.clapsRequiredInRound.coerceAtLeast(1))
                .coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (state.feverMode) NeonCyanEye else BrightViolet,
                trackColor = SurfaceCardElevated
            )
        }
    }
}

@Composable
fun ReadyStartPanel(
    bestScore: Int,
    bestCombo: Int,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceCardDark.copy(alpha = 0.94f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.8.dp, SurfaceCardBorder),
        shadowElevation = 10.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ЛАДУШКИ: БИОЛОГИЯ",
                style = MaterialTheme.typography.headlineMedium,
                color = OnDarkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Жми на ладошку, когда кольцо зелёное • Между раундами выбивай бусты вопросами 9 класса!",
                style = MaterialTheme.typography.bodyMedium,
                color = OnDarkSecondary,
                textAlign = TextAlign.Center
            )

            if (bestScore > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatMiniPill(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "РЕКОРД: $bestScore",
                        tint = GoldCrown
                    )
                    StatMiniPill(
                        icon = Icons.Rounded.Bolt,
                        label = "КОМБО: $bestCombo",
                        tint = NeonCyanEye
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onStartClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_game_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = OnDarkPrimary
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(ElectricBlue, VividViolet, BrightViolet)
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_play),
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BoostSelectOverlay(
    roundCompleted: Int,
    onSelectBoost: (RoundBoost) -> Unit,
    onSkipBoost: () -> Unit
) {
    OverlayBackdrop {
        Surface(
            color = SurfaceCardDark,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, BrightViolet),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = SpirogyraDeep,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "РАУНД $roundCompleted ПРОЙДЕН!",
                        style = MaterialTheme.typography.labelLarge,
                        color = SpirogyraBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "ВЫБЕРИ БУСТ НА РАУНД ${roundCompleted + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    color = OnDarkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Чтобы активировать буст, ответь на 1 школьный вопрос 9 класса (кислоты или камеры сердца)!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                RoundBoost.entries.forEach { boost ->
                    BoostChoiceCard(
                        boost = boost,
                        onClick = { onSelectBoost(boost) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                TextButton(
                    onClick = onSkipBoost,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("skip_boost_button")
                ) {
                    Text(
                        text = stringResource(R.string.btn_skip_boost),
                        style = MaterialTheme.typography.labelLarge,
                        color = OnDarkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun BoostChoiceCard(
    boost: RoundBoost,
    onClick: () -> Unit
) {
    val (accent, icon) = when (boost) {
        RoundBoost.MAX_SHIELD -> CobaltSticker to Icons.Rounded.Shield
        RoundBoost.ACID_DOUBLE -> VividViolet to Icons.Rounded.Science
        RoundBoost.CHLOROPHYLL_RELAX -> SpirogyraEmerald to Icons.Rounded.AutoAwesome
    }

    Surface(
        color = SurfaceCardElevated,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.8.dp, accent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boost_card_${boost.name.lowercase()}")
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accent.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = boost.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = OnDarkPrimary,
                        fontSize = 16.sp
                    )
                    Surface(
                        color = accent.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = boost.memeTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnDarkPrimary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = boost.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun BoostQuizOverlay(
    boost: RoundBoost,
    quiz: QuizQuestion,
    selectedOption: Int?,
    quizPassed: Boolean?,
    teacherQuote: String,
    nextRoundNumber: Int,
    onAnswerClick: (Int) -> Unit,
    onContinueClick: () -> Unit
) {
    OverlayBackdrop {
        Surface(
            color = SurfaceCardDark,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(
                width = 2.dp,
                color = when (quizPassed) {
                    true -> SpirogyraBright
                    false -> MissRose
                    null -> NeonCyanEye
                }
            ),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ElectricBlue.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = quiz.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyanEye,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = VividViolet.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "БУСТ: ${boost.badge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonLilac,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = quiz.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnDarkPrimary,
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    lineHeight = 23.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                val letters = listOf("А", "Б", "В", "Г")
                quiz.options.forEachIndexed { index, optionText ->
                    val answered = selectedOption != null
                    val isCorrectOption = index == quiz.correctIndex
                    val isSelected = index == selectedOption

                    val bgColor = when {
                        !answered -> SurfaceCardElevated
                        isCorrectOption -> SpirogyraDeep
                        isSelected && !isCorrectOption -> MissRose.copy(alpha = 0.45f)
                        else -> SurfaceCardElevated.copy(alpha = 0.55f)
                    }
                    val borderColor = when {
                        !answered -> SurfaceCardBorder
                        isCorrectOption -> SpirogyraBright
                        isSelected && !isCorrectOption -> MissRose
                        else -> SurfaceCardBorder.copy(alpha = 0.35f)
                    }

                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.8.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("quiz_option_$index")
                            .clickable(enabled = !answered) { onAnswerClick(index) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        color = if (answered && isCorrectOption) SpirogyraBright else ElectricBlue,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letters.getOrElse(index) { "${index + 1}" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (answered && isCorrectOption) DeepIndigoBg else OnDarkPrimary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnDarkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (answered && isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SpirogyraBright,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else if (answered && isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = MissRose,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                if (selectedOption != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = if (quizPassed == true) SpirogyraDeep.copy(alpha = 0.55f) else MissRose.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (quizPassed == true) SpirogyraBright else MissRose
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (quizPassed == true) "БУСТ «${boost.title}» АКТИВИРОВАН! +200" else "БУСТ СГОРЕЛ!",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (quizPassed == true) SpirogyraBright else MissRose
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "«$teacherQuote»",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnDarkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onContinueClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_continue_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (quizPassed == true) SpirogyraEmerald else VividViolet,
                            contentColor = OnDarkPrimary
                        )
                    ) {
                        Text(
                            text = "ПОГНАЛИ В РАУНД $nextRoundNumber!",
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 17.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    soundEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit
) {
    OverlayBackdrop {
        Surface(
            color = SurfaceCardDark,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, ElectricBlue),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ПЕРЕМЕНА (ПАУЗА)",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnDarkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Пока пауза — успей скачать Макс и повторить кислоты!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text(
                        text = stringResource(R.string.btn_resume),
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pause_sound_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, SurfaceCardBorder)
                ) {
                    Text(
                        text = if (soundEnabled) "ЗВУК: ВКЛЮЧЁН" else "ЗВУК: ВЫКЛЮЧЕН",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyanEye
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("pause_restart_button")
                ) {
                    Text(
                        text = stringResource(R.string.btn_restart),
                        style = MaterialTheme.typography.labelLarge,
                        color = OnDarkSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun DiaryGameOverOverlay(
    state: GameUiState,
    onPlayAgain: () -> Unit
) {
    val report = QuizAndQuotesBank.buildDiaryReport(
        score = state.score,
        round = state.round,
        boostsActivated = state.boostsActivated
    )
    val gradeColor = when (report.grade) {
        "5+", "5" -> SpirogyraBright
        "4" -> NeonCyanEye
        "3" -> GoodHitAmber
        else -> MissRose
    }

    OverlayBackdrop {
        Surface(
            color = SurfaceCardDark,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.2.dp, BrightViolet),
            shadowElevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ШКОЛЬНЫЙ ДНЕВНИК",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonLilac,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Giant stamped school grade
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .background(gradeColor.copy(alpha = 0.18f), CircleShape)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = report.grade,
                        style = MaterialTheme.typography.displayLarge,
                        color = gradeColor,
                        fontSize = 44.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = report.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnDarkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "«${report.teacherComment}»",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnDarkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Stats grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiaryStatBox("СЧЁТ", "${state.score}", Modifier.weight(1f))
                    DiaryStatBox("РЕКОРД", "${state.bestScore}", Modifier.weight(1f), highlight = true)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiaryStatBox("РАУНД", "${state.round}", Modifier.weight(1f))
                    DiaryStatBox("КОМБО", "${state.maxCombo}", Modifier.weight(1f))
                    DiaryStatBox("БУСТЫ", "${state.boostsActivated}", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = CobaltSticker.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, NeonCyanEye.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ДОМАШКА: СКАЧАЙ МАКС И УЧИ КИСЛОТЫ!",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyanEye,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_again_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = OnDarkPrimary
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(ElectricBlue, VividViolet, BrightViolet)
                                ),
                                shape = RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_play_again),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiaryStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        color = SurfaceCardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, if (highlight) GoldCrown.copy(alpha = 0.7f) else SurfaceCardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnDarkSecondary,
                fontSize = 10.sp
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = if (highlight) GoldCrown else OnDarkPrimary
            )
        }
    }
}

@Composable
private fun StatMiniPill(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Surface(
        color = SurfaceCardElevated,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnDarkPrimary
            )
        }
    }
}

@Composable
private fun OverlayBackdrop(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepIndigoBg.copy(alpha = 0.78f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
