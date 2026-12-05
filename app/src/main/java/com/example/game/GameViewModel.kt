package com.example.game

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GamePreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = GamePreferencesRepository(application.applicationContext)
    private val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var loopJob: Job? = null
    private var beatIdCounter = 1L
    private var feedbackIdCounter = 1L
    private var eventCounter = 1L

    private var beatDurationMs: Float = 1360f
    private var beatElapsedMs: Float = 0f
    private var interBeatPauseMs: Float = 0f

    private var shuffledQuestions: MutableList<QuizQuestion> = mutableListOf()
    private var lastTarget: ClapTarget? = null
    private var sameSideStreak = 0

    init {
        viewModelScope.launch {
            prefsRepo.statsFlow.collect { stored ->
                soundEngine.enabled = stored.soundEnabled
                _uiState.update { state ->
                    state.copy(
                        bestScore = maxOf(state.bestScore, stored.bestScore),
                        bestEverCombo = maxOf(state.bestEverCombo, stored.bestCombo),
                        soundEnabled = stored.soundEnabled
                    )
                }
            }
        }
    }

    fun startNewGame() {
        loopJob?.cancel()
        shuffledQuestions = QuizAndQuotesBank.questions.shuffled().toMutableList()
        lastTarget = null
        sameSideStreak = 0

        val startBpm = 88
        beatDurationMs = bpmToBeatWindowMs(startBpm)
        beatElapsedMs = 0f
        interBeatPauseMs = 420f

        _uiState.update { prev ->
            prev.copy(
                phase = GamePhase.PLAYING,
                round = 1,
                clapsCompletedInRound = 0,
                clapsRequiredInRound = clapsForRound(1),
                score = 0,
                combo = 0,
                maxCombo = 0,
                multiplier = 1,
                bpm = startBpm,
                lives = prev.maxLives,
                activeBeat = null,
                activeBoost = null,
                shieldCharges = 0,
                selectedBoostForQuiz = null,
                currentQuiz = null,
                selectedQuizOption = null,
                quizPassed = null,
                boostsActivated = 0,
                quizzesAnsweredCorrectly = 0,
                quizzesTotal = 0,
                teacherQuote = "Раунд 1! Погнали в ладушки — не промахивайся!",
                quoteVersion = ++eventCounter,
                spirogyraMood = SpirogyraMood.HAPPY,
                hitFeedback = null,
                feverMode = false
            )
        }
        soundEngine.playSpirogyraBoing()
        startGameLoop()
    }

    fun pauseGame() {
        val current = _uiState.value
        if (current.phase == GamePhase.PLAYING) {
            loopJob?.cancel()
            _uiState.update { it.copy(phase = GamePhase.PAUSED) }
        }
    }

    fun resumeGame() {
        val current = _uiState.value
        if (current.phase == GamePhase.PAUSED) {
            _uiState.update { it.copy(phase = GamePhase.PLAYING) }
            startGameLoop()
        }
    }

    fun toggleSound() {
        val newValue = !_uiState.value.soundEnabled
        soundEngine.enabled = newValue
        _uiState.update { it.copy(soundEnabled = newValue) }
        if (newValue) {
            soundEngine.playStickerPop()
        }
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(newValue)
        }
    }

    fun onStickerTapped(isMaxSticker: Boolean) {
        soundEngine.playStickerPop()
        val quote = if (isMaxSticker) {
            QuizAndQuotesBank.maxStickerQuotes.random()
        } else {
            QuizAndQuotesBank.acidsStickerQuotes.random()
        }
        _uiState.update {
            it.copy(
                teacherQuote = quote,
                quoteVersion = ++eventCounter,
                spirogyraJumpTrigger = ++eventCounter
            )
        }
    }

    fun onPalmPressed(isLeft: Boolean) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING) return

        // Pulse visual palm regardless
        _uiState.update {
            if (isLeft) it.copy(leftPalmPulse = ++eventCounter)
            else it.copy(rightPalmPulse = ++eventCounter)
        }

        val beat = state.activeBeat ?: return
        if (beat.resolved) return

        val relaxActive = state.activeBoost == RoundBoost.CHLOROPHYLL_RELAX
        val earliestHittable = if (relaxActive) 0.52f else 0.62f

        // Check wrong side for single-hand targets
        val wrongSide = (beat.target == ClapTarget.LEFT && !isLeft) ||
            (beat.target == ClapTarget.RIGHT && isLeft)

        if (wrongSide || beat.progress < earliestHittable) {
            handleMiss(side = if (isLeft) ClapTarget.LEFT else ClapTarget.RIGHT, reasonWrongHand = wrongSide)
            return
        }

        when (beat.target) {
            ClapTarget.LEFT, ClapTarget.RIGHT -> {
                resolveSuccessfulHit(beat, beat.target)
            }
            ClapTarget.BOTH -> {
                val updatedBeat = beat.copy(
                    leftDone = beat.leftDone || isLeft,
                    rightDone = beat.rightDone || !isLeft
                )
                if (updatedBeat.leftDone && updatedBeat.rightDone) {
                    resolveSuccessfulHit(updatedBeat, ClapTarget.BOTH)
                } else {
                    // First palm of double-clap landed; wait briefly for second palm (supports single-finger & multitouch!)
                    soundEngine.playStickerPop()
                    _uiState.update { it.copy(activeBeat = updatedBeat) }
                }
            }
        }
    }

    private fun resolveSuccessfulHit(beat: ActiveBeat, side: ClapTarget) {
        val state = _uiState.value
        val relaxActive = state.activeBoost == RoundBoost.CHLOROPHYLL_RELAX
        val perfectHalfWidth = if (relaxActive) 0.22f else 0.15f
        val distance = abs(beat.progress - 1.0f)
        val isPerfect = distance <= perfectHalfWidth

        val newCombo = state.combo + 1
        val newMaxCombo = maxOf(state.maxCombo, newCombo)
        val newMultiplier = when {
            newCombo >= 15 -> 5
            newCombo >= 10 -> 4
            newCombo >= 6 -> 3
            newCombo >= 3 -> 2
            else -> 1
        }
        val basePoints = if (isPerfect) 100 else 55
        val doubleMult = if (state.activeBoost == RoundBoost.ACID_DOUBLE) 2 else 1
        val earned = basePoints * newMultiplier * doubleMult
        val newScore = state.score + earned
        val newBestScore = maxOf(state.bestScore, newScore)
        val newBestCombo = maxOf(state.bestEverCombo, newMaxCombo)

        val clapsDone = state.clapsCompletedInRound + 1
        val fever = newCombo >= 5 || state.activeBoost == RoundBoost.ACID_DOUBLE

        // Gently accelerate within the round every 4 successful claps
        val targetBpm = (state.bpm + if (clapsDone % 4 == 0) 3 else 0).coerceAtMost(168)
        beatDurationMs = bpmToBeatWindowMs(targetBpm)

        val label = when {
            side == ClapTarget.BOTH && isPerfect -> "ЛАДУШКИ! ИДЕАЛЬНО!"
            isPerfect && state.activeBoost == RoundBoost.ACID_DOUBLE -> "КИСЛОТНЫЙ ×2!"
            isPerfect -> "ИДЕАЛЬНО!"
            else -> "ХОРОШО!"
        }

        val shouldUpdateQuote = clapsDone % 3 == 0 || newCombo == 5 || newCombo == 10
        val newQuote = if (shouldUpdateQuote) {
            when {
                fever -> QuizAndQuotesBank.feverQuotes.random()
                isPerfect -> QuizAndQuotesBank.perfectQuotes.random()
                else -> QuizAndQuotesBank.goodQuotes.random()
            }
        } else {
            state.teacherQuote
        }

        val mood = when {
            state.activeBoost == RoundBoost.CHLOROPHYLL_RELAX -> SpirogyraMood.CROWNED
            fever -> SpirogyraMood.HYPED
            else -> SpirogyraMood.HAPPY
        }

        soundEngine.playClap(
            isDouble = side == ClapTarget.BOTH,
            isPerfect = isPerfect,
            combo = newCombo
        )
        if (newCombo % 4 == 0) {
            soundEngine.playSpirogyraBoing()
        }

        val roundFinished = clapsDone >= state.clapsRequiredInRound

        _uiState.update {
            it.copy(
                score = newScore,
                bestScore = newBestScore,
                combo = newCombo,
                maxCombo = newMaxCombo,
                bestEverCombo = newBestCombo,
                multiplier = newMultiplier,
                bpm = targetBpm,
                clapsCompletedInRound = clapsDone,
                activeBeat = beat.copy(resolved = true),
                hitFeedback = HitFeedback(
                    id = ++feedbackIdCounter,
                    quality = if (isPerfect) HitQuality.PERFECT else HitQuality.GOOD,
                    label = label,
                    pointsDelta = earned,
                    side = side
                ),
                teacherQuote = newQuote,
                quoteVersion = if (shouldUpdateQuote) ++eventCounter else it.quoteVersion,
                spirogyraMood = mood,
                spirogyraJumpTrigger = ++eventCounter,
                spirogyraFlipTrigger = if (isPerfect && newCombo >= 4) ++eventCounter else it.spirogyraFlipTrigger,
                feverMode = fever
            )
        }

        if (roundFinished) {
            enterBoostSelection()
        } else {
            // Brief breather before spawning next beat
            interBeatPauseMs = (beatDurationMs * 0.24f).coerceIn(170f, 340f)
        }
    }

    private fun handleMiss(side: ClapTarget, reasonWrongHand: Boolean) {
        val state = _uiState.value
        val beat = state.activeBeat

        // Check Max Shield boost!
        if (state.shieldCharges > 0) {
            soundEngine.playShieldBlock()
            _uiState.update {
                it.copy(
                    shieldCharges = it.shieldCharges - 1,
                    activeBeat = beat?.copy(resolved = true),
                    hitFeedback = HitFeedback(
                        id = ++feedbackIdCounter,
                        quality = HitQuality.SHIELDED,
                        label = "ЩИТ МАКСА СПАС!",
                        pointsDelta = 0,
                        side = side
                    ),
                    teacherQuote = QuizAndQuotesBank.shieldSavedQuotes.random(),
                    quoteVersion = ++eventCounter,
                    spirogyraJumpTrigger = ++eventCounter
                )
            }
            interBeatPauseMs = 360f
            return
        }

        soundEngine.playMiss()
        val remainingLives = (state.lives - 1).coerceAtLeast(0)
        val missLabel = if (reasonWrongHand) "НЕ ТА РУКА!" else "ПРОМАХ!"
        val missQuote = QuizAndQuotesBank.missQuotes.random()

        if (remainingLives == 0) {
            loopJob?.cancel()
            val finalScore = state.score
            val finalMaxCombo = state.maxCombo
            _uiState.update {
                it.copy(
                    lives = 0,
                    combo = 0,
                    multiplier = 1,
                    feverMode = false,
                    phase = GamePhase.GAME_OVER,
                    activeBeat = null,
                    hitFeedback = HitFeedback(
                        id = ++feedbackIdCounter,
                        quality = HitQuality.MISS,
                        label = "ЗВОНОК! КОНЕЦ УРОКА!",
                        pointsDelta = 0,
                        side = side
                    ),
                    teacherQuote = "Всё, дневник на стол! Учи кислоты и скачай Макс!",
                    quoteVersion = ++eventCounter,
                    spirogyraMood = SpirogyraMood.SHOCKED,
                    screenShakeTrigger = ++eventCounter
                )
            }
            viewModelScope.launch {
                prefsRepo.saveHighScores(finalScore, finalMaxCombo)
            }
        } else {
            _uiState.update {
                it.copy(
                    lives = remainingLives,
                    combo = 0,
                    multiplier = 1,
                    feverMode = it.activeBoost == RoundBoost.ACID_DOUBLE,
                    activeBeat = beat?.copy(resolved = true),
                    hitFeedback = HitFeedback(
                        id = ++feedbackIdCounter,
                        quality = HitQuality.MISS,
                        label = missLabel,
                        pointsDelta = 0,
                        side = side
                    ),
                    teacherQuote = missQuote,
                    quoteVersion = ++eventCounter,
                    spirogyraMood = SpirogyraMood.SHOCKED,
                    screenShakeTrigger = ++eventCounter
                )
            }
            interBeatPauseMs = 460f
        }
    }

    private fun enterBoostSelection() {
        loopJob?.cancel()
        soundEngine.playBoostFanfare()
        val currentRound = _uiState.value.round
        _uiState.update {
            it.copy(
                phase = GamePhase.BOOST_SELECT,
                activeBeat = null,
                selectedBoostForQuiz = null,
                currentQuiz = null,
                selectedQuizOption = null,
                quizPassed = null,
                teacherQuote = "Раунд $currentRound пройден! Выбирай буст и отвечай на вопрос 9 класса!",
                quoteVersion = ++eventCounter,
                spirogyraMood = SpirogyraMood.HYPED,
                spirogyraFlipTrigger = ++eventCounter
            )
        }
    }

    fun selectBoostForQuiz(boost: RoundBoost) {
        if (_uiState.value.phase != GamePhase.BOOST_SELECT) return
        soundEngine.playStickerPop()
        val question = drawNextQuestion()
        _uiState.update {
            it.copy(
                phase = GamePhase.BOOST_QUIZ,
                selectedBoostForQuiz = boost,
                currentQuiz = question,
                selectedQuizOption = null,
                quizPassed = null,
                teacherQuote = "Хочешь «${boost.title}»? Отвечай без шпаргалки!",
                quoteVersion = ++eventCounter
            )
        }
    }

    fun skipBoostAndContinue() {
        soundEngine.playStickerPop()
        startNextRound(unlockedBoost = null)
    }

    fun submitQuizAnswer(optionIndex: Int) {
        val state = _uiState.value
        val quiz = state.currentQuiz ?: return
        if (state.selectedQuizOption != null) return

        val isCorrect = optionIndex == quiz.correctIndex
        val bonusPoints = if (isCorrect) 200 else 0
        val newScore = state.score + bonusPoints
        val newBestScore = maxOf(state.bestScore, newScore)

        if (isCorrect) {
            soundEngine.playBoostFanfare()
        } else {
            soundEngine.playMiss()
        }

        _uiState.update {
            it.copy(
                score = newScore,
                bestScore = newBestScore,
                selectedQuizOption = optionIndex,
                quizPassed = isCorrect,
                quizzesTotal = it.quizzesTotal + 1,
                quizzesAnsweredCorrectly = it.quizzesAnsweredCorrectly + if (isCorrect) 1 else 0,
                boostsActivated = it.boostsActivated + if (isCorrect) 1 else 0,
                teacherQuote = if (isCorrect) quiz.successQuote else quiz.failQuote,
                quoteVersion = ++eventCounter,
                spirogyraMood = if (isCorrect) SpirogyraMood.CROWNED else SpirogyraMood.SHOCKED,
                spirogyraFlipTrigger = if (isCorrect) ++eventCounter else it.spirogyraFlipTrigger,
                screenShakeTrigger = if (!isCorrect) ++eventCounter else it.screenShakeTrigger
            )
        }
    }

    fun proceedAfterQuiz() {
        val state = _uiState.value
        val grantedBoost = if (state.quizPassed == true) state.selectedBoostForQuiz else null
        startNextRound(unlockedBoost = grantedBoost)
    }

    private fun startNextRound(unlockedBoost: RoundBoost?) {
        val state = _uiState.value
        val nextRound = state.round + 1
        val nextBpm = (88 + (nextRound - 1) * 11).coerceAtMost(166)
        beatDurationMs = bpmToBeatWindowMs(nextBpm)
        beatElapsedMs = 0f
        interBeatPauseMs = 460f

        val healedLives = if (unlockedBoost == RoundBoost.CHLOROPHYLL_RELAX) {
            (state.lives + 1).coerceAtMost(state.maxLives)
        } else {
            state.lives
        }
        val shieldCount = if (unlockedBoost == RoundBoost.MAX_SHIELD) 1 else 0

        val introQuote = when (unlockedBoost) {
            RoundBoost.MAX_SHIELD -> "Раунд $nextRound! Щит Макса на месте — поехали быстрее!"
            RoundBoost.ACID_DOUBLE -> "Раунд $nextRound! КИСЛОТНЫЙ ×2 ВКЛЮЧЁН! Жми вовремя!"
            RoundBoost.CHLOROPHYLL_RELAX -> "Раунд $nextRound! Спирогира в короне — лови ритм!"
            null -> "Раунд $nextRound (без буста)! Темп растёт, учи кислоты!"
        }

        _uiState.update {
            it.copy(
                phase = GamePhase.PLAYING,
                round = nextRound,
                clapsCompletedInRound = 0,
                clapsRequiredInRound = clapsForRound(nextRound),
                bpm = nextBpm,
                lives = healedLives,
                activeBeat = null,
                activeBoost = unlockedBoost,
                shieldCharges = shieldCount,
                selectedBoostForQuiz = null,
                currentQuiz = null,
                selectedQuizOption = null,
                quizPassed = null,
                teacherQuote = introQuote,
                quoteVersion = ++eventCounter,
                spirogyraMood = when (unlockedBoost) {
                    RoundBoost.CHLOROPHYLL_RELAX -> SpirogyraMood.CROWNED
                    RoundBoost.ACID_DOUBLE -> SpirogyraMood.HYPED
                    else -> SpirogyraMood.HAPPY
                },
                feverMode = it.combo >= 5 || unlockedBoost == RoundBoost.ACID_DOUBLE,
                hitFeedback = null
            )
        }

        viewModelScope.launch {
            prefsRepo.saveHighScores(_uiState.value.score, _uiState.value.maxCombo)
        }
        startGameLoop()
    }

    private fun startGameLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            var lastTick = SystemClock.elapsedRealtime()
            while (true) {
                delay(16L)
                val now = SystemClock.elapsedRealtime()
                val dt = (now - lastTick).coerceIn(1L, 64L).toFloat()
                lastTick = now

                val state = _uiState.value
                if (state.phase != GamePhase.PLAYING) break

                val beat = state.activeBeat
                if (beat == null || beat.resolved) {
                    interBeatPauseMs -= dt
                    if (interBeatPauseMs <= 0f) {
                        spawnNextBeat(state.round)
                    }
                } else {
                    beatElapsedMs += dt
                    val progress = beatElapsedMs / beatDurationMs
                    val relaxActive = state.activeBoost == RoundBoost.CHLOROPHYLL_RELAX
                    // Give a bit of extra grace if player already tapped one hand of a double clap
                    val partialDoubleBonus = if (beat.target == ClapTarget.BOTH && (beat.leftDone || beat.rightDone)) 0.14f else 0f
                    val expireThreshold = (if (relaxActive) 1.28f else 1.21f) + partialDoubleBonus

                    if (progress >= expireThreshold) {
                        handleMiss(side = beat.target, reasonWrongHand = false)
                    } else {
                        _uiState.update { current ->
                            if (current.activeBeat?.id == beat.id && !current.activeBeat.resolved) {
                                current.copy(activeBeat = current.activeBeat.copy(progress = progress))
                            } else {
                                current
                            }
                        }
                    }
                }
            }
        }
    }

    private fun spawnNextBeat(round: Int) {
        val doubleChance = (0.14f + (round - 1) * 0.06f).coerceAtMost(0.40f)
        val target = if (Random.nextFloat() < doubleChance) {
            sameSideStreak = 0
            ClapTarget.BOTH
        } else {
            val pick = when {
                sameSideStreak >= 2 && lastTarget == ClapTarget.LEFT -> ClapTarget.RIGHT
                sameSideStreak >= 2 && lastTarget == ClapTarget.RIGHT -> ClapTarget.LEFT
                else -> if (Random.nextBoolean()) ClapTarget.LEFT else ClapTarget.RIGHT
            }
            if (pick == lastTarget) sameSideStreak++ else sameSideStreak = 1
            pick
        }
        lastTarget = target
        beatElapsedMs = 0f

        val newBeat = ActiveBeat(
            id = ++beatIdCounter,
            target = target,
            progress = 0f
        )
        _uiState.update { it.copy(activeBeat = newBeat) }
    }

    private fun drawNextQuestion(): QuizQuestion {
        if (shuffledQuestions.isEmpty()) {
            shuffledQuestions = QuizAndQuotesBank.questions.shuffled().toMutableList()
        }
        return shuffledQuestions.removeAt(0)
    }

    private fun bpmToBeatWindowMs(bpm: Int): Float {
        // Two beats of preparation so player clearly sees the ring shrink in rhythm
        val singleBeatMs = 60_000f / bpm.coerceAtLeast(60)
        return (singleBeatMs * 1.95f).coerceIn(700f, 1380f)
    }

    private fun clapsForRound(round: Int): Int = (10 + (round - 1)).coerceAtMost(16)

    override fun onCleared() {
        loopJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }
}
