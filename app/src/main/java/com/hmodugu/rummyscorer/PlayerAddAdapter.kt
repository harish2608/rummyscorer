package com.hmodugu.rummyscorer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

interface OnPlayerEditListener {
    fun onPlayerEdit(position: Int, oldName: String, newName: String)
}

interface OnPlayerDeleteListener {
    fun onPlayerDelete(position: Int, playerName: String)
}

class PlayerAddAdapter(private val players: MutableList<String>, private val editListener: OnPlayerEditListener, private val deleteListener: OnPlayerDeleteListener) :
    RecyclerView.Adapter<PlayerAddAdapter.PlayerViewHolder>() {

    inner class PlayerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val playerNameTextView: TextView = itemView.findViewById(R.id.playerNameTextView)
        val editPlayerIcon: ImageView = itemView.findViewById(R.id.editPlayerIcon)
        val deletePlayerIcon: ImageView = itemView.findViewById(R.id.deletePlayerIcon)

        init {
            editPlayerIcon.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    editListener.onPlayerEdit(position, players[position], "") // newName will be set in the dialog
                }
            }
            deletePlayerIcon.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    deleteListener.onPlayerDelete(position, players[position])
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player_add, parent, false)
        return PlayerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        val playerName = players[position]
        holder.playerNameTextView.text = playerName
    }

    override fun getItemCount(): Int = players.size

    fun addPlayer(playerName: String) {
        players.add(playerName)
        notifyItemInserted(players.size - 1)
    }

    fun deletePlayer(position: Int) {
        players.removeAt(position)
        notifyItemRemoved(position)
    }

    fun editPlayer(position: Int, newName: String) {
        players[position] = newName
        notifyItemChanged(position)
    }

    fun getPlayers(): List<String> = players
}