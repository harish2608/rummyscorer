package com.hmodugu.rummyscorer

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.app.AlertDialog
import android.content.DialogInterface
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hmodugu.rummyscorer.OnGameDeleteListener

class ContinueGameActivity : AppCompatActivity(), com.hmodugu.rummyscorer.OnGameDeleteListener {

    private lateinit var savedGamesRecyclerView: RecyclerView
    private lateinit var gameSessionManager: GameSessionManager
    private lateinit var backArrow: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_continue_game)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        savedGamesRecyclerView = findViewById(R.id.savedGamesRecyclerView)
        gameSessionManager = GameSessionManager(this)
        backArrow = findViewById(R.id.backArrow)

        backArrow.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        displaySavedGames()
    }

    private fun displaySavedGames() {
        val savedGames = gameSessionManager.getAllGameSessions().sortedByDescending { it.lastModified }

        if (savedGames.isEmpty()) {
            // Handle no saved games case, maybe show a TextView in the RecyclerView area
            // For now, let's just show a toast
            Toast.makeText(this, "No saved games found.", Toast.LENGTH_SHORT).show()
        }

        val adapter = SavedGameAdapter(savedGames, { gameSession ->
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("game_id", gameSession.id)
            startActivity(intent)
            finish()
        }, this)
        savedGamesRecyclerView.layoutManager = LinearLayoutManager(this)
        savedGamesRecyclerView.adapter = adapter
    }

    override fun onDeleteGame(gameSession: GameSession) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Delete Game")
        builder.setMessage("Are you sure you want to delete the game '${gameSession.gameName}'?")
        builder.setPositiveButton("Yes") { dialog, which ->
            gameSessionManager.deleteGameSession(gameSession.id)
            displaySavedGames() // Refresh the list after deletion
            Toast.makeText(this, "Game '${gameSession.gameName}' deleted.", Toast.LENGTH_SHORT).show()
        }
        builder.setNegativeButton("No") { dialog, which ->
            dialog.dismiss()
        }
        builder.show()
    }
}