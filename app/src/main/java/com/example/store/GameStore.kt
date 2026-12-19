package com.example.store

import com.example.lib.Generator
import com.example.lib.SeededRng
import com.example.lib.Titles
import com.example.model.GameState
import com.example.model.Ingredient
import com.example.model.IngredientVotes
import com.example.model.Player
import com.example.model.Round
import com.example.model.RoundScoreDelta
import com.example.model.Screen
import com.example.model.VotePhase

sealed interface GameAction {
    data object OpenSetup : GameAction
    data class OpenHelp(val from: Screen) : GameAction
    data object CloseHelp : GameAction
    data class SetPlayerCount(val count: Int) : GameAction
    data class UpdatePlayerName(val index: Int, val name: String) : GameAction
    data class ShuffleDraftNames(val seed: Long) : GameAction
    data class ConfirmSetup(val names: List<String>, val nowMs: Long, val seed: Long) : GameAction
    data object RevealCurrentRole : GameAction
    data object HideRoleAndNext : GameAction
    data object StartCooking : GameAction
    data class SubmitIngredient(val text: String, val responseMs: Long) : GameAction
    data class CastVote(val voterId: String, val ingredientId: String, val phase: VotePhase) : GameAction
    data class SelectVoter(val voterIndex: Int) : GameAction
    data object AdvanceVoteOrReveal : GameAction
    data object GoToMenu : GameAction
    data class StartNextRound(val nowMs: Long) : GameAction
    data object GoToScoreboard : GameAction
    data object ReturnHomeKeepState : GameAction
    data object ResetToNewGame : GameAction
    data object ResumeSavedGame : GameAction
    data class Hydrate(val saved: GameState) : GameAction
}

object ScoringEngine {

    const val BELIEVED_POINTS = 2
    const val LIE_GUESS_POINTS = 1
    const val BEST_POINTS = 3
    const val SABOTEUR_EVADE_BONUS = 2
    const val SABOTEUR_CAUGHT_PENALTY = -1
    const val FASTEST_BONUS = 1

    fun computeRoundDeltas(
        players: List<Player>,
        round: Round,
    ): Triple<List<RoundScoreDelta>, String?, Boolean> {
        val believedMap = mutableMapOf<String, Int>()
        val lieCatchMap = mutableMapOf<String, Int>()
        val bestMap = mutableMapOf<String, Int>()
        val saboteurAdjMap = mutableMapOf<String, Int>()
        val speedMap = mutableMapOf<String, Int>()
        val validPlayerIds = players.mapTo(mutableSetOf()) { it.id }
        val believedVoters = mutableSetOf<String>()
        val bestVoters = mutableSetOf<String>()
        val lieGuessers = mutableSetOf<String>()

        var saboteurCaught = false
        for (ing in round.ingredients) {
            if (ing.authorId !in validPlayerIds) continue

            val validBelieved = ing.votes.believed.filter { voterId ->
                voterId in validPlayerIds && voterId != ing.authorId && believedVoters.add(voterId)
            }
            if (validBelieved.isNotEmpty()) {
                believedMap[ing.authorId] = (believedMap[ing.authorId] ?: 0) +
                    (validBelieved.size * BELIEVED_POINTS)
            }

            val validBest = ing.votes.best.filter { voterId ->
                voterId in validPlayerIds && voterId != ing.authorId && bestVoters.add(voterId)
            }
            if (validBest.isNotEmpty()) {
                bestMap[ing.authorId] = (bestMap[ing.authorId] ?: 0) +
                    (validBest.size * BEST_POINTS)
            }

            val validLieGuessers = ing.votes.lieGuessed.filter { voterId ->
                voterId in validPlayerIds && voterId != ing.authorId && lieGuessers.add(voterId)
            }
            if (ing.isLie && validLieGuessers.isNotEmpty()) {
                saboteurCaught = true
                for (voterId in validLieGuessers) {
                    lieCatchMap[voterId] = (lieCatchMap[voterId] ?: 0) + LIE_GUESS_POINTS
                }
            }
        }

        val saboteurId = round.secretSaboteurId
        if (saboteurId != null) {
            saboteurAdjMap[saboteurId] = if (saboteurCaught) {
                SABOTEUR_CAUGHT_PENALTY
            } else {
                SABOTEUR_EVADE_BONUS
            }
        }

        val fastestIngredient = round.ingredients
            .filter { it.responseMs > 0L }
            .minByOrNull { it.responseMs }
        val fastestId = fastestIngredient?.authorId
        if (fastestId != null) {
            speedMap[fastestId] = FASTEST_BONUS
        }

        val deltas = players.map { p ->
            RoundScoreDelta(
                playerId = p.id,
                believedPoints = believedMap[p.id] ?: 0,
                lieCatchPoints = lieCatchMap[p.id] ?: 0,
                bestPoints = bestMap[p.id] ?: 0,
                saboteurBonusOrPenalty = saboteurAdjMap[p.id] ?: 0,
                speedBonus = speedMap[p.id] ?: 0,
            )
        }
        return Triple(deltas, fastestId, saboteurCaught)
    }

