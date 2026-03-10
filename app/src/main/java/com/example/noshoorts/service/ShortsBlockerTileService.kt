package com.example.noshoorts.service

import android.content.Context
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class ShortsBlockerTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val prefs = getSharedPreferences("noshorts_prefs", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("blocker_enabled", true)
        
        // Toggle state
        prefs.edit().putBoolean("blocker_enabled", !isEnabled).apply()
        
        updateTile()
    }

    private fun updateTile() {
        val prefs = getSharedPreferences("noshorts_prefs", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("blocker_enabled", true)
        
        val tile = qsTile ?: return
        tile.state = if (isEnabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = "NoShorts"
        tile.updateTile()
    }
}