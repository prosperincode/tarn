package com.prosperincode.tarn.game

import com.prosperincode.tarn.picture.Light

/** What the player has chosen. Each choice is saved at once. */
class Settings(private val store: Store) {
    var sound: Boolean
        get() = store.get(MUTED) != "1"
        set(on) = store.put(MUTED, if (on) "0" else "1")

    /** The lake's light. Both are free to choose at any time. */
    var light: Light
        get() = Light.named(store.get(LIGHT))
        set(to) = store.put(LIGHT, to.id)

    private companion object {
        const val MUTED = "muted"
        const val LIGHT = "light"
    }
}