    fun applyDeltasToPlayers(players: List<Player>, deltas: List<RoundScoreDelta>): List<Player> {
        val byId = deltas.associateBy { it.playerId }
        return players.map { p ->
            val delta = byId[p.id]?.total ?: 0
            p.copy(score = (p.score + delta).coerceAtLeast(0))
        }
    }
}

object GameReducer {

    fun createRound(
        players: List<Player>,
        roundIndex: Int,
        masterSeed: Long,
        nowMs: Long,
    ): Round {
        val roundSeed = Generator.deriveRoundSeed(masterSeed, roundIndex)
        val rng = SeededRng(roundSeed)
        val baseRumor = Generator.generateBaseRumor(rng)
        val constraint = Generator.generateConstraint(rng)
        val suggested = Generator.generateSuggestedIngredients(rng, constraint.type, 6)
        val menu = Generator.generateDishMenu(rng, nowMs)

        val shuffledIds = rng.shuffle(players.map { it.id })
        val saboteurId = shuffledIds.firstOrNull()

        return Round(
            index = roundIndex,
            seed = roundSeed,
            baseRumor = baseRumor,
            constraint = constraint,
            secretSaboteurId = saboteurId,
            dealIndex = 0,
            dealRoleVisible = false,
            cookIndex = 0,
            votePhase = VotePhase.BELIEVED,
            currentVoterIndex = 0,
            suggestedSpices = suggested,
            ingredients = emptyList(),
            menu = menu,
            revealed = false,
        )
    }

