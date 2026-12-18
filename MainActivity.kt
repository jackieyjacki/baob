package com.example.shortsblocker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    companion object { const val PREFS = "prefs" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val pad = (24 * resources.displayMetrics.density).toInt()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            gravity = Gravity.TOP
        }

        layout.addView(TextView(this).apply {
            text = "릴스/쇼츠가 열리면 자동으로 뒤로 가기를 눌러 차단합니다.\n먼저 아래 버튼으로 접근성 서비스를 켜 주세요."
            textSize = 16f
        })

        layout.addView(Button(this).apply {
            text = "접근성 설정 열기"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })

        fun toggle(label: String, key: String) = Switch(this).apply {
            text = label
            textSize = 18f
            isChecked = prefs.getBoolean(key, true)
            setPadding(0, pad, 0, 0)
            setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean(key, on).apply() }
        }

        layout.addView(toggle("인스타그램 릴스 차단", "block_reels"))
        layout.addView(toggle("유튜브 쇼츠 차단", "block_shorts"))

        setContentView(layout)
    }
}
