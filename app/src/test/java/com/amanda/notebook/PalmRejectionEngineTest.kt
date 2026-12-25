package com.amanda.notebook

import org.junit.Assert.assertEquals
import org.junit.Test

class PalmRejectionEngineTest {
    @Test fun largeContactStaysPalm() {
        val e = PalmRejectionEngine(penBaseline = 20f)
        assertEquals(Kind.PALM, e.classify(1, 1, 0f, 0f, 80f).kind)
        assertEquals(Kind.PALM, e.classify(1, 1, 30f, 0f, 20f).kind)
    }
    @Test fun smallMovingContactIsPen() {
        val e = PalmRejectionEngine(penBaseline = 20f)
        e.classify(1, 1, 0f, 0f, 20f)
        assertEquals(Kind.PEN, e.classify(1, 1, 30f, 0f, 20f).kind)
    }
    @Test fun uncalibratedIsUnknown() =
        assertEquals(Kind.UNKNOWN, PalmRejectionEngine().classify(1, 1, 0f, 0f, 50f).kind)
}
