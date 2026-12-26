package com.prosperincode.tarn.game

/** Small named pieces of text that outlive the app. */
interface Store {
    fun get(key: String): String?
    fun put(key: String, value: String)

    /** Every name in use. Only asked for when the boards sheet opens, and when an ad may be due. */
    fun keys(): Set<String>
}