    fun reduce(state: GameState, action: GameAction): GameState {
        return when (action) {
            is GameAction.Hydrate -> action.saved

            GameAction.OpenSetup -> {
                val count = state.playerCountDraft.coerceIn(3, 12)
                state.copy(
                    screen = Screen.SETUP,
                    previousScreen = Screen.HOME,
                    playerCountDraft = count,
                )
            }

            is GameAction.OpenHelp -> {
                state.copy(
                    previousScreen = action.from,
                    screen = Screen.HELP,
                )
            }

            GameAction.CloseHelp -> {
                state.copy(screen = state.previousScreen)
            }

            is GameAction.SetPlayerCount -> {
                state.copy(playerCountDraft = action.count.coerceIn(3, 12))
            }

            is GameAction.UpdatePlayerName -> {
                // Draft names handled in UI/ViewModel for smooth typing; also keep players if already created
                state
            }

            is GameAction.ShuffleDraftNames -> state

            is GameAction.ConfirmSetup -> {
                val sanitized = action.names
                    .take(12)
                    .mapIndexed { idx, raw ->
                        val trimmed = raw.trim().ifEmpty { "سرآشپز ${idx + 1}" }
                        Player(id = "p_${idx + 1}", name = trimmed, score = 0, titles = emptyList())
                    }
                if (sanitized.size < 3) return state
                val firstRound = createRound(
                    players = sanitized,
                    roundIndex = 1,
                    masterSeed = action.seed,
                    nowMs = action.nowMs,
                )
                state.copy(
                    screen = Screen.DEAL,
                    previousScreen = Screen.SETUP,
                    players = sanitized,
                    playerCountDraft = sanitized.size,
                    round = firstRound,
                    history = emptyList(),
                    startedAt = action.nowMs,
                    masterSeed = action.seed,
                )
            }

            GameAction.RevealCurrentRole -> {
                val round = state.round ?: return state
                state.copy(round = round.copy(dealRoleVisible = true))
            }

            GameAction.HideRoleAndNext -> {
                val round = state.round ?: return state
                val nextIndex = round.dealIndex + 1
                if (nextIndex >= state.players.size) {
                    state.copy(
                        screen = Screen.BASE,
                        round = round.copy(dealRoleVisible = false),
                    )
                } else {
                    state.copy(
                        round = round.copy(
                            dealIndex = nextIndex,
                            dealRoleVisible = false,
                        ),
                    )
                }
            }

            GameAction.StartCooking -> {
                val round = state.round ?: return state
                state.copy(
                    screen = Screen.COOK,
                    round = round.copy(cookIndex = 0),
                )
            }

            is GameAction.SubmitIngredient -> {
                val round = state.round ?: return state
                val author = state.players.getOrNull(round.cookIndex) ?: return state
                val newIng = Ingredient(
                    id = "r${round.index}_i${round.ingredients.size + 1}",
                    authorId = author.id,
                    text = action.text.trim(),
                    isLie = author.id == round.secretSaboteurId,
                    responseMs = action.responseMs.coerceAtLeast(1L),
                    votes = IngredientVotes(),
                )
                val updatedIngredients = round.ingredients + newIng
                val nextCook = round.cookIndex + 1
                if (nextCook >= state.players.size) {
                    state.copy(
                        screen = Screen.VOTE,
                        round = round.copy(
                            ingredients = updatedIngredients,
                            cookIndex = nextCook,
                            votePhase = VotePhase.BELIEVED,
                            currentVoterIndex = 0,
                        ),
                    )
                } else {
                    state.copy(
                        round = round.copy(
                            ingredients = updatedIngredients,
                            cookIndex = nextCook,
                        ),
                    )
                }
            }

            is GameAction.SelectVoter -> {
                val round = state.round ?: return state
                val clamped = action.voterIndex.coerceIn(0, (state.players.size - 1).coerceAtLeast(0))
                state.copy(round = round.copy(currentVoterIndex = clamped))
            }

            is GameAction.CastVote -> {
                val round = state.round ?: return state
                if (state.screen != Screen.VOTE || round.revealed) return state
                if (action.phase != round.votePhase) return state
                if (state.players.none { it.id == action.voterId }) return state
                val target = round.ingredients.find { it.id == action.ingredientId } ?: return state
                // Disallow voting for own ingredient
                if (target.authorId == action.voterId) return state

                val updatedIngredients = round.ingredients.map { ing ->
                    val stripped = when (action.phase) {
                        VotePhase.BELIEVED -> ing.votes.copy(believed = ing.votes.believed - action.voterId)
                        VotePhase.LIE -> ing.votes.copy(lieGuessed = ing.votes.lieGuessed - action.voterId)
                        VotePhase.BEST -> ing.votes.copy(best = ing.votes.best - action.voterId)
                    }
                    if (ing.id == action.ingredientId) {
                        val added = when (action.phase) {
                            VotePhase.BELIEVED -> stripped.copy(believed = stripped.believed + action.voterId)
                            VotePhase.LIE -> stripped.copy(lieGuessed = stripped.lieGuessed + action.voterId)
                            VotePhase.BEST -> stripped.copy(best = stripped.best + action.voterId)
                        }
                        ing.copy(votes = added)
                    } else {
                        ing.copy(votes = stripped)
                    }
                }

                // Auto-advance voter index to next voter who hasn't voted in this phase yet
                val nextVoter = findNextUnvotedIndex(
                    players = state.players,
                    ingredients = updatedIngredients,
                    phase = action.phase,
                    afterIndex = round.currentVoterIndex,
                )

                state.copy(
                    round = round.copy(
                        ingredients = updatedIngredients,
                        currentVoterIndex = nextVoter ?: round.currentVoterIndex,
                    ),
                )
            }

            GameAction.AdvanceVoteOrReveal -> {
                val round = state.round ?: return state
                if (state.screen != Screen.VOTE) return state
                if (state.players.any { !hasVotedInPhase(round.ingredients, it.id, round.votePhase) }) return state
                when (round.votePhase) {
                    VotePhase.BELIEVED -> state.copy(
                        round = round.copy(
                            votePhase = VotePhase.LIE,
                            currentVoterIndex = 0,
                        ),
                    )

                    VotePhase.LIE -> state.copy(
                        round = round.copy(
                            votePhase = VotePhase.BEST,
                            currentVoterIndex = 0,
                        ),
                    )

                    VotePhase.BEST -> {
                        if (round.revealed) {
                            state.copy(screen = Screen.REVEAL)
                        } else {
                            val (deltas, fastestId, caught) =
                                ScoringEngine.computeRoundDeltas(state.players, round)
                            val updatedPlayers = ScoringEngine.applyDeltasToPlayers(state.players, deltas)
                            val revealedRound = round.copy(
                                scoreDeltas = deltas,
                                fastestPlayerId = fastestId,
                                saboteurCaught = caught,
                                revealed = true,
                            )
                            state.copy(
                                screen = Screen.REVEAL,
                                players = updatedPlayers,
                                round = revealedRound,
                            )
                        }
                    }
                }
            }

            GameAction.GoToMenu -> {
                val round = state.round ?: return state
                state.copy(
                    screen = Screen.MENU,
                    round = round,
                )
            }

            is GameAction.StartNextRound -> {
                val current = state.round ?: return state
                val updatedHistory = if (state.history.any { it.index == current.index }) {
                    state.history
                } else {
                    state.history + current
                }
                val nextRoundIndex = current.index + 1
                val nextRound = createRound(
                    players = state.players,
                    roundIndex = nextRoundIndex,
                    masterSeed = state.masterSeed,
                    nowMs = action.nowMs,
                )
                state.copy(
                    screen = Screen.DEAL,
                    history = updatedHistory,
                    round = nextRound,
                )
            }

            GameAction.GoToScoreboard -> {
                val current = state.round
                val updatedHistory = if (current != null && state.history.none { it.index == current.index }) {
                    state.history + current
                } else {
                    state.history
                }
                val titledPlayers = Titles.assignTitles(state.players)
                state.copy(
                    screen = Screen.SCOREBOARD,
                    players = titledPlayers,
                    history = updatedHistory,
                )
            }

            GameAction.ReturnHomeKeepState -> {
                state.copy(screen = Screen.HOME)
            }

            GameAction.ResumeSavedGame -> {
                val round = state.round ?: return state.copy(screen = Screen.SETUP)
                val target = when {
                    round.revealed && state.history.any { it.index == round.index } -> Screen.SCOREBOARD
                    round.revealed -> Screen.REVEAL
                    round.ingredients.size >= state.players.size -> Screen.VOTE
                    round.cookIndex > 0 -> Screen.COOK
                    round.dealIndex >= state.players.size -> Screen.BASE
                    else -> Screen.DEAL
                }
                state.copy(screen = target)
            }

            GameAction.ResetToNewGame -> {
                GameState(
                    screen = Screen.HOME,
                    playerCountDraft = state.playerCountDraft.coerceIn(3, 12),
                )
            }
        }
    }

