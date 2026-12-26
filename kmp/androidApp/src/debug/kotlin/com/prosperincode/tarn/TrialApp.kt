package com.prosperincode.tarn

import android.app.Application
import android.content.Context
import com.prosperincode.tarn.sound.Trial

/** Gives the game's speaker the trial sounds of task 016, in debug builds only. Their switches are kept, and all are off at first. */
class TrialApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val kept = trials(this)
        Trial.Switches.water = kept.getBoolean(WATER, false)
        Trial.Switches.drone = kept.getBoolean(DRONE, false)
        Trial.Switches.refused = kept.getBoolean(REFUSED, false)
        /* read together with the game's own sounds, before anything plays */
        Speaker.layer = { context, rate -> Trial(Trial.read { name -> context.assets.open("trial/$name").use { it.readBytes() } }, rate) }
    }

    companion object {
        const val WATER = "water"
        const val DRONE = "drone"
        const val REFUSED = "refused"

        fun trials(context: Context) = context.getSharedPreferences("trials", Context.MODE_PRIVATE)
    }
}
