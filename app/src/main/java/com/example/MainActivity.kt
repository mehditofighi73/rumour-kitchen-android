package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Screen
import com.example.store.GameAction
import com.example.ui.components.ResetOrHomeDialog
import com.example.ui.screens.BaseScreen
import com.example.ui.screens.CookScreen
import com.example.ui.screens.DealScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.RevealScreen
import com.example.ui.screens.ScoreboardScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.VoteScreen
import com.example.ui.theme.CharcoalDeep
import com.example.ui.theme.RumourKitchenTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(CharcoalDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF231912).toArgb()),
        )
        setContent {
            RumourKitchenTheme {
                RumourKitchenApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun RumourKitchenApp(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val hasSavedGame by viewModel.hasSavedGame.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val draftNames by viewModel.draftNames.collectAsStateWithLifecycle()
    val showResetDialog by viewModel.showResetDialog.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state.screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
        },
        label = "screen_transition",
    ) { currentScreen ->
        when (currentScreen) {
            Screen.HOME -> HomeScreen(
                hasSavedGame = hasSavedGame,
                savedRoundIndex = state.round?.index,
                savedPlayerCount = state.players.size,
                soundEnabled = soundEnabled,
                onToggleSound = viewModel::toggleSound,
                onStartNew = { viewModel.dispatch(GameAction.OpenSetup) },
                onResumeSaved = { viewModel.dispatch(GameAction.ResumeSavedGame) },
                onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.HOME)) },
            )

            Screen.SETUP -> SetupScreen(
                playerCount = state.playerCountDraft,
                names = draftNames,
                soundEnabled = soundEnabled,
                onToggleSound = viewModel::toggleSound,
                onBackHome = { viewModel.dispatch(GameAction.ReturnHomeKeepState) },
                onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.SETUP)) },
                onCountChange = { viewModel.dispatch(GameAction.SetPlayerCount(it)) },
                onNameChange = { idx, name -> viewModel.dispatch(GameAction.UpdatePlayerName(idx, name)) },
                onShuffleNames = { viewModel.dispatch(GameAction.ShuffleDraftNames(System.currentTimeMillis())) },
                onConfirm = {
                    viewModel.dispatch(
                        GameAction.ConfirmSetup(
                            names = draftNames.take(state.playerCountDraft),
                            nowMs = System.currentTimeMillis(),
                            seed = System.currentTimeMillis(),
                        ),
                    )
                },
            )

            Screen.DEAL -> {
                val round = state.round
                if (round != null) {
                    DealScreen(
                        round = round,
                        players = state.players,
                        totalRounds = state.totalRounds,
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.DEAL)) },
                        onRequestHomeOrReset = viewModel::requestResetDialog,
                        onRevealRole = { viewModel.dispatch(GameAction.RevealCurrentRole) },
                        onHideAndNext = { viewModel.dispatch(GameAction.HideRoleAndNext) },
                    )
                }
            }

            Screen.BASE -> {
                val round = state.round
                if (round != null) {
                    BaseScreen(
                        round = round,
                        totalRounds = state.totalRounds,
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.BASE)) },
                        onRequestHomeOrReset = viewModel::requestResetDialog,
                        onStartCooking = { viewModel.dispatch(GameAction.StartCooking) },
                    )
                }
            }

            Screen.COOK -> {
                val round = state.round
                if (round != null) {
                    CookScreen(
                        round = round,
                        players = state.players,
                        totalRounds = state.totalRounds,
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.COOK)) },
                        onRequestHomeOrReset = viewModel::requestResetDialog,
                        onTickSound = { urgent -> viewModel.sfx.playTimerTick(urgent) },
                        onSubmitIngredient = { text, elapsed ->
                            viewModel.dispatch(GameAction.SubmitIngredient(text, elapsed))
                        },
                    )
                }
            }

            Screen.VOTE -> {
                val round = state.round
                if (round != null) {
                    VoteScreen(
                        round = round,
                        players = state.players,
                        totalRounds = state.totalRounds,
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.VOTE)) },
                        onRequestHomeOrReset = viewModel::requestResetDialog,
                        onSelectVoter = { viewModel.dispatch(GameAction.SelectVoter(it)) },
                        onCastVote = { voterId, ingredientId, phase ->
                            viewModel.dispatch(GameAction.CastVote(voterId, ingredientId, phase))
                        },
                        onAdvancePhase = { viewModel.dispatch(GameAction.AdvanceVoteOrReveal) },
                    )
                }
            }

            Screen.REVEAL -> {
                val round = state.round
                if (round != null) {
                    RevealScreen(
                        round = round,
                        players = state.players,
                        totalRounds = state.totalRounds,
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.REVEAL)) },
                        onRequestHomeOrReset = viewModel::requestResetDialog,
                        onGoToMenu = { viewModel.dispatch(GameAction.GoToMenu) },
                    )
                }
            }

            Screen.MENU -> {
                val round = state.round
                if (round != null) {
                    MenuScreen(
                        state = state,
                        round = round,
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.MENU)) },
                        onRequestHomeOrReset = viewModel::requestResetDialog,
                        onNextRound = { viewModel.dispatch(GameAction.StartNextRound(System.currentTimeMillis())) },
                        onFinishScoreboard = { viewModel.dispatch(GameAction.GoToScoreboard) },
                    )
                }
            }

            Screen.SCOREBOARD -> ScoreboardScreen(
                state = state,
                soundEnabled = soundEnabled,
                onToggleSound = viewModel::toggleSound,
                onOpenHelp = { viewModel.dispatch(GameAction.OpenHelp(Screen.SCOREBOARD)) },
                onRestartGame = viewModel::requestResetDialog,
            )

            Screen.HELP -> HelpScreen(
                soundEnabled = soundEnabled,
                onToggleSound = viewModel::toggleSound,
                onClose = { viewModel.dispatch(GameAction.CloseHelp) },
            )
        }
    }

    if (showResetDialog) {
        ResetOrHomeDialog(
            onDismiss = viewModel::dismissResetDialog,
            onReturnHomeKeep = viewModel::confirmReturnHome,
            onResetCompletely = viewModel::confirmResetGame,
        )
    }
}
