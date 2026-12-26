package com.prosperincode.tarn

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.prosperincode.tarn.sound.Touch
import com.prosperincode.tarn.sound.Way

/** Plays each touch by name, through the same [Motor] as the game. Only in debug builds. */
class TouchPage : Activity() {
    private val clock = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val motor = Motor(applicationContext)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val edge = (16 * resources.displayMetrics.density).toInt()

        fun text(words: String) = list.addView(TextView(this).apply {
            text = words
            textSize = 16f
            setPadding(edge, edge, edge, edge)
        })

        /** A button that plays [touches] in the beat of the skips. */
        fun row(name: String, vararg touches: Touch) = list.addView(Button(this).apply {
            text = name
            isAllCaps = false
            setOnClickListener {
                clock.removeCallbacksAndMessages(null)
                touches.forEachIndexed { i, t -> clock.postDelayed({ motor.play(t, SystemClock.uptimeMillis()) }, i * 185L) }
            }
        })

        text(
            if (!motor.able) "This phone has no motor." else when (motor.way) {
                Way.BEATS -> "This phone: fine touches."
                Way.READY -> "This phone: Android's ready-made touches. All skips feel the same."
                Way.PULSE -> "This phone: landings only. The other buttons do nothing."
            } + "\nIf you feel nothing at all, look for touch vibration in the phone's settings.",
        )
        row("Pick up", Touch.PICK_UP)
        row("Aim", Touch.AIM)
        row("Skip, the first", Touch.SKIP_1)
        row("Skip, the second", Touch.SKIP_2)
        row("Skip, the third and later", Touch.SKIP_3)
        row("Land, 2 or 3 stones", Touch.LAND_SOFT)
        row("Land, 4 to 6 stones", Touch.LAND)
        row("Land, 7 or more stones", Touch.LAND_DEEP)
        row("Undo", Touch.UNDO)
        row("The sun lifts", Touch.RELEASE)
        text("Whole moves, without the pick-up and the aim before them. The last touch is the landing.")
        row("Three places", Touch.SKIP_1, Touch.SKIP_2, Touch.LAND)
        row("Five places", Touch.SKIP_1, Touch.SKIP_2, Touch.SKIP_3, Touch.SKIP_3, Touch.LAND)
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            addView(list)
        })
    }

    override fun onPause() {
        clock.removeCallbacksAndMessages(null)
        super.onPause()
    }
}
