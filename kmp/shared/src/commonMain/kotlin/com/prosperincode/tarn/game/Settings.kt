package com.prosperincode.tarn.game

/** What the player has chosen. Each choice is saved at once. */
class Settings(private val store: Store) {
    var sound: Boolean
        get() = store.get(MUTED) != "1"
        set(on) = store.put(MUTED, if (on) "0" else "1")

    private companion object {
        const val MUTED = "muted"
    }
}
