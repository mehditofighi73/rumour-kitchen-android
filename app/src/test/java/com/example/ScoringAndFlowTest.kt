package com.example

import com.example.model.Constraint
import com.example.model.ConstraintType
import com.example.model.GameState
import com.example.model.Ingredient
import com.example.model.IngredientVotes
import com.example.model.Player
import com.example.model.Round
import com.example.model.Screen
import com.example.model.VotePhase
import com.example.store.GameAction
import com.example.store.GameReducer
import com.example.store.ScoringEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringAndFlowTest {

    @Test
    fun `full round flow with lie caught computes exact points`() {
        var state = GameState()
        state = GameReducer.reduce(
            state,
            GameAction.ConfirmSetup(names = listOf("الف", "ب", "پ"), nowMs = 1000L, seed = 55L),
        )
        assertEquals(Screen.DEAL, state.screen)
        assertEquals(3, state.players.size)
        val saboteurId = state.round!!.secretSaboteurId!!

        // Deal all 3 players
        repeat(3) {
            state = GameReducer.reduce(state, GameAction.RevealCurrentRole)
            assertTrue(state.round!!.dealRoleVisible)
            state = GameReducer.reduce(state, GameAction.HideRoleAndNext)
        }
        assertEquals(Screen.BASE, state.screen)

        // Start cooking
        state = GameReducer.reduce(state, GameAction.StartCooking)
        assertEquals(Screen.COOK, state.screen)

        // Submit 3 ingredients (p_2 is fastest with 2000ms)
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("جزئی اول", 9000L))
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("جزئی دوم", 2000L))
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("جزئی سوم", 6000L))
        assertEquals(Screen.VOTE, state.screen)

        val round = state.round!!
        val sabIng = round.ingredients.first { it.authorId == saboteurId }
        val nonSabPlayers = state.players.filter { it.id != saboteurId }
        val pOther1 = nonSabPlayers[0]
        val pOther2 = nonSabPlayers[1]
        val otherIng1 = round.ingredients.first { it.authorId == pOther1.id }
        val otherIng2 = round.ingredients.first { it.authorId == pOther2.id }

        // Phase 1: all players vote; two believe otherIng1 (+4).
        state = GameReducer.reduce(state, GameAction.CastVote(pOther2.id, otherIng1.id, VotePhase.BELIEVED))
        state = GameReducer.reduce(state, GameAction.CastVote(saboteurId, otherIng1.id, VotePhase.BELIEVED))
        state = GameReducer.reduce(state, GameAction.CastVote(pOther1.id, sabIng.id, VotePhase.BELIEVED))
        state = GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal)
        assertEquals(VotePhase.LIE, state.round!!.votePhase)

        // Phase 2: pOther1 catches the saboteur (+1 guesser, -1 saboteur).
        state = GameReducer.reduce(state, GameAction.CastVote(pOther1.id, sabIng.id, VotePhase.LIE))
        state = GameReducer.reduce(state, GameAction.CastVote(pOther2.id, otherIng1.id, VotePhase.LIE))
        state = GameReducer.reduce(state, GameAction.CastVote(saboteurId, otherIng1.id, VotePhase.LIE))
        state = GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal)
        assertEquals(VotePhase.BEST, state.round!!.votePhase)

        // Phase 3: pOther2 votes otherIng1 (+3).
        state = GameReducer.reduce(state, GameAction.CastVote(pOther2.id, otherIng1.id, VotePhase.BEST))
        state = GameReducer.reduce(state, GameAction.CastVote(pOther1.id, sabIng.id, VotePhase.BEST))
        state = GameReducer.reduce(state, GameAction.CastVote(saboteurId, otherIng2.id, VotePhase.BEST))
        state = GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal)

        assertEquals(Screen.REVEAL, state.screen)
        assertTrue(state.round!!.saboteurCaught)
        assertEquals("p_2", state.round!!.fastestPlayerId)

        val other1Delta = state.round!!.scoreDeltas.first { it.playerId == pOther1.id }
        assertEquals(4, other1Delta.believedPoints)
        assertEquals(1, other1Delta.lieCatchPoints)
        assertEquals(3, other1Delta.bestPoints)

        val sabDelta = state.round!!.scoreDeltas.first { it.playerId == saboteurId }
        assertEquals(-1, sabDelta.saboteurBonusOrPenalty)

        // Menu & Scoreboard
        state = GameReducer.reduce(state, GameAction.GoToMenu)
        assertEquals(Screen.MENU, state.screen)
        assertNotNull(state.round!!.menu.dishName)

        state = GameReducer.reduce(state, GameAction.GoToScoreboard)
        assertEquals(Screen.SCOREBOARD, state.screen)
        assertTrue(state.players.all { it.titles.isNotEmpty() })
    }

    @Test
    fun `saboteur earns +2 bonus when lie goes undetected`() {
        var state = GameReducer.reduce(
            GameState(),
            GameAction.ConfirmSetup(names = listOf("الف", "ب", "پ"), nowMs = 1000L, seed = 11L),
        )
        repeat(3) {
            state = GameReducer.reduce(state, GameAction.HideRoleAndNext)
        }
        state = GameReducer.reduce(state, GameAction.StartCooking)
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("اول", 5000L))
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("دوم", 4000L))
        state = GameReducer.reduce(state, GameAction.SubmitIngredient("سوم", 6000L))

        val saboteurId = state.round!!.secretSaboteurId!!
        for (player in state.players) {
            val target = state.round!!.ingredients.first { it.authorId != player.id }
            state = GameReducer.reduce(state, GameAction.CastVote(player.id, target.id, VotePhase.BELIEVED))
        }

        state = GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal) // -> LIE
        for (player in state.players) {
            val target = state.round!!.ingredients.first { !it.isLie && it.authorId != player.id }
            state = GameReducer.reduce(state, GameAction.CastVote(player.id, target.id, VotePhase.LIE))
        }
        state = GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal) // -> BEST
        for (player in state.players) {
            val target = state.round!!.ingredients.first { it.authorId != player.id }
            state = GameReducer.reduce(state, GameAction.CastVote(player.id, target.id, VotePhase.BEST))
        }
        state = GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal) // -> REVEAL

        assertFalse(state.round!!.saboteurCaught)
        val sabDelta = state.round!!.scoreDeltas.first { it.playerId == saboteurId }
        assertEquals(2, sabDelta.saboteurBonusOrPenalty)
    }

    @Test
    fun `vote phase cannot advance until every player has voted`() {
        val players = listOf(Player("p1", "الف"), Player("p2", "ب"), Player("p3", "پ"))
        val ingredients = players.mapIndexed { index, player ->
            Ingredient("i${index + 1}", player.id, "جملهٔ ${index + 1}", isLie = index == 0)
        }
        val round = Round(
            index = 1,
            seed = 1L,
            baseRumor = "شایعهٔ اصلی",
            constraint = Constraint("c1", ConstraintType.MAX_SIX_WORDS, "عنوان", "راهنما", 1),
            secretSaboteurId = "p1",
            ingredients = ingredients,
        )
        val state = GameState(screen = Screen.VOTE, players = players, round = round)

        assertEquals(state, GameReducer.reduce(state, GameAction.AdvanceVoteOrReveal))

        val oneVote = GameReducer.reduce(
            state,
            GameAction.CastVote("p1", "i2", VotePhase.BELIEVED),
        )
        assertEquals(oneVote, GameReducer.reduce(oneVote, GameAction.AdvanceVoteOrReveal))

        var allVoted = oneVote
        allVoted = GameReducer.reduce(allVoted, GameAction.CastVote("p2", "i1", VotePhase.BELIEVED))
        allVoted = GameReducer.reduce(allVoted, GameAction.CastVote("p3", "i1", VotePhase.BELIEVED))
        val advanced = GameReducer.reduce(allVoted, GameAction.AdvanceVoteOrReveal)
        assertEquals(VotePhase.LIE, advanced.round!!.votePhase)
    }

    @Test
    fun `cast vote rejects unknown voters mismatched phases and inactive screens`() {
        val players = listOf(Player("p1", "الف"), Player("p2", "ب"), Player("p3", "پ"))
        val ingredient = Ingredient(id = "i1", authorId = "p1", text = "جمله", isLie = true)
        val round = Round(
            index = 0,
            seed = 1L,
            baseRumor = "شایعه",
            constraint = Constraint("c1", ConstraintType.MAX_SIX_WORDS, "عنوان", "راهنما", 1),
            secretSaboteurId = "p1",
            ingredients = listOf(ingredient),
            votePhase = VotePhase.BELIEVED,
        )
        val votingState = GameState(screen = Screen.VOTE, players = players, round = round)

        assertEquals(
            votingState,
            GameReducer.reduce(votingState, GameAction.CastVote("intruder", "i1", VotePhase.BELIEVED)),
        )
        assertEquals(
            votingState,
            GameReducer.reduce(votingState, GameAction.CastVote("p2", "i1", VotePhase.LIE)),
        )
        assertEquals(
            votingState.copy(screen = Screen.COOK),
            GameReducer.reduce(votingState.copy(screen = Screen.COOK), GameAction.CastVote("p2", "i1", VotePhase.BELIEVED)),
        )
        val revealedState = votingState.copy(round = round.copy(revealed = true))
        assertEquals(
            revealedState,
            GameReducer.reduce(revealedState, GameAction.CastVote("p2", "i1", VotePhase.BELIEVED)),
        )
    }

    @Test
    fun `scoring ignores duplicate unknown and self votes across a phase`() {
        val players = listOf(Player("p1", "الف"), Player("p2", "ب"), Player("p3", "پ"))
        val round = Round(
            index = 0,
            seed = 1L,
            baseRumor = "شایعه",
            constraint = Constraint("c1", ConstraintType.MAX_SIX_WORDS, "عنوان", "راهنما", 1),
            secretSaboteurId = "p1",
            ingredients = listOf(
                Ingredient(
                    id = "i1", authorId = "p1", text = "دروغ", isLie = true,
                    votes = IngredientVotes(
                        believed = listOf("p2", "p2", "intruder", "p1"),
                        lieGuessed = listOf("p2", "p2", "intruder", "p1"),
                        best = listOf("p3", "p3", "intruder", "p1"),
                    ),
                ),
                Ingredient(
                    id = "i2", authorId = "p3", text = "راست", isLie = false,
                    votes = IngredientVotes(
                        believed = listOf("p2"),
                        best = listOf("p2"),
                    ),
                ),
            ),
        )

        val (deltas, _, caught) = ScoringEngine.computeRoundDeltas(players, round)
        assertTrue(caught)
        assertEquals(2, deltas.first { it.playerId == "p1" }.believedPoints)
        assertEquals(3, deltas.first { it.playerId == "p1" }.bestPoints)
        assertEquals(1, deltas.first { it.playerId == "p2" }.lieCatchPoints)
        assertEquals(3, deltas.first { it.playerId == "p3" }.bestPoints)
        assertEquals(-1, deltas.first { it.playerId == "p1" }.saboteurBonusOrPenalty)
    }

}
