package com.hmodugu.rummyscorer

import java.util.Date

data class GameSession(
    val id: String,
    val playerNames: ArrayList<String>,
    val playerScores: MutableMap<String, Int>,
    val gameName: String? = null,
    val gameTotalScore: Int = 0,
    val openDrop: Int = 0,
    val middleDrop: Int = 0,
    val fullCount: Int = 0,
    val adjustReEntryScore: Boolean = false,
    val rounds: MutableList<Round> = mutableListOf(),
    val outPlayers: MutableList<String> = mutableListOf(),
    val eliminationRounds: MutableMap<String, Int> = mutableMapOf(),
    var lastModified: Long = Date().time
) {
    fun addRound(scores: MutableMap<String, Int>, scoreTypes: MutableMap<String, String>) {
        val newRound = Round(scores, scoreTypes)
        rounds.add(newRound)
        // Update playerScores based on the new round
        scores.forEach { (playerName, score) ->
            playerScores[playerName] = (playerScores[playerName] ?: 0) + score
        }
    }
}