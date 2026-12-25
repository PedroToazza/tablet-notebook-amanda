package com.amanda.notebook

import kotlin.math.hypot
import kotlin.math.max

/**
 * For capacitive pens reported as fingers (measured on Lenovo TB311FU: pressure always 1,
 * orientation 0, area saturating at ~11.8px for pen and hand alike).
 * 1. Contacts that never reach 75% of the pen area are discarded on lift.
 * 2. Among simultaneous contacts, the pen is the one furthest up and towards the writing side.
 */
class PalmRejectionEngine(var penBaseline: Float = 11.3f, var rightHanded: Boolean = true) {
    private class Contact(val x0: Float, val y0: Float, val t0: Long, val stylus: Boolean) {
        var x = x0; var y = y0; var t = t0; var major = 0f; var travel = 0f; var palm = false
    }
    private val live = HashMap<Int, Contact>()

    fun update(id: Int, tool: Int, x: Float, y: Float, major: Float, time: Long) {
        val c = live.getOrPut(id) { Contact(x, y, time, tool == 2 || tool == 4) }
        c.x = x; c.y = y; c.t = time
        c.major = max(c.major, major)
        c.travel = max(c.travel, hypot(x - c.x0, y - c.y0))
        if (tool == 5) c.palm = true
    }

    private fun confirmed(c: Contact) = c.stylus || c.major >= penBaseline * 0.75f
    private fun score(c: Contact) = (if (rightHanded) c.x else -c.x) + c.y

    /** Call once after updating every pointer of an event. */
    fun resolve(now: Long) {
        val rivals = live.values.filter { !it.palm && confirmed(it) }
        if (rivals.size < 2) return
        // a hand resting still cannot win over a moving contact
        val moving = rivals.filter { now - it.t0 < 700 || it.travel > 15 }
        val winner = rivals.firstOrNull { it.stylus }
            ?: moving.ifEmpty { rivals }.minByOrNull { score(it) } ?: return
        rivals.forEach { if (it !== winner) it.palm = true }
    }

    fun isPalm(id: Int) = live[id]?.palm == true

    /** Removes the contact; false means its stroke must be discarded. */
    fun lift(id: Int, canceled: Boolean = false): Boolean {
        val c = live.remove(id) ?: return false
        return !canceled && !c.palm && confirmed(c)
    }

    fun reset() = live.clear()
}
