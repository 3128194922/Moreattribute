package com.uniye.moreattribute.attribute;

public final class FrostTickAccumulatorTest {
    private FrostTickAccumulatorTest() {
    }

    public static void main(String[] args) {
        FrostTickAccumulator fullImmunity = new FrostTickAccumulator();
        for (int i = 0; i < 100; i++) {
            assertEquals(0, fullImmunity.scaleGain(1, 1.0D), "full immunity grants no ticks");
        }

        FrostTickAccumulator halfImmunity = new FrostTickAccumulator();
        int totalHalfGain = 0;
        for (int i = 0; i < 280; i++) {
            int gain = halfImmunity.scaleGain(1, 0.5D);
            assertTrue(gain == 0 || gain == 1, "half immunity gains at most one tick per step");
            if (i % 2 == 0) {
                assertEquals(0, gain, "half immunity grants 0 on odd powder-snow ticks");
            } else {
                assertEquals(1, gain, "half immunity grants 1 on even powder-snow ticks");
            }
            totalHalfGain += gain;
        }
        assertEquals(140, totalHalfGain, "half immunity accumulates 140 ticks in 280 ticks");
        assertEquals(0.0D, halfImmunity.fractionalProgress(), "half immunity has no remainder");

        FrostTickAccumulator partialImmunity = new FrostTickAccumulator();
        int[] expectedGains = {0, 1, 1, 1};
        for (int expected : expectedGains) {
            assertEquals(expected, partialImmunity.scaleGain(1, 0.25D), "25% immunity keeps fractional progress");
        }
        assertEquals(0.0D, partialImmunity.fractionalProgress(), "25% immunity remainder is preserved");

        FrostTickAccumulator noImmunity = new FrostTickAccumulator();
        assertEquals(1, noImmunity.scaleGain(1, 0.0D), "zero immunity keeps vanilla gain");

        FrostTickAccumulator clampedLow = new FrostTickAccumulator();
        assertEquals(1, clampedLow.scaleGain(1, -1.0D), "negative immunity clamps to zero");

        FrostTickAccumulator clampedHigh = new FrostTickAccumulator();
        assertEquals(0, clampedHigh.scaleGain(1, 2.0D), "immunity above one clamps to one");

        FrostTickAccumulator noGain = new FrostTickAccumulator();
        noGain.scaleGain(1, 0.5D);
        assertEquals(0, noGain.scaleGain(0, 0.0D), "zero requested gain grants nothing");
        assertEquals(0.5D, noGain.fractionalProgress(), "zero requested gain keeps progress");

        noGain.reset();
        assertEquals(0.0D, noGain.fractionalProgress(), "reset clears fractional progress");
        assertEquals(0, noGain.scaleGain(1, 0.5D), "reset restarts accumulation from zero");
        assertEquals(1, noGain.scaleGain(1, 0.5D), "second tick after reset grants one");

        FrostTickAccumulator rounding = new FrostTickAccumulator();
        int roundingGain = 0;
        for (int i = 0; i < 10; i++) {
            roundingGain += rounding.scaleGain(1, 0.1D);
        }
        assertEquals(9, roundingGain, "floating-point boundary still accumulates 9 ticks in 10");

        FrostTickAccumulator nearZero = new FrostTickAccumulator();
        for (int i = 0; i < 100; i++) {
            int gain = nearZero.scaleGain(1, 0.0000000001D);
            assertTrue(gain <= 1, "scaled gain never exceeds requested gain");
            assertTrue(nearZero.fractionalProgress() < 1.0D, "fractional progress stays below one");
        }

        System.out.println("FrostTickAccumulatorTest: PASS");
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.0000001D) {
            throw new AssertionError(message + ": expected " + expected + ", got " + actual);
        }
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }
}
