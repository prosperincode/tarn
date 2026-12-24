package com.prosperincode.tarn.game

/** Small named pieces of text that outlive the app. */
interface Store {
    fun get(key: String): String?
    fun put(key: String, value: String)
}
