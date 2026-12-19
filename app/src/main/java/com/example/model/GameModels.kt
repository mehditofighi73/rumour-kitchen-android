package com.example.model

enum class Screen {
    HOME,
    SETUP,
    DEAL,
    BASE,
    COOK,
    VOTE,
    REVEAL,
    MENU,
    SCOREBOARD,
    HELP,
}

enum class VotePhase(val title: String, val subtitle: String, val badge: String) {
    BELIEVED(
        title = "کدام را باور کردی؟",
        subtitle = "به ادویه‌ای رأی بده که از همه واقعی‌تر به نظر رسید.",
        badge = "باور کردم",
    ),
    LIE(
        title = "کدام دروغ بود؟",
        subtitle = "حدس بزن کدام ادویه کارِ ادویه‌گرِ خرابکار است!",
        badge = "دروغ بود",
    ),
    BEST(
        title = "بهترین ادویه؟",
        subtitle = "خلاقانه‌ترین و خوشمزه‌ترین جزئیِ این دور را انتخاب کن.",
        badge = "بهترین ادویه",
    ),
}

enum class ConstraintType {
    MAX_SIX_WORDS,
    HAS_COLOR,
    HAS_NUMBER,
    HAS_ANIMAL,
    STARTS_WITH_VABAAD,
    NO_VERB,
    SCIENTIFIC_TONE,
    COLOR_OR_SOUND,
    MAX_FOUR_WORDS,
}

data class Constraint(
    val id: String,
    val type: ConstraintType,
    val title: String,
    val hint: String,
    val difficulty: Int,
)

data class Player(
    val id: String,
    val name: String,
    val score: Int = 0,
    val titles: List<String> = emptyList(),
)

data class IngredientVotes(
    val believed: List<String> = emptyList(),
    val lieGuessed: List<String> = emptyList(),
    val best: List<String> = emptyList(),
)

data class Ingredient(
    val id: String,
    val authorId: String,
    val text: String,
    val isLie: Boolean,
    val responseMs: Long = 0L,
    val votes: IngredientVotes = IngredientVotes(),
)

data class DishMenu(
    val dishName: String,
    val price: String,
    val servedAtPersian: String,
)

data class RoundScoreDelta(
    val playerId: String,
    val believedPoints: Int = 0,
    val lieCatchPoints: Int = 0,
    val bestPoints: Int = 0,
    val saboteurBonusOrPenalty: Int = 0,
    val speedBonus: Int = 0,
) {
    val total: Int
        get() = believedPoints + lieCatchPoints + bestPoints + saboteurBonusOrPenalty + speedBonus
}

data class Round(
    val index: Int,
    val seed: Long,
    val baseRumor: String,
    val constraint: Constraint,
    val secretSaboteurId: String? = null,
    val secretWitnessId: String? = null,
    val dealIndex: Int = 0,
    val dealRoleVisible: Boolean = false,
    val cookIndex: Int = 0,
    val votePhase: VotePhase = VotePhase.BELIEVED,
    val currentVoterIndex: Int = 0,
    val suggestedSpices: List<String> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val scoreDeltas: List<RoundScoreDelta> = emptyList(),
    val fastestPlayerId: String? = null,
    val saboteurCaught: Boolean = false,
    val menu: DishMenu = DishMenu(dishName = "", price = "", servedAtPersian = ""),
    val revealed: Boolean = false,
)

data class ValidationResult(
    val isValid: Boolean,
    val message: String,
    val wordCount: Int,
    val charCount: Int,
)

data class GameState(
    val screen: Screen = Screen.HOME,
    val previousScreen: Screen = Screen.HOME,
    val totalRounds: Int = 3,
    val playerCountDraft: Int = 4,
    val players: List<Player> = emptyList(),
    val round: Round? = null,
    val history: List<Round> = emptyList(),
    val startedAt: Long = 0L,
    val masterSeed: Long = 0L,
)
