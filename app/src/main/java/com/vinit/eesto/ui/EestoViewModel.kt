package com.vinit.eesto.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vinit.eesto.data.remote.EestoApiClient
import com.vinit.eesto.domain.engine.LocalGameEngine
import com.vinit.eesto.domain.model.AppScreen
import com.vinit.eesto.domain.model.GameMode
import com.vinit.eesto.domain.model.GameState
import com.vinit.eesto.domain.model.GameStatus
import com.vinit.eesto.domain.model.LeaderboardEntry
import com.vinit.eesto.domain.model.MatchHistoryItem
import com.vinit.eesto.domain.model.Player
import com.vinit.eesto.domain.model.RoomInfo
import com.vinit.eesto.domain.model.RuleMode
import com.vinit.eesto.domain.model.ServerStatus
import com.vinit.eesto.domain.model.SubscriptionPlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EestoUiState(
    val currentScreen: AppScreen = AppScreen.ONBOARDING,
    val displayName: String = "Guest Player",
    val selectedRuleMode: RuleMode = RuleMode.CLASSIC,
    val selectedPlayerCount: Int = 2,
    val serverStatus: ServerStatus = ServerStatus.UNKNOWN,
    val serverMessage: String = "Tap to wake server",
    val isMatchmaking: Boolean = false,
    val matchmakingStatus: String = "Searching for opponents...",
    val activeRoom: RoomInfo? = null,
    val gameState: GameState? = null,
    val isRollingDice: Boolean = false,
    val isPremium: Boolean = false,
    val matchHistory: List<MatchHistoryItem> = defaultHistory(),
    val leaderboard: List<LeaderboardEntry> = defaultLeaderboard(),
    val plans: List<SubscriptionPlan> = defaultPlans()
)

private fun defaultHistory() = listOf(
    MatchHistoryItem("h1", "vs Computer", "Classic", "Won", "Today"),
    MatchHistoryItem("h2", "Local Multiplayer", "Master", "Won", "Yesterday"),
    MatchHistoryItem("h3", "Private Room", "Classic", "2nd Place", "2 days ago")
)

private fun defaultLeaderboard() = listOf(
    LeaderboardEntry(1, "Aarav S.", 1840, 42),
    LeaderboardEntry(2, "Meera K.", 1795, 39),
    LeaderboardEntry(3, "Rohan D.", 1720, 35),
    LeaderboardEntry(4, "Ananya P.", 1685, 31),
    LeaderboardEntry(5, "Vikram N.", 1640, 28)
)

private fun defaultPlans() = listOf(
    SubscriptionPlan(
        id = "eesto_pro_monthly",
        name = "Eesto Gold Monthly",
        price = "₹149",
        period = "/ month",
        perks = listOf(
            "Ad-free matches",
            "Glossy Gold & Emerald boards",
            "Exclusive dice animations",
            "Priority private rooms"
        ),
        isPopular = true
    ),
    SubscriptionPlan(
        id = "eesto_pro_yearly",
        name = "Eesto Gold Yearly",
        price = "₹999",
        period = "/ year",
        perks = listOf(
            "Everything in Monthly",
            "Save 44% annually",
            "Royal profile badge",
            "Early access to Master events"
        )
    )
)

class EestoViewModel : ViewModel() {
    private val engine = LocalGameEngine()
    private val apiClient = EestoApiClient()

    private val _uiState = MutableStateFlow(EestoUiState())
    val uiState: StateFlow<EestoUiState> = _uiState.asStateFlow()

