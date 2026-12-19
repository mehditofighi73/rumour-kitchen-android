package com.example.lib

/**
 * Deterministic seeded PRNG implementing mulberry32 for reproducible rounds.
 */
class SeededRng(seed: Long) {
    private var state: UInt = seed.toUInt()

    fun nextFloat(): Float {
        state = state + 0x6D2B79F5u
        var t = state
        t = (t xor (t shr 15)) * (t or 1u)
        t = t xor (t + ((t xor (t shr 7)) * (t or 61u)))
        val out = t xor (t shr 14)
        return out.toFloat() / 4294967296f
    }

    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        return (nextFloat() * bound).toInt().coerceIn(0, bound - 1)
    }

    fun <T> pick(items: List<T>): T {
        require(items.isNotEmpty()) { "Cannot pick from empty list" }
        return items[nextInt(items.size)]
    }

    fun <T> shuffle(items: List<T>): List<T> {
        val list = items.toMutableList()
        for (i in list.size - 1 downTo 1) {
            val j = nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
        return list
    }

    fun <T> pickDistinct(items: List<T>, count: Int): List<T> {
        return shuffle(items).take(count.coerceAtMost(items.size))
    }
}