    fun hasVotedInPhase(
        ingredients: List<Ingredient>,
        voterId: String,
        phase: VotePhase,
    ): Boolean {
        return ingredients.any { ing ->
            when (phase) {
                VotePhase.BELIEVED -> voterId in ing.votes.believed
                VotePhase.LIE -> voterId in ing.votes.lieGuessed
                VotePhase.BEST -> voterId in ing.votes.best
            }
        }
    }

    fun countVotersInPhase(
        ingredients: List<Ingredient>,
        phase: VotePhase,
    ): Int {
        val ids = mutableSetOf<String>()
        ingredients.forEach { ing ->
            when (phase) {
                VotePhase.BELIEVED -> ids.addAll(ing.votes.believed)
                VotePhase.LIE -> ids.addAll(ing.votes.lieGuessed)
                VotePhase.BEST -> ids.addAll(ing.votes.best)
            }
        }
        return ids.size
    }

    private fun findNextUnvotedIndex(
        players: List<Player>,
        ingredients: List<Ingredient>,
        phase: VotePhase,
        afterIndex: Int,
    ): Int? {
        if (players.isEmpty()) return null
        for (offset in 1..players.size) {
            val idx = (afterIndex + offset) % players.size
            val p = players[idx]
            if (!hasVotedInPhase(ingredients, p.id, phase)) {
                return idx
            }
        }
        return null
    }
}
