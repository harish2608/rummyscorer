package com.hmodugu.rummyscorer

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hmodugu.rummyscorer.GameSession
import com.hmodugu.rummyscorer.GameSessionManager
import com.hmodugu.rummyscorer.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GameActivity : AppCompatActivity() {

    private lateinit var gameNameTextView: TextView
    private lateinit var gameScoreValue: TextView
    private lateinit var openDropValue: TextView
    private lateinit var middleDropValue: TextView
    private lateinit var fullCountValue: TextView
    private lateinit var roundsCompletedTextView: TextView
    private lateinit var playerTabsContainer: LinearLayout
    private lateinit var enterScoreButton: Button
    private lateinit var reEntryButton: Button
    private lateinit var scoreTableRecyclerView: RecyclerView
    private lateinit var scoreTableAdapter: ScoreTableAdapter
    private lateinit var backButton: ImageView
    private lateinit var eyeIcon: ImageView
    private lateinit var gameScoreLabel: TextView
    private lateinit var openDropLabel: TextView
    private lateinit var middleDropLabel: TextView
    private lateinit var fullCountLabel: TextView

    private var gameDetailsVisible = true

    private var playerNames: ArrayList<String>? = null
    private var gameSession: GameSession? = null
    private lateinit var gameSessionManager: GameSessionManager

    private var gameName: String? = null
    private var gameTotalScore: Int = 0
    private var openDrop: Int = 0
    private var middleDrop: Int = 0
    private var fullCount: Int = 0
    private var adjustReEntryScore: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        gameSessionManager = GameSessionManager(this)

        gameNameTextView = findViewById(R.id.gameNameTextView)
        gameScoreValue = findViewById(R.id.gameScoreValue)
        openDropValue = findViewById(R.id.openDropValue)
        middleDropValue = findViewById(R.id.middleDropValue)
        fullCountValue = findViewById(R.id.fullCountValue)
        roundsCompletedTextView = findViewById(R.id.roundsCompletedTextView)
        playerTabsContainer = findViewById(R.id.playerTabsContainer)
        enterScoreButton = findViewById(R.id.enterScoreButton)
        reEntryButton = findViewById(R.id.reEntryButton)
        scoreTableRecyclerView = findViewById(R.id.scoreTableRecyclerView)
        backButton = findViewById(R.id.backButton)
        eyeIcon = findViewById(R.id.eyeIcon)
        gameScoreLabel = findViewById(R.id.gameScoreLabel)
        openDropLabel = findViewById(R.id.openDropLabel)
        middleDropLabel = findViewById(R.id.middleDropLabel)
        fullCountLabel = findViewById(R.id.fullCountLabel)

        val gameId = intent.getStringExtra("game_id")
        if (gameId != null) {
            gameSession = gameSessionManager.getGameSession(gameId)
            gameSession?.let { session ->
                playerNames = session.playerNames
                gameName = session.gameName
                gameTotalScore = session.gameTotalScore
                openDrop = session.openDrop
                middleDrop = session.middleDrop
                fullCount = session.fullCount
                adjustReEntryScore = session.adjustReEntryScore
                // Populate UI with loaded session data
                updateScoreTable()
                gameNameTextView.text = session.gameName?.replace("Game_", "") // Set game name here
            } ?: run {
                Toast.makeText(this, "Game session not found.", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            playerNames = intent.getStringArrayListExtra("player_names")
            gameName = intent.getStringExtra("game_name")
            gameTotalScore = intent.getIntExtra("game_total_score", 0)
            openDrop = intent.getIntExtra("open_drop", 0)
            middleDrop = intent.getIntExtra("middle_drop", 0)
            fullCount = intent.getIntExtra("full_count", 0)
            adjustReEntryScore = intent.getBooleanExtra("adjust_re_entry_score", false)

            playerNames?.let { names ->
                gameSession = gameSessionManager.createNewGameSession(
                    names,
                    gameName,
                    gameTotalScore,
                    openDrop,
                    middleDrop,
                    fullCount,
                    adjustReEntryScore
                )
                gameSession?.let { session -> gameSessionManager.saveGameSession(session) }
                updateScoreTable()
                gameNameTextView.text = gameName // Set game name here
            } ?: run {
                Toast.makeText(this, "No players provided to start a new game.", Toast.LENGTH_SHORT)
                    .show()
                finish()
            }
        }


        // backButton and eyeIcon listeners will be added here after re-initialization

        backButton.setOnClickListener {
            val intent = Intent(this, ContinueGameActivity::class.java)
            startActivity(intent)
            finish()
        }

        eyeIcon.setOnClickListener {
            gameDetailsVisible = !gameDetailsVisible
            val visibility = if (gameDetailsVisible) View.VISIBLE else View.GONE
            gameScoreLabel.visibility = visibility
            gameScoreValue.visibility = visibility
            openDropLabel.visibility = visibility
            openDropValue.visibility = visibility
            middleDropLabel.visibility = visibility
            middleDropValue.visibility = visibility
            fullCountLabel.visibility = visibility
            fullCountValue.visibility = visibility

            if (gameDetailsVisible) {
                eyeIcon.setImageResource(R.drawable.ic_eye_white_24dp)
            } else {
                eyeIcon.setImageResource(R.drawable.ic_eye_with_cross_24dp)
            }
        }

        enterScoreButton.setOnClickListener {
            val intent = Intent(this, AddRoundScoresActivity::class.java)
            intent.putStringArrayListExtra("player_names", playerNames)
            gameSession?.playerScores?.let { intent.putExtra("current_player_scores", HashMap(it)) }
            intent.putExtra("open_drop", openDrop)
            intent.putExtra("middle_drop", middleDrop)
            intent.putExtra("full_count", fullCount)
            intent.putExtra("game_total_score", gameTotalScore)
            intent.putStringArrayListExtra("out_players", ArrayList(gameSession?.outPlayers ?: listOf()))
            startActivityForResult(intent, ADD_ROUND_SCORES_REQUEST_CODE)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ADD_ROUND_SCORES_REQUEST_CODE && resultCode == RESULT_OK) {
            val scores = data?.getSerializableExtra("round_scores") as? HashMap<String, Int>
            val scoreTypes = data?.getSerializableExtra("round_score_types") as? HashMap<String, String>
            scores?.let {
                gameSession?.addRound(it, scoreTypes ?: hashMapOf())
                gameSession?.let { session ->
                    // Check for permanently eliminated players
                    val playersToPermanentlyEliminate = mutableListOf<String>()
                    session.eliminationRounds.keys.forEach { playerName ->
                        val eliminationRound = session.eliminationRounds[playerName] ?: 0
                        if (eliminationRound < session.rounds.size && !session.outPlayers.contains(playerName)) {
                            playersToPermanentlyEliminate.add(playerName)
                        }
                    }
                    playersToPermanentlyEliminate.forEach { playerName ->
                        session.outPlayers.add(playerName)
                        session.eliminationRounds.remove(playerName)
                    }

                    // Update outPlayers based on current total scores
                    session.playerNames.forEach { playerName ->
                        val totalScore = session.playerScores[playerName] ?: 0
                        if (totalScore >= session.gameTotalScore && !session.outPlayers.contains(playerName)) {
                            session.outPlayers.add(playerName)
                            session.eliminationRounds[playerName] = session.rounds.size
                        }
                    }
                    // After adding the round and updating outPlayers, iterate through all rounds
                    // and set scoreType to "X" for eliminated players in subsequent rounds
                    session.rounds.forEachIndexed { roundIndex, round ->
                        session.outPlayers.forEach { eliminatedPlayer ->
                            if ((roundIndex + 1) > (session.eliminationRounds[eliminatedPlayer] ?: 0)) {
                                round.scoreTypes[eliminatedPlayer] = "X"
                            }
                        }
                    }
                    gameSessionManager.saveGameSession(session)
                }
                updateScoreTable()
            }
        }
    }

    companion object {
        private const val ADD_ROUND_SCORES_REQUEST_CODE = 1
    }

    private fun updateScoreTable() {
        gameSession?.let { session ->
            val activePlayersCount = session.playerNames.size - session.outPlayers.size
            val isGameOver = activePlayersCount <= 1

            val nextDealerIndex = session.rounds.size % session.playerNames.size
            var nextDealerName = session.playerNames[nextDealerIndex]
            var winnerName: String? = null

            if (isGameOver) {
                winnerName = session.playerNames.firstOrNull { !session.outPlayers.contains(it) }
            } else {
                // If the calculated next dealer is out, the previous dealer deals again
                if (session.outPlayers.contains(nextDealerName)) {
                    val previousDealerIndex = (session.rounds.size - 1 + session.playerNames.size) % session.playerNames.size
                    nextDealerName = session.playerNames[previousDealerIndex]
                }
            }

            scoreTableAdapter = ScoreTableAdapter(session.playerNames, session.rounds, session.playerScores, session.outPlayers, session.gameTotalScore, session.eliminationRounds ?: hashMapOf(), isGameOver, nextDealerName, winnerName)
            scoreTableRecyclerView.layoutManager = LinearLayoutManager(this)
            scoreTableRecyclerView.adapter = scoreTableAdapter
            roundsCompletedTextView.text = "Rounds Completed: ${session.rounds.size}"

            if (isGameOver) {
                enterScoreButton.text = "GAME OVER"
                enterScoreButton.isEnabled = false
                enterScoreButton.backgroundTintList = resources.getColorStateList(R.color.gray_button_tint, theme)
                reEntryButton.visibility = View.GONE
            } else {
                enterScoreButton.text = "ENTER SCORE"
                enterScoreButton.isEnabled = true
                enterScoreButton.backgroundTintList = resources.getColorStateList(R.color.blue_button_tint, theme)
                if (session.outPlayers.size == 1 && session.eliminationRounds.containsKey(session.outPlayers.first()) && (session.eliminationRounds[session.outPlayers.first()] == session.rounds.size || session.eliminationRounds[session.outPlayers.first()] == session.rounds.size -1)) {
                    val activePlayerScores = session.playerScores.filterKeys { playerName -> !session.outPlayers.contains(playerName) }.values
                    val reEntryScore = (activePlayerScores.maxOrNull() ?: 0) + 1
                    if (session.gameTotalScore - reEntryScore >= session.openDrop) {
                        reEntryButton.visibility = View.GONE
                    } else {
                        reEntryButton.visibility = View.GONE
                    }
                } else {
                    reEntryButton.visibility = View.GONE
                }
            }

            reEntryButton.setOnClickListener {
                val eliminatedPlayers = session.outPlayers
                if (eliminatedPlayers.isNotEmpty()) {
                    val builder = AlertDialog.Builder(this)
                    builder.setTitle("Re-Enter Player")

                    val playerNamesArray = eliminatedPlayers.toTypedArray()
                    builder.setItems(playerNamesArray) { dialog, which ->
                        val selectedPlayer = playerNamesArray[which]
                        val activePlayerScores = session.playerScores.filterKeys { playerName -> !session.outPlayers.contains(playerName) }.values
                        val reEntryScore = (activePlayerScores.maxOrNull() ?: 0) + 1

                        val confirmBuilder = AlertDialog.Builder(this)
                        confirmBuilder.setTitle("Confirm Re-Entry")
                        confirmBuilder.setMessage("Are you sure you want to re-enter $selectedPlayer with score $reEntryScore?")
                        confirmBuilder.setPositiveButton("Yes") { confirmDialog, confirmWhich ->
                            // Remove from outPlayers
                            session.outPlayers.remove(selectedPlayer)
                            // Reset score to reEntryScore
                            session.playerScores[selectedPlayer] = reEntryScore
                            // Remove from eliminationRounds
                            session.eliminationRounds.remove(selectedPlayer)
                            gameSessionManager.saveGameSession(session)
                            updateScoreTable()
                            Toast.makeText(this, "$selectedPlayer re-entered with score $reEntryScore.", Toast.LENGTH_SHORT).show()
                        }
                        confirmBuilder.setNegativeButton("No") { confirmDialog, confirmWhich ->
                            confirmDialog.dismiss()
                        }
                        confirmBuilder.show()
                    }
                    builder.show()
                } else {
                    Toast.makeText(this, "No eliminated players to re-enter.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
