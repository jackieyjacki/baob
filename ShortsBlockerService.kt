package com.example.shortsblocker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class ShortsBlockerService : AccessibilityService() {

    private data class Target(val pkg: String, val prefKey: String, val viewIds: List<String>, val label: String)

    // 앱 업데이트로 view id가 바뀌면 여기만 고치면 됩니다.
    private val targets = listOf(
        Target(
            "com.instagram.android", "block_reels",
            listOf("clips_viewer_view_pager", "clips_viewer_fragment_container", "clips_video_container"),
            "릴스"
        ),
        Target(
            "com.google.android.youtube", "block_shorts",
            listOf("reel_recycler", "reel_player_page_container", "reel_watch_fragment_root"),
            "쇼츠"
        )
    )

    private var lastBlockedAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        val target = targets.firstOrNull { it.pkg == pkg } ?: return

        val prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
        if (!prefs.getBoolean(target.prefKey, true)) return

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != pkg) return

        val found = target.viewIds.any { id ->
            root.findAccessibilityNodeInfosByViewId("$pkg:id/$id").isNotEmpty()
        }
        if (!found) return

        val now = System.currentTimeMillis()
        if (now - lastBlockedAt < 800) return
        lastBlockedAt = now

        performGlobalAction(GLOBAL_ACTION_BACK)
        Toast.makeText(this, "${target.label} 차단됨", Toast.LENGTH_SHORT).show()
    }

    override fun onInterrupt() {}
}
