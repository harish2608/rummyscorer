package com.hmodugu.rummyscorer

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import androidx.recyclerview.widget.RecyclerView

class ScoreTableAdapter(
    private val playerNames: List<String>,
    private val rounds: List<Round>,
    private val playerTotals: Map<String, Int>,
    private val outPlayers: List<String>,
    private val gameTotalScore: Int,
    private val eliminationRounds: Map<String, Int>,
    private val isGameOver: Boolean,
    private val nextDealerName: String,
    private val winnerName: String?
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_ROUND = 1
        private const val VIEW_TYPE_TOTAL = 2
    }

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val headerContainer: LinearLayout = view.findViewById(R.id.headerContainer)
    }

    class ScoreRowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val playerScoresContainer: LinearLayout = view.findViewById(R.id.playerScoresContainer)
        val scoreRowLayout: LinearLayout = view.findViewById(R.id.scoreRowLayout)
    }

    override fun getItemViewType(position: Int): Int {
        return when (position) {
            0 -> VIEW_TYPE_HEADER
            rounds.size + 1 -> if (rounds.size >= 2) VIEW_TYPE_TOTAL else throw IllegalArgumentException("Total row not visible yet")
            else -> VIEW_TYPE_ROUND
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_score_header, parent, false)
                HeaderViewHolder(view)
            }
            VIEW_TYPE_ROUND -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_score_row, parent, false)
                ScoreRowViewHolder(view)
            }
            VIEW_TYPE_TOTAL -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_score_row, parent, false)
                ScoreRowViewHolder(view)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder.itemViewType) {
            VIEW_TYPE_HEADER -> {
                val headerHolder = holder as HeaderViewHolder
                headerHolder.headerContainer.removeAllViews()

                playerNames.forEach { playerName ->
                    val nameTextView = TextView(holder.itemView.context).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            setMargins(4, 4, 4, 4)
                        }
                        text = if (playerName == nextDealerName && !isGameOver) "$playerName*" else if (playerName == winnerName && isGameOver) "$playerName*" else playerName
                        textSize = 8f * holder.itemView.context.resources.displayMetrics.scaledDensity
                        if ((playerTotals[playerName] ?: 0) >= gameTotalScore) {
                            setTextColor(Color.GRAY)
                        } else if (isGameOver && !outPlayers.contains(playerName)) {
                            setTextColor(Color.GREEN)
                        } else {
                            setTextColor(Color.WHITE)
                        }
                        gravity = Gravity.CENTER
                        setPadding(2, 2, 2, 2)
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setTypeface(null, android.graphics.Typeface.BOLD)
                        background = holder.itemView.context.getDrawable(R.drawable.cell_border)
                    }
                    headerHolder.headerContainer.addView(nameTextView)
                }
            }
            VIEW_TYPE_ROUND -> {
                val scoreRowHolder = holder as ScoreRowViewHolder
                scoreRowHolder.playerScoresContainer.removeAllViews()

                val round = rounds[position - 1] // -1 because header is at position 0

                playerNames.forEach { playerName ->
                    val score = round.scores[playerName]
                    val scoreType = round.scoreTypes[playerName]
                    val scoreTextView = TextView(holder.itemView.context).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            setMargins(4, 4, 4, 4)
                        }
                        text = if (eliminationRounds.containsKey(playerName) && (position + 1) > (eliminationRounds[playerName] ?: 0)) "X" else (round.scoreTypes[playerName] ?: score.toString())
                        textSize = 8f * holder.itemView.context.resources.displayMetrics.scaledDensity
                        if (isGameOver && !outPlayers.contains(playerName)) {
                            setTextColor(Color.GREEN)
                        } else if (scoreType == "R") {
                            setTextColor(Color.parseColor("#FFD700")) // Gold color
                        } else {
                            setTextColor(Color.WHITE)
                        }
                        gravity = Gravity.CENTER
                        setPadding(2, 2, 2, 2)
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        background = holder.itemView.context.getDrawable(R.drawable.cell_background)
                    }
                    scoreRowHolder.playerScoresContainer.addView(scoreTextView)
                }
            }
            VIEW_TYPE_TOTAL -> {
                val scoreRowHolder = holder as ScoreRowViewHolder
                scoreRowHolder.playerScoresContainer.removeAllViews()
                scoreRowHolder.scoreRowLayout.setBackgroundColor(Color.BLACK)

                playerNames.forEach { playerName ->
                    val totalScore = playerTotals[playerName] ?: 0
                    val scoreTextView = TextView(holder.itemView.context).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            setMargins(4, 4, 4, 4)
                        }
                        text = if (totalScore >= gameTotalScore) "OUT" else totalScore.toString()
                        textSize = 8f * holder.itemView.context.resources.displayMetrics.scaledDensity
                        if (totalScore >= gameTotalScore) {
                            setTextColor(Color.GRAY)
                        } else if (isGameOver && !outPlayers.contains(playerName)) {
                            setTextColor(Color.GREEN)
                        } else {
                            setTextColor(Color.WHITE)
                        }
                        gravity = Gravity.CENTER
                        setPadding(2, 2, 2, 2)
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        if (outPlayers.contains(playerName)) {
                            setBackgroundColor(Color.GRAY)
                        }
                        background = holder.itemView.context.getDrawable(R.drawable.cell_border)
                    }
                    scoreRowHolder.playerScoresContainer.addView(scoreTextView)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return if (rounds.size >= 2) {
            rounds.size + 2 // +1 for header, +1 for total row
        } else {
            rounds.size + 1 // +1 for header
        }
    }
}