    init {
        wakeUpServer()
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun updateDisplayName(name: String) {
        _uiState.update { it.copy(displayName = name.take(20).ifBlank { "Guest Player" }) }
    }

    fun selectRuleMode(ruleMode: RuleMode) {
        _uiState.update { it.copy(selectedRuleMode = ruleMode) }
    }

    fun selectPlayerCount(count: Int) {
        _uiState.update { it.copy(selectedPlayerCount = count.coerceIn(2, 4)) }
    }

    fun wakeUpServer() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    serverStatus = ServerStatus.WAKING_UP,
                    serverMessage = "Waking Render server..."
                )
            }
            val result = apiClient.wakeUpServer(maxAttempts = 3, delayMs = 2500L)
            result.fold(
                onSuccess = { msg ->
                    _uiState.update {
                        it.copy(serverStatus = ServerStatus.ONLINE, serverMessage = "Server $msg")
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            serverStatus = ServerStatus.OFFLINE,
                            serverMessage = "Cold start / Offline — local play ready"
                        )
                    }
                }
            )
        }
    }

    fun startLocalMatch(mode: GameMode) {
        val current = _uiState.value
        val state = engine.createMatch(
            mode = mode,
            ruleMode = current.selectedRuleMode,
            playerName = current.displayName,
            playerCount = current.selectedPlayerCount
        )
        _uiState.update {
            it.copy(gameState = state, currentScreen = AppScreen.GAME_BOARD)
        }
    }

    fun startMatchmaking() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.MATCHMAKING,
                isMatchmaking = true,
                matchmakingStatus = "Waking server & finding players..."
            )
        }
        viewModelScope.launch {
            delay(2200L)
            if (!_uiState.value.isMatchmaking) return@launch
            _uiState.update {
                it.copy(
                    isMatchmaking = false,
                    matchmakingStatus = "Match found!"
                )
            }
            delay(600L)
            startLocalMatch(GameMode.ONLINE)
        }
    }

    fun cancelMatchmaking() {
        _uiState.update {
            it.copy(isMatchmaking = false, currentScreen = AppScreen.HOME)
        }
    }

    fun createPrivateRoom() {
        val current = _uiState.value
        val code = (1000..9999).random().toString() + "ES"
        val host = Player("p0", current.displayName, 0, isReady = true)
        _uiState.update {
            it.copy(
                activeRoom = RoomInfo(
                    roomCode = code,
                    hostId = host.id,
                    ruleMode = current.selectedRuleMode,
                    players = listOf(host)
                ),
                currentScreen = AppScreen.PRIVATE_ROOM
            )
        }
    }

    fun joinPrivateRoom(roomCode: String) {
        val current = _uiState.value
        val cleaned = roomCode.trim().uppercase().ifBlank { "4821ES" }
        val p0 = Player("p0", current.displayName, 0, isReady = true)
        val p1 = Player("p1", "Friend", 1, isReady = true)
        _uiState.update {
            it.copy(
                activeRoom = RoomInfo(
                    roomCode = cleaned,
                    hostId = p1.id,
                    ruleMode = current.selectedRuleMode,
                    players = listOf(p1, p0),
                    status = "Ready to start"
                ),
                currentScreen = AppScreen.PRIVATE_ROOM
            )
        }
    }

    fun rollDice() {
        val currentGame = _uiState.value.gameState ?: return
        if (_uiState.value.isRollingDice || currentGame.awaitMove || currentGame.status != GameStatus.IN_PROGRESS) {
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRollingDice = true) }
            delay(650L) // Smooth slow-motion dice roll pause
            val next = engine.rollDice(currentGame)
            _uiState.update { it.copy(gameState = next, isRollingDice = false) }
            maybeRunBotTurn()
        }
    }

    fun onTokenTapped(tokenId: String) {
        val currentGame = _uiState.value.gameState ?: return
        val next = engine.moveToken(currentGame, tokenId)
        if (next != currentGame) {
            _uiState.update { it.copy(gameState = next) }
            if (next.status == GameStatus.COMPLETED) {
                val winner = next.players.firstOrNull { it.id == next.winnerId }?.displayName ?: "Player"
                _uiState.update { state ->
                    state.copy(
                        matchHistory = listOf(
                            MatchHistoryItem(
                                id = "h_${System.currentTimeMillis()}",
                                mode = next.mode.label,
                                ruleMode = next.ruleMode.label,
                                result = if (next.winnerId == "p0") "Won" else "$winner won",
                                dateLabel = "Just now"
                            )
                        ) + state.matchHistory
                    )
                }
            } else {
                maybeRunBotTurn()
            }
        }
    }

    private fun maybeRunBotTurn() {
        val game = _uiState.value.gameState ?: return
        if (game.status != GameStatus.IN_PROGRESS) return
        val currentPlayer = game.players.firstOrNull { it.id == game.currentPlayerId } ?: return
        if (!currentPlayer.isBot) return

        viewModelScope.launch {
            delay(900L)
            val beforeRoll = _uiState.value.gameState ?: return@launch
            if (beforeRoll.currentPlayerId != currentPlayer.id || beforeRoll.awaitMove) return@launch
            val rolled = engine.rollDice(beforeRoll)
            _uiState.update { it.copy(gameState = rolled) }

            if (rolled.awaitMove) {
                delay(900L)
                val botToken = engine.pickBotMove(rolled)
                if (botToken != null) {
                    val moved = engine.moveToken(rolled, botToken)
                    _uiState.update { it.copy(gameState = moved) }
                    maybeRunBotTurn()
                }
            } else {
                maybeRunBotTurn()
            }
        }
    }

    fun activatePreviewSubscription() {
        _uiState.update { it.copy(isPremium = true) }
    }
}

