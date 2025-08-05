package com.hmodugu.rummyscorer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlayerListAdapter(private val players: MutableList<String>, private val selectedPlayers: MutableList<String>, private val onPlayerCheckedChange: (String, Boolean) -> Unit) :
    RecyclerView.Adapter<PlayerListAdapter.PlayerViewHolder>() {

    class PlayerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val playerCheckBox: CheckBox = itemView.findViewById(R.id.playerCheckBox)
        val playerNameTextView: TextView = itemView.findViewById(R.id.playerNameTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player, parent, false)
        return PlayerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlayerViewHolder, position: Int) {
        val playerName = players[position]
        holder.playerNameTextView.text = playerName
        holder.playerCheckBox.isChecked = selectedPlayers.contains(playerName)

        holder.playerCheckBox.setOnCheckedChangeListener { _, isChecked ->
            onPlayerCheckedChange(playerName, isChecked)
        }
    }

    override fun getItemCount(): Int = players.size

    fun addPlayer(playerName: String) {
        players.add(playerName)
        notifyItemInserted(players.size - 1)
    }

    fun getPlayers(): List<String> = players

    fun getSelectedPlayers(): List<String> = selectedPlayers
}