package com.hmodugu.rummyscorer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface OnGameDeleteListener {
    fun onDeleteGame(gameSession: GameSession)
}

class SavedGameAdapter(private val gameSessions: List<GameSession>, private val onItemClick: (GameSession) -> Unit, private val onDeleteClick: OnGameDeleteListener) :
    RecyclerView.Adapter<SavedGameAdapter.SavedGameViewHolder>() {

    class SavedGameViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val gameNameTextView: TextView = itemView.findViewById(R.id.gameNameTextView)
        val playersTextView: TextView = itemView.findViewById(R.id.playersTextView)
        val scoresTextView: TextView = itemView.findViewById(R.id.scoresTextView)
        val lastModifiedTextView: TextView = itemView.findViewById(R.id.lastModifiedTextView)
        val deleteGameIcon: ImageView = itemView.findViewById(R.id.deleteGameIcon)

        fun bind(gameSession: GameSession?, onItemClick: (GameSession) -> Unit, onDeleteClick: OnGameDeleteListener) {
            if (gameSession == null) {
                // Handle null game session, e.g., hide views or set default text
                gameNameTextView.text = "Error: Game Not Found"
                playersTextView.text = ""
                scoresTextView.text = ""
                lastModifiedTextView.text = ""
                itemView.setOnClickListener(null)
                deleteGameIcon.setOnClickListener(null)
                return
            }
            gameNameTextView.text = gameSession.gameName ?: "Unnamed Game"
            playersTextView.text = "Players: ${gameSession.playerNames.joinToString(", ")}"
            scoresTextView.text = "Scores: ${gameSession.playerScores.map { "${it.key}: ${it.value}" }.joinToString(", ")}"
            lastModifiedTextView.text = "Last Modified: ${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(gameSession.lastModified))}"
            itemView.setOnClickListener { onItemClick(gameSession) }
            deleteGameIcon.setOnClickListener { onDeleteClick.onDeleteGame(gameSession) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedGameViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_game, parent, false)
        return SavedGameViewHolder(view)
    }

    override fun onBindViewHolder(holder: SavedGameViewHolder, position: Int) {
        holder.bind(gameSessions[position], onItemClick, onDeleteClick)
    }

    override fun getItemCount(): Int = gameSessions.size
}
