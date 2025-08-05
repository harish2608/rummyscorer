package com.hmodugu.rummyscorer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AddRoundScoresActivity : AppCompatActivity(), OnShowSelectedListener {

    private lateinit var playerListRecyclerView: RecyclerView
    private lateinit var submitButton: Button
    private lateinit var backArrow: ImageView
    private lateinit var globalShowScoreOptionsCheckbox: CheckBox

    private var playerNames: ArrayList<String>? = null
    private var currentPlayerScores: HashMap<String, Int>? = null
    private var openDrop: Int = 0
    private var middleDrop: Int = 0
    private var fullCount: Int = 0
    private var gameTotalScore: Int = 0
    private lateinit var adapter: PlayerScoreEntryAdapter
    private var selectedShowPlayerPosition: Int = -1
    private var selectedShowPlayerName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_round_scores)

        playerListRecyclerView = findViewById(R.id.playerListRecyclerView)
        submitButton = findViewById(R.id.submitButton)
        backArrow = findViewById(R.id.backArrow)
        globalShowScoreOptionsCheckbox = findViewById(R.id.globalShowScoreOptionsCheckbox)

        playerNames = intent.getStringArrayListExtra("player_names")
        val outPlayers = intent.getStringArrayListExtra("out_players") ?: arrayListOf()
        currentPlayerScores = intent.getSerializableExtra("current_player_scores") as? HashMap<String, Int>
        openDrop = intent.getIntExtra("open_drop", 0)
        middleDrop = intent.getIntExtra("middle_drop", 0)
        fullCount = intent.getIntExtra("full_count", 0)
        gameTotalScore = intent.getIntExtra("game_total_score", 0)

        playerNames?.let {
            val activePlayers = it.filter { playerName -> !outPlayers.contains(playerName) }
            adapter = PlayerScoreEntryAdapter(activePlayers, currentPlayerScores ?: hashMapOf(), openDrop, middleDrop, fullCount, gameTotalScore, this)
            playerListRecyclerView.layoutManager = LinearLayoutManager(this)
            playerListRecyclerView.adapter = adapter

            globalShowScoreOptionsCheckbox.isChecked = true
            adapter.setShowScoreOptions(true)

            globalShowScoreOptionsCheckbox.setOnCheckedChangeListener { _, isChecked ->
                adapter.setShowScoreOptions(isChecked)
            }

            submitButton.setOnClickListener {
                val scoresWithTypes = adapter.getScores()
                val numericalScores = HashMap<String, Int>()
                val scoreTypes = HashMap<String, String>()

                var showCount = 0
                scoresWithTypes.forEach { (playerName, scorePair) ->
                    numericalScores[playerName] = scorePair.first
                    scoreTypes[playerName] = scorePair.second
                    if (scorePair.second == "R") {
                        showCount++
                    }
                }

                // Validate "Show" count
                if (showCount != 1) {
                    Toast.makeText(this, "Exactly one player must 'Show' (R).", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Validate score limit
                for ((playerName, score) in numericalScores) {
                    val scoreType = scoreTypes[playerName]
                    if (scoreType != "R" && scoreType != "D" && scoreType != "MD" && scoreType != "FC" && scoreType != "O" && score > fullCount) {
                        Toast.makeText(this, "$playerName's score ($score) cannot be greater than Full Count ($fullCount).", Toast.LENGTH_LONG).show()
                        return@setOnClickListener
                    }
                }

                val resultIntent = Intent()
                resultIntent.putExtra("round_scores", numericalScores)
                resultIntent.putExtra("round_score_types", scoreTypes)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        } ?: run {
            Toast.makeText(this, "No players found.", Toast.LENGTH_SHORT).show()
            finish()
        }

        backArrow.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onShowSelected(playerName: String, position: Int) {
        if (selectedShowPlayerPosition != -1 && selectedShowPlayerPosition != position) {
            // Clear the previously selected 'Show' player's score and re-enable their 'Show' button
            val previousPlayerName = playerNames!![selectedShowPlayerPosition]
            adapter.getScores()[previousPlayerName]?.let { scorePair ->
                adapter.getScores().toMutableMap()[previousPlayerName] = Pair(0, "") // Clear score and type
            }
            adapter.notifyItemChanged(selectedShowPlayerPosition)
        }
        selectedShowPlayerPosition = position
        selectedShowPlayerName = playerName
        adapter.setSelectedShowPlayer(selectedShowPlayerPosition)
        adapter.notifyDataSetChanged()
    }
}