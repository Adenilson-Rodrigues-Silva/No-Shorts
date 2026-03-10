package com.example.noshoorts.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ShortsBlockerService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val prefs = getSharedPreferences("noshorts_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("blocker_enabled", true)) return

        val rootNode = rootInActiveWindow ?: return
        
        // 1. Detect Shorts Tab by ID (more stable) or strict selection
        // The ID "shorts_edit_button" or similar is often used in the tab
        // But we'll look for a node that has the text "Shorts" AND is clickable + selected
        val shortsNodes = rootNode.findAccessibilityNodeInfosByText("Shorts")
        for (node in shortsNodes) {
            if (node.isVisibleToUser) {
                // Check if it's the BOTTOM TAB
                // Bottom tabs usually have a very specific hierarchy or content description
                if (node.isClickable || node.parent?.isClickable == true) {
                    var current: AccessibilityNodeInfo? = node
                    for (i in 0..3) {
                        if (current?.isSelected == true) {
                            // If it's selected, it means the user is ACTUALLY in the Shorts tab
                            Log.d("NoShorts", "Shorts Tab detected as ACTIVE.")
                            performBlock()
                            return
                        }
                        current = current?.parent
                    }
                }
            }
        }

        // 2. Detect Shorts Player (The vertical scroll player)
        // This is triggered when you are ALREADY watching a short.
        // We look for the "Remix" button which ONLY exists in the player.
        val remixNodes = rootNode.findAccessibilityNodeInfosByText("Remix")
        if (remixNodes.any { it.isVisibleToUser }) {
             Log.d("NoShorts", "Shorts Player detected via Remix button.")
             performBlock()
        }
    }

    private fun performBlock() {
        val prefs = getSharedPreferences("noshorts_prefs", Context.MODE_PRIVATE)
        val currentCount = prefs.getInt("shorts_blocked_count", 0)
        prefs.edit().putInt("shorts_blocked_count", currentCount + 1).apply()
        
        // Go back to Home/Feed
        performGlobalAction(GLOBAL_ACTION_BACK)
    }

    override fun onInterrupt() {}
}