package com.amanda.notebook

import kotlin.math.hypot
import kotlin.math.max

/**
 * For capacitive pens reported as fingers (measured on Lenovo TB311FU: pressure always 1,
 * orientation 0, area saturating at ~11.8px for pen and hand alike).
 * 1. Contacts that never reach 62% of the pen area are discarded on lift.
 * 2. Among simultaneous contacts, the pen is the one furthest up and towards the writing side.
 */
class PalmRejectionEngine(var penBaseline: Float = 11.3f, var rightHanded: Boolean = true) {
    private class Contact(val x0: Float, val y0: Float, val t0: Long, val stylus: Boolean) {
        var x = x0; var y = y0; var t = t0; var left = x0; var top = y0; var right = x0; var bottom = y0; var major = 0f; var travel = 0f; var system = false
        var by: Contact? = null // the contact that currently beats this one
        val palm get() = system || by != null
    }
    private val live = HashMap<Int, Contact>()

    fun update(id: Int, tool: Int, x: Float, y: Float, major: Float, time: Long) {
        val c = live.getOrPut(id) { Contact(x, y, time, tool == 2 || tool == 4) }
        c.x = x; c.y = y; c.t = time
        c.left = minOf(c.left, x); c.right = maxOf(c.right, x); c.top = minOf(c.top, y); c.bottom = maxOf(c.bottom, y)
        c.major = max(c.major, major)
        c.travel = max(c.travel, hypot(x - c.x0, y - c.y0))
        if (tool == 5) c.system = true
    }

    private fun confirmed(c: Contact) = c.stylus || c.major >= penBaseline * 0.62f
    private fun score(c: Contact) = (if (rightHanded) c.x else -c.x) + c.y

    /** Call once after updating every pointer of an event. */
    fun resolve(now: Long) {
        val rivals = live.values.filter { !it.palm && confirmed(it) }
        if (rivals.size < 2) return
        // a hand resting still cannot win over a moving contact
        val moving = rivals.filter { now - it.t0 < 700 || it.travel > 15 }
        val winner = rivals.firstOrNull { it.stylus }
            ?: moving.ifEmpty { rivals }.minByOrNull { score(it) } ?: return
        rivals.filter { it !== winner }.forEach { loser ->
            live.values.forEach { if (it.by === loser) it.by = winner }
            loser.by = winner
        }
    }

    fun isPalm(id: Int) = live[id]?.palm == true

    // bounding boxes of the latest accepted strokes: left, top, right, bottom
    private val recent = ArrayDeque<FloatArray>()

    /**
     * Removes the contact; false means its stroke must be discarded.
     * With ink = true, also drops taps far from any writing (dots of the hand).
     */
    fun lift(id: Int, canceled: Boolean = false, ink: Boolean = true): Boolean {
        val c = live.remove(id) ?: return false
        val kept = accept(c, canceled, ink)
        // only a mark that was really written may keep blocking other contacts
        if (!kept) live.values.forEach { if (it.by === c) it.by = null }
        return kept
    }

    private fun accept(c: Contact, canceled: Boolean, ink: Boolean): Boolean {
        if (canceled || c.palm || !confirmed(c)) return false
        if (!ink) return true
        val strayTap = c.travel < 6 && recent.none {
            c.x > it[0] - 80 && c.x < it[2] + 80 && c.y > it[1] - 80 && c.y < it[3] + 80
        }
        if (strayTap) return false
        recent.addLast(floatArrayOf(c.left, c.top, c.right, c.bottom))
        if (recent.size > 30) recent.removeFirst()
        return true
    }

    /** Screen coordinates changed (rotation): old writing positions no longer apply. */
    fun forget() = recent.clear()

    fun reset() = live.clear()
}
