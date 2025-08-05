package com.hmodugu.rummyscorer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

interface OnShowSelectedListener {
    fun onShowSelected(playerName: String, position: Int)
}

class PlayerScoreEntryAdapter(private val playerNames: List<String>, private val currentPlayerScores: Map<String, Int>, private val openDrop: Int, private val middleDrop: Int, private val fullCount: Int, private val gameTotalScore: Int, private val showSelectedListener: OnShowSelectedListener) :
    RecyclerView.Adapter<PlayerScoreEntryAdapter.PlayerScoreEntryViewHolder>() {

    private val scoreEditTexts = mutableMapOf<String, EditText>()
    private val scoreTypes = mutableMapOf<String, String>()
    private var showScoreOptionsGlobally: Boolean = false
    private var selectedShowPlayerPosition: Int = -1

    fun setSelectedShowPlayer(position: Int) {
        selectedShowPlayerPosition = position
        notifyDataSetChanged()
    }

    class PlayerScoreEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val playerNameTextView: TextView = itemView.findViewById(R.id.playerNameTextView)
        val playerCurrentScoreTextView: TextView = itemView.findViewById(R.id.playerCurrentScoreTextView)
        val scoreEditText: EditText = itemView.findViewById(R.id.scoreEditText)
        val scoreOptionsLayout: LinearLayout = itemView.findViewById(R.id.scoreOptionsLayout)

        val showButton: Button = itemView.findViewById(R.id.showButton)
        val dropButton: Button = itemView.findViewById(R.id.dropButton)
        val mDropButton: Button = itemView.findViewById(R.id.mDropButton)
        val fullButton: Button = itemView.findViewById(R.id.fullButton)
        val outButton: Button = itemView.findViewById(R.id.outButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            PlayerScoreEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player_score_entry, parent, false)
        return PlayerScoreEntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlayerScoreEntryViewHolder, position: Int) {
        val playerName = playerNames[position]
        holder.playerNameTextView.text = playerName
        holder.playerCurrentScoreTextView.text = "Score: ${currentPlayerScores[playerName] ?: 0}"

        holder.scoreOptionsLayout.visibility = if (showScoreOptionsGlobally) View.VISIBLE else View.GONE

        // Set listeners for score option buttons
        holder.showButton.setOnClickListener { 
            holder.scoreEditText.setText("R")
            scoreTypes[playerName] = "R"
            showSelectedListener.onShowSelected(playerName, position)
        }
        holder.dropButton.setOnClickListener { 
            holder.scoreEditText.setText("D")
            scoreTypes[playerName] = "D"
        }
        holder.mDropButton.setOnClickListener { 
            holder.scoreEditText.setText("MD")
            scoreTypes[playerName] = "MD"
        }
        holder.fullButton.setOnClickListener { 
            holder.scoreEditText.setText("FC")
            scoreTypes[playerName] = "FC"
        }
        holder.outButton.setOnClickListener { 
            holder.scoreEditText.setText("O")
            scoreTypes[playerName] = "O"
        }

        // Enable/disable show button based on selection
        holder.showButton.isEnabled = (selectedShowPlayerPosition == -1 || selectedShowPlayerPosition == position)

        scoreEditTexts[playerName] = holder.scoreEditText
    }

    override fun getItemCount(): Int = playerNames.size

    fun getScores(): Map<String, Pair<Int, String>> {
        val scores = mutableMapOf<String, Pair<Int, String>>()
        scoreEditTexts.forEach { (playerName, editText) ->
            val scoreText = editText.text.toString()
            val numericalScore = when (scoreText) {
                "R" -> 0
                "D" -> openDrop
                "MD" -> middleDrop
                "FC" -> fullCount
                "O" -> gameTotalScore
                else -> scoreText.toIntOrNull() ?: 0
            }
            val type = scoreTypes[playerName] ?: numericalScore.toString()
            scores[playerName] = Pair(numericalScore, type)
        }
        return scores
    }

    fun setShowScoreOptions(show: Boolean) {
        showScoreOptionsGlobally = show
        notifyDataSetChanged()
    }
}