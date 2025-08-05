package com.hmodugu.rummyscorer

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson

class SelectAndOrderPlayersActivity : AppCompatActivity() {

    private lateinit var playersRecyclerView: RecyclerView
    private lateinit var doneSelectingPlayersFab: FloatingActionButton
    private lateinit var addPlayerFab: FloatingActionButton
    private lateinit var playerListAdapter: PlayerListAdapter
    private lateinit var selectedPlayersContainer: LinearLayout
    private lateinit var backArrow: ImageView

    private var allPlayers: MutableList<String> = mutableListOf()
    private var selectedPlayers: MutableList<String> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_and_order_players)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        playersRecyclerView = findViewById(R.id.playersRecyclerView)
        doneSelectingPlayersFab = findViewById(R.id.doneSelectingPlayersFab)
        addPlayerFab = findViewById(R.id.addPlayerFab)
        selectedPlayersContainer = findViewById(R.id.selectedPlayersContainer)
        backArrow = findViewById(R.id.backArrow)

        loadAllPlayers()

        playerListAdapter = PlayerListAdapter(allPlayers, selectedPlayers) { player, isChecked ->
            if (isChecked) {
                if (!selectedPlayers.contains(player)) {
                    selectedPlayers.add(player)
                }
            } else {
                selectedPlayers.remove(player)
            }
            updateSelectedPlayersChips()
        }
        playersRecyclerView.layoutManager = LinearLayoutManager(this)
        playersRecyclerView.adapter = playerListAdapter

        updateSelectedPlayersChips()

        doneSelectingPlayersFab.setOnClickListener {
            if (selectedPlayers.size >= 2) {
                val resultIntent = Intent()
                resultIntent.putStringArrayListExtra("selected_player_names", ArrayList(selectedPlayers))
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(this, "Please select at least two players.", Toast.LENGTH_SHORT).show()
            }
        }

        addPlayerFab.setOnClickListener {
            val intent = Intent(this, AddPlayersActivity::class.java)
            startActivity(intent)
        }

        backArrow.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        allPlayers.clear()
        loadAllPlayers()
        playerListAdapter.notifyDataSetChanged()
        updateSelectedPlayersChips()
    }

    private fun loadAllPlayers() {
        val sharedPrefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val json = sharedPrefs.getString(Constants.KEY_PLAYER_NAMES, null)
        if (json != null) {
            val type = object : com.google.gson.reflect.TypeToken<MutableList<String>>() {}.type
            allPlayers.addAll(Gson().fromJson(json, type))
        }
    }

    private fun updateSelectedPlayersChips() {
        selectedPlayersContainer.removeAllViews()
        selectedPlayers.forEach { player ->
            val chipView = LayoutInflater.from(this).inflate(R.layout.chip_player, selectedPlayersContainer, false)
            val playerNameTextView = chipView.findViewById<TextView>(R.id.chipPlayerNameTextView)
            playerNameTextView.text = player
            selectedPlayersContainer.addView(chipView)
        }
    }
}