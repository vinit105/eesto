package com.vinit.eesto.domain.engine

import com.vinit.eesto.domain.model.GameMode
import com.vinit.eesto.domain.model.GameState
import com.vinit.eesto.domain.model.GameStatus
import com.vinit.eesto.domain.model.Player
import com.vinit.eesto.domain.model.Position
import com.vinit.eesto.domain.model.RuleMode
import com.vinit.eesto.domain.model.Token
import kotlin.random.Random

/**
 * Local rules engine for offline/pass-and-play and vs-computer matches.
 * Uses a 5x5 Eesto-style track (24 steps per token to reach the center Home).
 */
class LocalGameEngine {

    companion object {
        const val HOME_INDEX = 24
        val SAFE_CELLS = setOf(0, 4, 8, 12, 16, 20, HOME_INDEX)

        /** 5x5 grid coordinates (row, col) for each seat's 25-step track (0..24). */
        private val BASE_TRACK: List<Pair<Int, Int>> = listOf(
            // Outer ring (16)
            4 to 2, 4 to 3, 4 to 4, 3 to 4, 2 to 4, 1 to 4, 0 to 4, 0 to 3,
            0 to 2, 0 to 1, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0, 4 to 1,
            // Inner ring (8)
            3 to 1, 2 to 1, 1 to 1, 1 to 2, 1 to 3, 2 to 3, 3 to 3, 3 to 2,
            // Center home (1)
            2 to 2
        )

        fun boardCoordFor(seat: Int, positionIndex: Int): Pair<Int, Int> {
            val clamped = positionIndex.coerceIn(0, HOME_INDEX)
            val (r, c) = BASE_TRACK[clamped]
            return when (seat % 4) {
                0 -> r to c
                1 -> (4 - c) to r
                2 -> (4 - r) to (4 - c)
                else -> c to (4 - r)
            }
        }
    }

    fun createMatch(
        mode: GameMode,
        ruleMode: RuleMode,
        playerName: String,
        playerCount: Int = 2
    ): GameState {
        val count = playerCount.coerceIn(2, 4)
        val players = buildList {
            add(Player(id = "p0", displayName = playerName.ifBlank { "You" }, seat = 0))
            for (i in 1 until count) {
                val isBot = mode == GameMode.VS_COMPUTER
                val name = when {
                    isBot -> "AI Rival $i"
                    else -> "Player ${i + 1}"
                }
                add(Player(id = "p$i", displayName = name, seat = i, isBot = isBot))
            }
        }

        val tokens = players.flatMap { player ->
            (0..3).map { tokenIdx ->
                Token(
                    id = "${player.id}_t$tokenIdx",
                    ownerId = player.id,
                    seat = player.seat,
                    position = Position(0),
                    isHome = true,
                    isFinished = false
                )
            }
        }

        return GameState(
            matchId = "local_${System.currentTimeMillis()}",
            mode = mode,
            ruleMode = ruleMode,
            currentPlayerId = players.first().id,
            players = players,
            tokens = tokens,
            status = GameStatus.IN_PROGRESS,
            version = 1L,
            message = "${players.first().displayName}'s turn — roll the dice"
        )
    }

    fun rollDice(state: GameState): GameState {
        if (state.status != GameStatus.IN_PROGRESS || state.awaitMove) return state
        // Cowrie-inspired dice roll: 1..4 or 8 (bonus) in Master, 1..6 in Classic
        val roll = if (state.ruleMode == RuleMode.MASTER) {
            listOf(1, 2, 3, 4, 8)[Random.nextInt(5)]
        } else {
            Random.nextInt(1, 7)
        }

        val legalIds = state.tokens
            .filter { it.ownerId == state.currentPlayerId && !it.isFinished }
            .filter { it.position.index + roll <= HOME_INDEX }
            .map { it.id }
            .toSet()

        val currentPlayer = state.players.firstOrNull { it.id == state.currentPlayerId }
        val name = currentPlayer?.displayName ?: "Player"

        return if (legalIds.isEmpty()) {
            val nextPlayer = nextPlayerOf(state)
            state.copy(
                lastDiceRoll = roll,
                awaitMove = false,
                legalTokenIds = emptySet(),
                currentPlayerId = nextPlayer.id,
                version = state.version + 1,
                message = "$name rolled $roll (no move). ${nextPlayer.displayName}'s turn"
            )
        } else {
            state.copy(
                lastDiceRoll = roll,
                awaitMove = true,
                legalTokenIds = legalIds,
                version = state.version + 1,
                message = "$name rolled $roll — tap a glowing token"
            )
        }
    }

