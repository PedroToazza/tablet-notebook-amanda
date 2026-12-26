package com.amanda.notebook

/** Only a DOWN inside the band counts. Pointer IDs may be reused while the hand stays down. */
class WritingTestCounters {
    companion object {
        const val TOP = 0.08f
        const val BOTTOM = 0.50f
    }

    private val active = mutableSetOf<Int>()
    private val outcomes = IntArray(ContactResult.entries.size)
    var starts = 0
        private set
    var blocked = 0
        private set

    fun count(result: ContactResult) = outcomes[result.ordinal]

    fun start(id: Int, y: Float, height: Int): Boolean {
        if (y !in TOP * height..BOTTOM * height || !active.add(id)) return false
        starts++
        return true
    }

    fun block(id: Int) {
        if (active.remove(id)) blocked++
    }

    fun blockAll() {
        blocked += active.size
        active.clear()
    }

    fun finish(id: Int, result: ContactResult) {
        if (active.remove(id)) outcomes[result.ordinal]++
    }

    fun interrupt() {
        outcomes[ContactResult.CANCELED.ordinal] += active.size
        active.clear()
    }

    fun reset() {
        active.clear()
        outcomes.fill(0)
        starts = 0
        blocked = 0
    }
}
