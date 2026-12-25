package com.amanda.notebook

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PalmRejectionEngineTest {
    @Test fun lonePenIsKept() {
        val e = PalmRejectionEngine()
        e.update(0, 1, 100f, 100f, 11.3f, 0); e.update(0, 1, 130f, 100f, 11.3f, 5); e.resolve(5)
        assertTrue(e.lift(0))
    }
    @Test fun weakContactIsDiscarded() {
        val e = PalmRejectionEngine()
        e.update(0, 1, 100f, 100f, 3.3f, 0)
        assertFalse(e.lift(0))
    }
    @Test fun rightHandPalmBelowPenIsRejected() {
        val e = PalmRejectionEngine()
        e.update(0, 1, 600f, 700f, 11.8f, 0); e.resolve(0)
        e.update(1, 1, 400f, 500f, 11.3f, 10); e.update(1, 1, 430f, 500f, 11.3f, 10); e.resolve(10)
        assertTrue(e.isPalm(0))
        assertTrue(e.lift(1))
    }
    @Test fun leftHandMirrors() {
        val e = PalmRejectionEngine(rightHanded = false)
        e.update(0, 1, 200f, 700f, 11.8f, 0)
        e.update(1, 1, 400f, 500f, 11.3f, 0); e.resolve(0)
        assertTrue(e.isPalm(0))
    }
    @Test fun strayTapIsDiscardedButDotNearWritingStays() {
        val e = PalmRejectionEngine()
        e.update(0, 1, 100f, 100f, 11.3f, 0)
        assertFalse(e.lift(0))
        e.update(0, 1, 100f, 100f, 11.3f, 100); e.update(0, 1, 200f, 110f, 11.3f, 200)
        assertTrue(e.lift(0))
        e.update(0, 1, 120f, 70f, 11.3f, 300)
        assertTrue(e.lift(0))
    }
    @Test fun discardedTapReleasesThePen() {
        val e = PalmRejectionEngine()
        e.update(1, 1, 600f, 500f, 11.3f, 0)
        e.update(0, 1, 100f, 100f, 11.3f, 10); e.resolve(10)
        assertTrue(e.isPalm(1))
        assertFalse(e.lift(0))
        assertFalse(e.isPalm(1))
    }
}
