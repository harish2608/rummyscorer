package com.hmodugu.rummyscorer

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

class GameSessionManager(private val context: Context) {

    private val PREFS_GAME_SESSIONS = "game_sessions"
    private val KEY_GAME_SESSIONS_LIST = "game_sessions_list"
    private val gson = Gson()

    fun saveGameSession(gameSession: GameSession) {
        val sessions = getAllGameSessions().toMutableList()
        val existingSessionIndex = sessions.indexOfFirst { it.id == gameSession.id }
        if (existingSessionIndex != -1) {
            sessions[existingSessionIndex] = gameSession
        } else {
            sessions.add(gameSession)
        }
        saveAllGameSessions(sessions)
    }

    fun getGameSession(gameId: String): GameSession? {
        return getAllGameSessions().find { it.id == gameId }
    }

    fun getAllGameSessions(): List<GameSession> {
        val sharedPrefs = context.getSharedPreferences(PREFS_GAME_SESSIONS, Context.MODE_PRIVATE)
        val json = sharedPrefs.getString(KEY_GAME_SESSIONS_LIST, null)
        return if (json != null) {
            val type = object : TypeToken<List<GameSession>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    fun deleteGameSession(gameId: String) {
        val sessions = getAllGameSessions().toMutableList()
        sessions.removeAll { it.id == gameId }
        saveAllGameSessions(sessions)
    }

    private fun saveAllGameSessions(sessions: List<GameSession>) {
        val sharedPrefs = context.getSharedPreferences(PREFS_GAME_SESSIONS, Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        val json = gson.toJson(sessions)
        editor.putString(KEY_GAME_SESSIONS_LIST, json)
        editor.apply()
    }

    fun deleteAllGameSessions() {
        val sharedPrefs = context.getSharedPreferences(PREFS_GAME_SESSIONS, Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        editor.remove(KEY_GAME_SESSIONS_LIST)
        editor.apply()
    }

    fun createNewGameSession(
        playerNames: ArrayList<String>,
        gameName: String?,
        gameTotalScore: Int,
        openDrop: Int,
        middleDrop: Int,
        fullCount: Int,
        adjustReEntryScore: Boolean
    ): GameSession {
        val newGameId = UUID.randomUUID().toString()
        val playerScores = playerNames.associateWith { 0 }.toMutableMap()
        return GameSession(newGameId, playerNames, playerScores, gameName, gameTotalScore, openDrop, middleDrop, fullCount, adjustReEntryScore)
    }
}