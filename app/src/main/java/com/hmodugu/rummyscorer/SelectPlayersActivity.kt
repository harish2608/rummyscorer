package com.hmodugu.rummyscorer

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SelectPlayersActivity : AppCompatActivity() {

    private lateinit var playersCheckboxLayout: LinearLayout
    private lateinit var startSelectedGameButton: Button

    private val allPlayers = mutableListOf<String>()
    private val selectedPlayers = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_players)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        playersCheckboxLayout = findViewById(R.id.playersCheckboxLayout)
        startSelectedGameButton = findViewById(R.id.startSelectedGameButton)

        loadAllPlayers()
        displayPlayersCheckboxes()

        startSelectedGameButton.setOnClickListener {
            if (selectedPlayers.size >= 2) {
                val resultIntent = Intent()
                resultIntent.putStringArrayListExtra("selected_player_names", ArrayList(selectedPlayers))
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(this, "Please select at least two players to start the game.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadAllPlayers() {
        val sharedPrefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val json = sharedPrefs.getString(Constants.KEY_PLAYER_NAMES, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<String>>() {}.type
            allPlayers.addAll(Gson().fromJson(json, type))
        }
    }

    private fun displayPlayersCheckboxes() {
        playersCheckboxLayout.removeAllViews()
        for (playerName in allPlayers) {
            val checkBox = CheckBox(this)
            checkBox.text = playerName
            checkBox.textSize = 18f
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedPlayers.add(playerName)
                } else {
                    selectedPlayers.remove(playerName)
                }
            }
            playersCheckboxLayout.addView(checkBox)
        }
    }
}