    fun moveToken(state: GameState, tokenId: String): GameState {
        if (state.status != GameStatus.IN_PROGRESS || !state.awaitMove) return state
        val roll = state.lastDiceRoll ?: return state
        if (tokenId !in state.legalTokenIds) return state

        val targetToken = state.tokens.firstOrNull { it.id == tokenId } ?: return state
        val newIndex = (targetToken.position.index + roll).coerceAtMost(HOME_INDEX)
        val finished = newIndex == HOME_INDEX
        val movedCoord = boardCoordFor(targetToken.seat, newIndex)
        val isSafe = newIndex in SAFE_CELLS

        var capturedSomeone = false
        val updatedTokens = state.tokens.map { token ->
            when {
                token.id == tokenId -> token.copy(
                    position = Position(newIndex),
                    isHome = newIndex == 0,
                    isFinished = finished
                )
                !isSafe && !finished && token.ownerId != targetToken.ownerId &&
                    !token.isFinished && !token.isHome &&
                    boardCoordFor(token.seat, token.position.index) == movedCoord -> {
                    capturedSomeone = true
                    token.copy(position = Position(0), isHome = true)
                }
                else -> token
            }
        }

        val currentPlayer = state.players.first { it.id == state.currentPlayerId }
        val allFinished = updatedTokens
            .filter { it.ownerId == currentPlayer.id }
            .all { it.isFinished }

        if (allFinished) {
            return state.copy(
                tokens = updatedTokens,
                status = GameStatus.COMPLETED,
                winnerId = currentPlayer.id,
                awaitMove = false,
                legalTokenIds = emptySet(),
                version = state.version + 1,
                message = "${currentPlayer.displayName} wins the match!"
            )
        }

        val extraTurn = roll == 6 || roll == 8 || capturedSomeone || finished
        val nextPlayer = if (extraTurn) currentPlayer else nextPlayerOf(state)
        val reason = when {
            finished -> "Reached Home! Extra turn for ${nextPlayer.displayName}"
            capturedSomeone -> "Captured! Extra turn for ${nextPlayer.displayName}"
            extraTurn -> "Bonus roll $roll! Extra turn for ${nextPlayer.displayName}"
            else -> "${nextPlayer.displayName}'s turn — roll the dice"
        }

        return state.copy(
            tokens = updatedTokens,
            currentPlayerId = nextPlayer.id,
            awaitMove = false,
            legalTokenIds = emptySet(),
            version = state.version + 1,
            message = reason
        )
    }

    fun pickBotMove(state: GameState): String? {
        val legal = state.tokens.filter { it.id in state.legalTokenIds }
        if (legal.isEmpty()) return null
        val roll = state.lastDiceRoll ?: 0
        // Prefer finishing, then furthest token
        return legal.maxByOrNull { token ->
            val target = token.position.index + roll
            val finishBonus = if (target == HOME_INDEX) 100 else 0
            finishBonus + target
        }?.id
    }

    private fun nextPlayerOf(state: GameState): Player {
        val idx = state.players.indexOfFirst { it.id == state.currentPlayerId }
        val nextIdx = (idx + 1) % state.players.size
        return state.players[nextIdx]
    }
}

