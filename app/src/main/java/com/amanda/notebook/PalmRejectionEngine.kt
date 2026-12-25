package com.amanda.notebook

import kotlin.math.hypot
import kotlin.math.max

enum class Kind { PEN, PALM, FINGER, UNKNOWN }
data class Verdict(val kind: Kind, val confidence: Float, val reason: String)

/** Classifies each pointer. Thresholds are relative to the pen size measured on this device. */
class PalmRejectionEngine(var penBaseline: Float = 0f, var sensitivity: Float = 1f) {
    private class Track(val x: Float, val y: Float) { var major = 0f; var travel = 0f; var palm: Verdict? = null }
    private val tracks = HashMap<Int, Track>()

    fun calibrate(major: Float) {
        if (major > 0) penBaseline = if (penBaseline == 0f) major else penBaseline * 0.95f + major * 0.05f
    }

    fun classify(id: Int, tool: Int, x: Float, y: Float, major: Float, canceled: Boolean = false): Verdict {
        val t = tracks.getOrPut(id) { Track(x, y) }
        t.major = max(t.major, major)
        t.travel = max(t.travel, hypot(x - t.x, y - t.y))
        t.palm?.let { return it }
        val ratio = if (penBaseline > 0) t.major / penBaseline else 0f
        val v = when {
            canceled -> Verdict(Kind.PALM, 1f, "cancelado pelo Android")
            tool == 5 -> Verdict(Kind.PALM, 1f, "TOOL_TYPE_PALM")
            tool == 2 || tool == 4 -> Verdict(Kind.PEN, 1f, "stylus nativa")
            t.major <= 0 -> Verdict(Kind.UNKNOWN, 0f, "sem dado de área")
            penBaseline == 0f -> Verdict(Kind.UNKNOWN, 0f, "sem calibração")
            ratio > 2f / sensitivity -> Verdict(Kind.PALM, 0.8f, "área ${"%.1f".format(ratio)}x da caneta")
            ratio <= 1.4f && t.travel > 8 -> Verdict(Kind.PEN, 0.7f, "área pequena em movimento")
            else -> Verdict(Kind.UNKNOWN, 0.3f, "aguardando movimento")
        }
        if (v.kind == Kind.PALM) t.palm = v
        return v
    }

    fun end(id: Int) { tracks.remove(id) }
    fun reset() = tracks.clear()
}
