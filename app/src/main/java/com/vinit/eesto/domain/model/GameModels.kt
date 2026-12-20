package com.vinit.eesto.domain.model

enum class GameStatus {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

enum class GameMode(val label: String, val subtitle: String) {
    ONLINE("Play Online", "Match with real players"),
    PRIVATE_ROOM("Play with Friends", "Create or join a room"),
    VS_COMPUTER("Play vs Computer", "Challenge smart AI"),
    LOCAL("Local Multiplayer", "Pass & play on one device")
}

enum class RuleMode(val label: String) {
    CLASSIC("Classic"),
    MASTER("Master")
}

data class Position(
    val index: Int
)

data class Player(
    val id: String,
    val displayName: String,
    val seat: Int,
    val isBot: Boolean = false,
    val isReady: Boolean = true,
    val avatarInitials: String = displayName.take(2).uppercase()
)

data class Token(
    val id: String,
    val ownerId: String,
    val seat: Int,
    val position: Position,
    val isHome: Boolean = false,
    val isFinished: Boolean = false
)

data class GameState(
    val matchId: String,
    val mode: GameMode,
    val ruleMode: RuleMode,
    val currentPlayerId: String,
    val players: List<Player>,
    val tokens: List<Token>,
    val status: GameStatus,
    val version: Long,
    val lastDiceRoll: Int? = null,
    val awaitMove: Boolean = false,
    val legalTokenIds: Set<String> = emptySet(),
    val winnerId: String? = null,
    val message: String = "Roll the dice to begin"
)

data class RoomInfo(
    val roomCode: String,
    val hostId: String,
    val ruleMode: RuleMode,
    val players: List<Player>,
    val status: String = "Waiting for players"
)

data class MatchHistoryItem(
    val id: String,
    val mode: String,
    val ruleMode: String,
    val result: String,
    val dateLabel: String
)

data class LeaderboardEntry(
    val rank: Int,
    val displayName: String,
    val rating: Int,
    val wins: Int
)

data class SubscriptionPlan(
    val id: String,
    val name: String,
    val price: String,
    val period: String,
    val perks: List<String>,
    val isPopular: Boolean = false
)

enum class ServerStatus {
    UNKNOWN,
    WAKING_UP,
    ONLINE,
    OFFLINE
}

enum class AppScreen {
    ONBOARDING,
    HOME,
    MATCHMAKING,
    PRIVATE_ROOM,
    GAME_BOARD,
    PROFILE_SOCIAL,
    SUBSCRIPTION
}

