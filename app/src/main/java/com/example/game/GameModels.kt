package com.example.game

enum class GamePhase {
    READY,
    PLAYING,
    PAUSED,
    BOOST_SELECT,
    BOOST_QUIZ,
    GAME_OVER
}

enum class ClapTarget {
    LEFT,
    RIGHT,
    BOTH
}

enum class HitQuality {
    PERFECT,
    GOOD,
    SHIELDED,
    MISS
}

enum class SpirogyraMood {
    HAPPY,
    HYPED,
    SHOCKED,
    CROWNED
}

enum class RoundBoost(
    val title: String,
    val badge: String,
    val description: String,
    val memeTag: String
) {
    MAX_SHIELD(
        title = "Щит Макса",
        badge = "ЩИТ МАКСА",
        description = "Спасёт от 1 промаха в раунде без потери жизни и комбо",
        memeTag = "Скачал = защищён"
    ),
    ACID_DOUBLE(
        title = "Кислотный ×2",
        badge = "H₂SO₄ ×2",
        description = "Удваивает все очки в следующем раунде + лютое сияние глаз",
        memeTag = "Сила серной кислоты"
    ),
    CHLOROPHYLL_RELAX(
        title = "Хлорофилл-Релакс",
        badge = "СПИРО-БУСТ",
        description = "Расширяет идеальную зону ритма и лечит +1 сердечко",
        memeTag = "Корона спирогире"
    )
}

enum class QuizCategory(val label: String) {
    ACIDS("КИСЛОТЫ • 9 КЛАСС"),
    HEARTS("КАМЕРЫ СЕРДЦА"),
    BIOLOGY("БИОЛОГИЯ • СПИРОГИРА")
}

data class QuizQuestion(
    val id: Int,
    val category: QuizCategory,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val successQuote: String,
    val failQuote: String
)

data class ActiveBeat(
    val id: Long,
    val target: ClapTarget,
    val progress: Float, // 0f -> 1.0f (ideal ring) -> 1.24f (expire)
    val leftDone: Boolean = false,
    val rightDone: Boolean = false,
    val resolved: Boolean = false
)

data class HitFeedback(
    val id: Long,
    val quality: HitQuality,
    val label: String,
    val pointsDelta: Int,
    val side: ClapTarget
)

data class DiaryReport(
    val grade: String,
    val title: String,
    val teacherComment: String
)

data class GameUiState(
    val phase: GamePhase = GamePhase.READY,
    val round: Int = 1,
    val clapsCompletedInRound: Int = 0,
    val clapsRequiredInRound: Int = 10,
    val score: Int = 0,
    val bestScore: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val bestEverCombo: Int = 0,
    val multiplier: Int = 1,
    val bpm: Int = 88,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val activeBeat: ActiveBeat? = null,
    val activeBoost: RoundBoost? = null,
    val shieldCharges: Int = 0,
    val selectedBoostForQuiz: RoundBoost? = null,
    val currentQuiz: QuizQuestion? = null,
    val selectedQuizOption: Int? = null,
    val quizPassed: Boolean? = null,
    val boostsActivated: Int = 0,
    val quizzesAnsweredCorrectly: Int = 0,
    val quizzesTotal: Int = 0,
    val teacherQuote: String = "Макс уже скачал? Учи кислоты и го в ладушки!",
    val quoteVersion: Long = 0L,
    val spirogyraMood: SpirogyraMood = SpirogyraMood.HAPPY,
    val spirogyraJumpTrigger: Long = 0L,
    val spirogyraFlipTrigger: Long = 0L,
    val leftPalmPulse: Long = 0L,
    val rightPalmPulse: Long = 0L,
    val hitFeedback: HitFeedback? = null,
    val screenShakeTrigger: Long = 0L,
    val soundEnabled: Boolean = true,
    val feverMode: Boolean = false
)
