package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.lib.GameStorage
import com.example.lib.Generator
import com.example.lib.SfxPlayer
import com.example.model.GameState
import com.example.model.Screen
import com.example.model.VotePhase
import com.example.store.GameAction
import com.example.store.GameReducer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = GameStorage(application.applicationContext)
    val sfx = SfxPlayer(initialEnabled = storage.isSoundEnabled())

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _hasSavedGame = MutableStateFlow(false)
    val hasSavedGame: StateFlow<Boolean> = _hasSavedGame.asStateFlow()

    private val _soundEnabled = MutableStateFlow(storage.isSoundEnabled())
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _draftNames = MutableStateFlow(
        Generator.generateDefaultPlayerNames(4, System.currentTimeMillis()),
    )
    val draftNames: StateFlow<List<String>> = _draftNames.asStateFlow()

    private val _showResetDialog = MutableStateFlow(false)
    val showResetDialog: StateFlow<Boolean> = _showResetDialog.asStateFlow()

    init {
        val saved = storage.loadGame()
        if (saved != null && saved.players.isNotEmpty() && saved.round != null) {
            _hasSavedGame.value = true
            // Restore state paused gracefully on Home or direct resume
            _state.value = saved.copy(screen = Screen.HOME)
        }
    }

    fun toggleSound() {
        val next = !_soundEnabled.value
        _soundEnabled.value = next
        sfx.enabled = next
        storage.setSoundEnabled(next)
        if (next) sfx.playVoteTap()
    }

    fun dispatch(action: GameAction) {
        when (action) {
            is GameAction.SetPlayerCount -> {
                val target = action.count.coerceIn(3, 12)
                _draftNames.update { current ->
                    if (current.size >= target) {
                        current.take(target)
                    } else {
                        val extras = Generator.generateDefaultPlayerNames(12, System.nanoTime())
                            .filter { it !in current }
                        (current + extras).take(target)
                    }
                }
                sfx.playVoteTap()
            }

            is GameAction.UpdatePlayerName -> {
                _draftNames.update { current ->
                    current.mapIndexed { idx, old -> if (idx == action.index) action.name else old }
                }
            }

            is GameAction.ShuffleDraftNames -> {
                _draftNames.value = Generator.generateDefaultPlayerNames(
                    count = _state.value.playerCountDraft.coerceIn(3, 12),
                    seed = action.seed,
                )
                sfx.playCardFlip()
            }

            is GameAction.RevealCurrentRole -> sfx.playCardFlip()
            is GameAction.HideRoleAndNext -> sfx.playCardFlip()
            is GameAction.StartCooking -> sfx.playServeChime()
            is GameAction.SubmitIngredient -> sfx.playServeChime()
            is GameAction.CastVote -> sfx.playVoteTap()
            is GameAction.AdvanceVoteOrReveal -> {
                if (_state.value.round?.votePhase == VotePhase.BEST) {
                    sfx.playRevealBell()
                } else {
                    sfx.playCardFlip()
                }
            }

            GameAction.GoToScoreboard -> sfx.playWinFanfare()
            is GameAction.StartNextRound -> sfx.playCardFlip()
            is GameAction.ConfirmSetup -> sfx.playServeChime()
            else -> Unit
        }

        val updated = GameReducer.reduce(_state.value, action)
        _state.value = updated

        if (action == GameAction.ResetToNewGame) {
            storage.clearGame()
            _hasSavedGame.value = false
            _draftNames.value = Generator.generateDefaultPlayerNames(
                updated.playerCountDraft.coerceIn(3, 12),
                System.currentTimeMillis(),
            )
        } else if (updated.players.isNotEmpty() && updated.round != null) {
            storage.saveGame(updated)
            _hasSavedGame.value = true
        }
    }

    fun requestResetDialog() {
        _showResetDialog.value = true
    }

    fun dismissResetDialog() {
        _showResetDialog.value = false
    }

    fun confirmResetGame() {
        _showResetDialog.value = false
        dispatch(GameAction.ResetToNewGame)
    }

    fun confirmReturnHome() {
        _showResetDialog.value = false
        dispatch(GameAction.ReturnHomeKeepState)
    }
}
