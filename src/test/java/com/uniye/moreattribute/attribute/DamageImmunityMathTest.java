package com.uniye.moreattribute.attribute;

public final class DamageImmunityMathTest {
    private DamageImmunityMathTest() {
    }

    public static void main(String[] args) {
        assertEquals(10.0F, DamageImmunityMath.scaleDamage(10.0F, 0.0D), "0% immunity");
        assertEquals(5.0F, DamageImmunityMath.scaleDamage(10.0F, 0.5D), "50% immunity");
        assertEquals(0.0F, DamageImmunityMath.scaleDamage(10.0F, 1.0D), "100% immunity");
        assertEquals(12.5F, DamageImmunityMath.scaleDamage(10.0F, 0.0D, 0.25D), "25% vulnerability");
        assertEquals(2.5F, DamageImmunityMath.scaleDamage(10.0F, 1.0D, 0.25D),
                "vulnerability offsets full immunity");
        assertEquals(7.5F, DamageImmunityMath.scaleDamage(10.0F, 0.5D, 0.25D),
                "vulnerability is additive with immunity");
        assertEquals(0.0D, DamageImmunityMath.clampImmunity(-1.0D), "lower immunity clamp");
        assertEquals(1.0D, DamageImmunityMath.clampImmunity(2.0D), "upper immunity clamp");
        assertEquals(0.0D, DamageImmunityMath.clampVulnerability(-1.0D), "lower vulnerability clamp");
        assertFalse(DamageImmunityMath.grantsImmunity(0.0D), "0% immunity allows damage");
        assertFalse(DamageImmunityMath.grantsImmunity(0.5D), "partial immunity is not boolean immunity");
        assertFalse(DamageImmunityMath.grantsImmunity(0.9999D), "less than full immunity allows damage");
        assertTrue(DamageImmunityMath.grantsImmunity(1.0D), "full attribute immunity");
        assertTrue(DamageImmunityMath.overridesResistance(true, 0.0D), "configured override disables potion immunity");
        assertFalse(DamageImmunityMath.overridesResistance(false, 0.0D), "disabled override keeps potion immunity");
        assertFalse(DamageImmunityMath.overridesResistance(true, 1.0D),
                "full attribute immunity does not need potion override");
        System.out.println("DamageImmunityMathTest: PASS");
    }

    private static void assertEquals(float expected, float actual, String message) {
        if (Math.abs(expected - actual) > 0.0001F) {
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

    private static void assertFalse(boolean value, String message) {
        assertTrue(!value, message);
    }
}
