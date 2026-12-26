package com.amanda.notebook

import org.junit.Assert.assertEquals
import org.junit.Test

class WritingTestCountersTest {
    private val counters = WritingTestCounters()

    @Test fun restingHandDoesNotCountAndPenIdCanBeReused() {
        counters.start(7, 840f, 1000)
        repeat(10) {
            counters.start(3, 230f, 1000)
            counters.finish(3, ContactResult.KEPT)
        }
        counters.finish(7, ContactResult.PALM)
        assertEquals(10, counters.starts)
        assertEquals(10, counters.count(ContactResult.KEPT))
        assertEquals(0, counters.count(ContactResult.PALM))
    }

    @Test fun handAloneDoesNotInventPenAttempts() {
        counters.start(2, 620f, 1000)
        counters.block(2)
        assertEquals(0, counters.starts)
        assertEquals(0, counters.blocked)
    }

    @Test fun classificationUsesTheStartPositionAndOnlyOneOutcomePerId() {
        counters.start(1, 300f, 1000)
        counters.start(2, 320f, 1000)
        counters.block(1)
        counters.finish(1, ContactResult.MISSING)
        counters.finish(2, ContactResult.CANCELED)
        assertEquals(2, counters.starts)
        assertEquals(1, counters.blocked)
        assertEquals(1, counters.count(ContactResult.CANCELED))
        assertEquals(0, counters.count(ContactResult.MISSING))
    }

    @Test fun handleAndInterruptedTouchesAreAccountedFor() {
        counters.start(0, 120f, 1000)
        counters.start(3, 150f, 1000)
        counters.blockAll()
        counters.start(1, 250f, 1000)
        counters.interrupt()
        assertEquals(2, counters.blocked)
        assertEquals(1, counters.count(ContactResult.CANCELED))
        counters.reset()
        assertEquals(0, counters.starts)
        assertEquals(0, counters.blocked)
        assertEquals(0, counters.count(ContactResult.CANCELED))
    }

    @Test fun engineReportsWhyInkWasDropped() {
        val engine = PalmRejectionEngine()
        fun touch(id: Int, major: Float, x: Float = 100f) {
            engine.update(id, 1, x, 200f, major, 0)
        }
        touch(0, 3f)
        assertEquals(ContactResult.WEAK, engine.finish(0))
        touch(0, 11f)
        assertEquals(ContactResult.STRAY_TAP, engine.finish(0))
        touch(0, 11f)
        assertEquals(ContactResult.CANCELED, engine.finish(0, canceled = true))
        touch(1, 11f, 500f)
        touch(0, 11f)
        touch(0, 11f, 160f)
        engine.resolve(5)
        assertEquals(ContactResult.PALM, engine.finish(1))
        assertEquals(ContactResult.KEPT, engine.finish(0))
        assertEquals(ContactResult.MISSING, engine.finish(0))
    }
}
