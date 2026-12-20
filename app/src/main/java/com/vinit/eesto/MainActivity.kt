package com.vinit.eesto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.vinit.eesto.domain.model.AppScreen
import com.vinit.eesto.domain.model.GameMode
import com.vinit.eesto.ui.EestoViewModel
import com.vinit.eesto.ui.components.GlossyBackdrop
import com.vinit.eesto.ui.screens.GameBoardScreen
import com.vinit.eesto.ui.screens.HomeScreen
import com.vinit.eesto.ui.screens.MatchmakingScreen
import com.vinit.eesto.ui.screens.OnboardingScreen
import com.vinit.eesto.ui.screens.PrivateRoomScreen
import com.vinit.eesto.ui.screens.ProfileSocialScreen
import com.vinit.eesto.ui.screens.SubscriptionScreen
import com.vinit.eesto.ui.theme.EestoTheme

class MainActivity : ComponentActivity() {
    private val viewModel: EestoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EestoTheme {
                val state by viewModel.uiState.collectAsState()

                GlossyBackdrop {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                    ) {
                        AnimatedContent(
                            targetState = state.currentScreen,
                            transitionSpec = {
                                (fadeIn(tween(460, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.96f,
                                        animationSpec = tween(460, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(tween(300, easing = FastOutSlowInEasing)) +
                                        scaleOut(
                                            targetScale = 1.02f,
                                            animationSpec = tween(300, easing = FastOutSlowInEasing)
                                        ))
                            },
                            label = "screen_transition"
                        ) { screen ->
                            when (screen) {
                                AppScreen.ONBOARDING -> OnboardingScreen(
                                    displayName = state.displayName,
                                    serverStatus = state.serverStatus,
                                    serverMessage = state.serverMessage,
                                    onWakeServer = viewModel::wakeUpServer,
                                    onContinueAsGuest = { name ->
                                        viewModel.updateDisplayName(name)
                                        viewModel.navigateTo(AppScreen.HOME)
                                    }
                                )

                                AppScreen.HOME -> HomeScreen(
                                    displayName = state.displayName,
                                    selectedRuleMode = state.selectedRuleMode,
                                    selectedPlayerCount = state.selectedPlayerCount,
                                    serverStatus = state.serverStatus,
                                    serverMessage = state.serverMessage,
                                    isPremium = state.isPremium,
                                    onWakeServer = viewModel::wakeUpServer,
                                    onSelectRuleMode = viewModel::selectRuleMode,
                                    onSelectPlayerCount = viewModel::selectPlayerCount,
                                    onPlayMode = { mode ->
                                        when (mode) {
                                            GameMode.ONLINE -> viewModel.startMatchmaking()
                                            GameMode.PRIVATE_ROOM -> viewModel.navigateTo(AppScreen.PRIVATE_ROOM)
                                            GameMode.VS_COMPUTER,
                                            GameMode.LOCAL -> viewModel.startLocalMatch(mode)
                                        }
                                    },
                                    onNavigate = viewModel::navigateTo
                                )

                                AppScreen.MATCHMAKING -> MatchmakingScreen(
                                    ruleMode = state.selectedRuleMode,
                                    playerCount = state.selectedPlayerCount,
                                    statusText = state.matchmakingStatus,
                                    onCancel = viewModel::cancelMatchmaking
                                )

                                AppScreen.PRIVATE_ROOM -> PrivateRoomScreen(
                                    roomInfo = state.activeRoom,
                                    onCreateRoom = viewModel::createPrivateRoom,
                                    onJoinRoom = viewModel::joinPrivateRoom,
                                    onStartMatch = { viewModel.startLocalMatch(GameMode.PRIVATE_ROOM) },
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                )

                                AppScreen.GAME_BOARD -> {
                                    val game = state.gameState
                                    if (game != null) {
                                        GameBoardScreen(
                                            gameState = game,
                                            isRollingDice = state.isRollingDice,
                                            onRollDice = viewModel::rollDice,
                                            onTokenTapped = viewModel::onTokenTapped,
                                            onRematch = { viewModel.startLocalMatch(game.mode) },
                                            onExit = { viewModel.navigateTo(AppScreen.HOME) }
                                        )
                                    }
                                }

                                AppScreen.PROFILE_SOCIAL -> ProfileSocialScreen(
                                    displayName = state.displayName,
                                    isPremium = state.isPremium,
                                    matchHistory = state.matchHistory,
                                    leaderboard = state.leaderboard,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                )

                                AppScreen.SUBSCRIPTION -> SubscriptionScreen(
                                    isPremium = state.isPremium,
                                    plans = state.plans,
                                    onSubscribe = viewModel::activatePreviewSubscription,
                                    onBack = { viewModel.navigateTo(AppScreen.HOME) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
