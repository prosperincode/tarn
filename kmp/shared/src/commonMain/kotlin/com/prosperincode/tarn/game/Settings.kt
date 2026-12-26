package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light

/** What the player has chosen. Each choice is saved at once. */
class Settings(private val store: Store) {
    var sound: Boolean
        get() = store.get(MUTED) != "1"
        set(on) = store.put(MUTED, if (on) "0" else "1")

    /** The lake's light. Whoever has had Moonrise keeps it. */
    var light: Light
        get() = Light.named(store.get(LIGHT))
        set(to) {
            store.put(LIGHT, to.id)
            if (to == Light.MOON) moonrise = true
        }

    /** Moonrise is the player's for good. Whether it can be chosen is for [Offers] to say. */
    var moonrise: Boolean
        get() = store.get(OWN) == "1"
        internal set(on) = store.put(OWN, if (on) "1" else "0")

    init {
        /* in use since before this was written down */
        if (light == Light.MOON && !moonrise) moonrise = true
    }

    private companion object {
        const val MUTED = "muted"
        const val LIGHT = "light"
        const val OWN = "own.moon"
    }
}
