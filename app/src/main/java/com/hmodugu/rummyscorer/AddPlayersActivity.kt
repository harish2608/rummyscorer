package com.hmodugu.rummyscorer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import android.app.AlertDialog
import android.content.DialogInterface
import android.widget.LinearLayout
import android.text.InputType
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hmodugu.rummyscorer.Constants
import com.hmodugu.rummyscorer.R

class AddPlayersActivity : AppCompatActivity(), OnPlayerEditListener, OnPlayerDeleteListener {

    private lateinit var playerNameEditText: EditText
    private lateinit var addPlayerButton: Button
    private lateinit var playersRecyclerView: RecyclerView
    private lateinit var backArrow: ImageView

    private lateinit var playerListAdapter: PlayerAddAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_players)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        playerNameEditText = findViewById(R.id.playerNameEditText)
        addPlayerButton = findViewById(R.id.addPlayerButton)
        playersRecyclerView = findViewById(R.id.playersRecyclerView)
        backArrow = findViewById(R.id.backArrow)

        val loadedPlayers = loadPlayers()
        playerListAdapter = PlayerAddAdapter(loadedPlayers.toMutableList(), this, this)
        playersRecyclerView.layoutManager = LinearLayoutManager(this)
        playersRecyclerView.adapter = playerListAdapter

        addPlayerButton.setOnClickListener {
            val playerName = playerNameEditText.text.toString().trim()
            if (playerName.isNotEmpty() && !playerListAdapter.getPlayers().contains(playerName)) {
                playerListAdapter.addPlayer(playerName)
                savePlayers()
                playerNameEditText.text.clear()
            } else if (playerListAdapter.getPlayers().contains(playerName)) {
                Toast.makeText(this, "Player already exists.", Toast.LENGTH_SHORT).show()
            }
        }

        backArrow.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onPlayerDelete(position: Int, playerName: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Delete Player")
        builder.setMessage("Are you sure you want to delete $playerName?")
        builder.setPositiveButton("Yes") { dialog, which ->
            playerListAdapter.deletePlayer(position)
            savePlayers()
            Toast.makeText(this, "$playerName deleted.", Toast.LENGTH_SHORT).show()
        }
        builder.setNegativeButton("No") { dialog, which ->
            dialog.dismiss()
        }
        builder.show()
    }

    override fun onPlayerEdit(position: Int, oldName: String, newName: String) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Edit Player Name")

        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_TEXT
        input.setText(oldName)
        builder.setView(input)

        builder.setPositiveButton("OK") { dialog, which ->
            val editedName = input.text.toString().trim()
            if (editedName.isNotEmpty() && editedName != oldName) {
                if (!playerListAdapter.getPlayers().contains(editedName)) {
                    playerListAdapter.editPlayer(position, editedName)
                    savePlayers()
                } else {
                    Toast.makeText(this, "Player with this name already exists.", Toast.LENGTH_SHORT).show()
                }
            } else if (editedName.isEmpty()) {
                Toast.makeText(this, "Player name cannot be empty.", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, which -> dialog.cancel() }

        builder.show()
    }

    private fun savePlayers() {
        val sharedPrefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        val json = Gson().toJson(playerListAdapter.getPlayers())
        editor.putString(Constants.KEY_PLAYER_NAMES, json)
        editor.apply()
    }

    private fun loadPlayers(): List<String> {
        val sharedPrefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val json = sharedPrefs.getString(Constants.KEY_PLAYER_NAMES, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<String>>() {}.type
            Gson().fromJson(json, type)
        } else {
            emptyList()
        }
    }
}