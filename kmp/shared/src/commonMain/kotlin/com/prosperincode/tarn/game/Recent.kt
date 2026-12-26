package com.prosperincode.tarn.game

/** Remembers the last [limit] things that were used, and forgets the one that has not been used for longest. */
class Recent<K, V : Any>(private val limit: Int) {
    /* keeps the order in which things were put in */
    private val kept = LinkedHashMap<K, V>()

    val size: Int get() = kept.size

    operator fun get(key: K): V? = kept.remove(key)?.also { kept[key] = it }

    operator fun set(key: K, value: V) {
        kept.remove(key)
        kept[key] = value
        if (kept.size > limit) kept.remove(kept.keys.first())
    }
}
