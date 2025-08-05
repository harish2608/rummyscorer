package com.hmodugu.rummyscorer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.view.View
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.activity.result.contract.ActivityResultContracts

class NewGameActivity : AppCompatActivity() {

    private lateinit var selectPlayersButton: Button
    private lateinit var gameNameEditText: EditText
    private lateinit var useAutoGenerateNameCheckBox: CheckBox
    private lateinit var gameTotalScoreEditText: EditText
    private lateinit var openDropEditText: EditText
    private lateinit var middleDropEditText: EditText
    private lateinit var fullCountEditText: EditText
    private lateinit var adjustReEntryScoreCheckBox: CheckBox
    private lateinit var backArrow: ImageView
    private lateinit var startGameButton: Button

    private var selectedPlayersFromSelection: ArrayList<String>? = null

    private val getOrderedPlayersResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedPlayersFromSelection = result.data?.getStringArrayListExtra("selected_player_names")
            if (selectedPlayersFromSelection != null && selectedPlayersFromSelection!!.isNotEmpty()) {
                startGameButton.visibility = View.VISIBLE
            } else {
                startGameButton.visibility = View.GONE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_new_game)

        gameNameEditText = findViewById(R.id.gameNameEditText)
        useAutoGenerateNameCheckBox = findViewById(R.id.useAutoGenerateNameCheckBox)
        gameTotalScoreEditText = findViewById(R.id.gameTotalScoreEditText)
        openDropEditText = findViewById(R.id.openDropEditText)
        middleDropEditText = findViewById(R.id.middleDropEditText)
        fullCountEditText = findViewById(R.id.fullCountEditText)
        adjustReEntryScoreCheckBox = findViewById(R.id.adjustReEntryScoreCheckBox)
        selectPlayersButton = findViewById(R.id.selectPlayersButton)
        backArrow = findViewById(R.id.backArrow)
        startGameButton = findViewById(R.id.startGameButton)

        // Set initial state for auto-generated name
        if (useAutoGenerateNameCheckBox.isChecked) {
            generateGameName()
            gameNameEditText.isEnabled = false
        }

        useAutoGenerateNameCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                generateGameName()
                gameNameEditText.isEnabled = false
            } else {
                gameNameEditText.setText("")
                gameNameEditText.isEnabled = true
            }
        }

        selectPlayersButton.setOnClickListener {
            val intent = Intent(this, SelectAndOrderPlayersActivity::class.java)
            getOrderedPlayersResult.launch(intent)
        }

        startGameButton.setOnClickListener {
            selectedPlayersFromSelection?.let { players ->
                val intent = Intent(this, GameActivity::class.java)
                intent.putStringArrayListExtra("player_names", players)
                intent.putExtra("game_name", gameNameEditText.text.toString())
                intent.putExtra("game_total_score", gameTotalScoreEditText.text.toString().toIntOrNull() ?: 0)
                intent.putExtra("open_drop", openDropEditText.text.toString().toIntOrNull() ?: 0)
                intent.putExtra("middle_drop", middleDropEditText.text.toString().toIntOrNull() ?: 0)
                intent.putExtra("full_count", fullCountEditText.text.toString().toIntOrNull() ?: 0)
                intent.putExtra("adjust_re_entry_score", adjustReEntryScoreCheckBox.isChecked)
                startActivity(intent)
                finish()
            } ?: run {
                Toast.makeText(this, "Please select players first.", Toast.LENGTH_SHORT).show()
            }
        }

        backArrow.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun generateGameName() {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
        val currentTime = dateFormat.format(Date())
        gameNameEditText.setText("Game_$currentTime")
    }
}