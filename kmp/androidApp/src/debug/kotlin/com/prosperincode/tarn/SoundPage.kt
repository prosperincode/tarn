package com.prosperincode.tarn

import android.app.Activity
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import com.prosperincode.tarn.sound.Score
import com.prosperincode.tarn.sound.Trial

/** The switches of the trial sounds, and a few moments of play to hear them with, through the same [Speaker] as the game. Only in debug builds. */
class SoundPage : Activity() {
    private val clock = Handler(Looper.getMainLooper())
    private val door = Handler(Looper.getMainLooper())
    private lateinit var speaker: Speaker
    private lateinit var score: Score
    private var shown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        speaker = Speaker(applicationContext)
        speaker.sound(true)
        score = Score(speaker).apply { board() }
        val kept = TrialApp.trials(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val edge = (16 * resources.displayMetrics.density).toInt()

        fun text(words: String) = list.addView(TextView(this).apply {
            text = words
            textSize = 16f
            setPadding(edge, edge, edge, edge)
        })

        fun switch(name: String, key: String, set: (Boolean) -> Unit) = list.addView(Switch(this).apply {
            text = name
            textSize = 16f
            setPadding(edge, edge, edge, edge)
            isChecked = kept.getBoolean(key, false)
            setOnCheckedChangeListener { _, on ->
                set(on)
                kept.edit().putBoolean(key, on).apply()
            }
        })

        /** A button that plays what happens at each of these moments, in milliseconds. */
        fun row(name: String, vararg moments: Pair<Long, Score.() -> Unit>) = list.addView(Button(this).apply {
            text = name
            isAllCaps = false
            setOnClickListener {
                clock.removeCallbacksAndMessages(null)
                score.board()
                for ((at, what) in moments) clock.postDelayed({ score.what() }, at)
            }
        })

        text("Three trials. With all of them off, the game sounds as it does now. They hold in the game too, until you change them here.")
        switch("Water under the board, a little louder after a big landing", TrialApp.WATER) { Trial.Switches.water = it }
        switch("The drone also an octave higher, for small speakers", TrialApp.DRONE) { Trial.Switches.drone = it }
        switch("The refused tone also an octave higher, for small speakers", TrialApp.REFUSED) { Trial.Switches.refused = it }
        text("The drone goes on under this page. Water and octave take four seconds to come, as the drone does.")
        row("Refused", 0L to { refuse() })
        row("One place, making 2 stones", 0L to { press(1) }, 300L to { land(2) })
        row("Three places, making 5 stones", 0L to { press(3) }, 300L to { skip(3, 1, true) }, 485L to { skip(3, 2, true) }, 670L to { land(5) })
        row("Making 12 stones", 0L to { land(12) })
        row("The aim, and one undo", 0L to { aim() }, 700L to { undo() })
        row("The end of a board", 0L to { hush() }, 450L to { release(listOf(10, 8, 6, 4, 2)) }, 14000L to { board() })
        setContentView(ScrollView(this).apply {
            fitsSystemWindows = true
            addView(list)
        })
    }

    /* Straight from the game to this page, or back, the one would hear the other's last moment of sound, take it for music of another app
       and leave out the drone. So this page waits before it begins, and does not let go before it is silent */
    override fun onResume() {
        super.onResume()
        door.postDelayed({
            speaker.show()
            shown = true
        }, LAST_MOMENT)
    }

    override fun onPause() {
        clock.removeCallbacksAndMessages(null)
        door.removeCallbacksAndMessages(null)
        if (shown) {
            speaker.hide()
            SystemClock.sleep(LAST_MOMENT)
        }
        shown = false
        /* the end of a board may have been cut short */
        score.board()
        super.onPause()
    }

    override fun onDestroy() {
        speaker.release()
        super.onDestroy()
    }

    private companion object {
        /** In milliseconds. */
        const val LAST_MOMENT = 400L
    }
}
