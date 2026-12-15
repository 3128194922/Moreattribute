package com.uniye.moreattribute.attribute;

public final class DamageImmunityMath {
    private DamageImmunityMath() {
    }

    public static double clampImmunity(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }

    public static double clampVulnerability(double value) {
        return Math.max(0.0D, value);
    }

    public static boolean grantsImmunity(double immunity) {
        return Double.compare(clampImmunity(immunity), 1.0D) == 0;
    }

    public static boolean overridesResistance(boolean overrideEnabled, double immunity) {
        return overrideEnabled && !grantsImmunity(immunity);
    }

    public static double damageMultiplier(double immunity, double vulnerability) {
        double clampedImmunity = clampImmunity(immunity);
        double clampedVulnerability = clampVulnerability(vulnerability);
        return Math.max(0.0D, 1.0D - clampedImmunity + clampedVulnerability);
    }

    public static float scaleDamage(float amount, double immunity) {
        return scaleDamage(amount, immunity, 0.0D);
    }

    public static float scaleDamage(float amount, double immunity, double vulnerability) {
        if (amount <= 0.0F) {
            return amount;
        }
        return (float) (amount * damageMultiplier(immunity, vulnerability));
    }
}
