package com.uniye.moreattribute.attribute;

public final class FrostTickAccumulator {
    private static final double ROUNDING_EPSILON = 1.0E-9D;

    private double fractionalProgress;

    public int scaleGain(int requestedGain, double frostImmunity) {
        if (requestedGain <= 0) {
            return 0;
        }

        double immunity = DamageImmunityMath.clampImmunity(frostImmunity);
        if (immunity <= 0.0D) {
            fractionalProgress = 0.0D;
            return requestedGain;
        }
        if (immunity >= 1.0D) {
            fractionalProgress = 0.0D;
            return 0;
        }

        double accumulated = fractionalProgress + requestedGain * (1.0D - immunity);
        int gained = Math.min(requestedGain, (int) Math.floor(accumulated + ROUNDING_EPSILON));
        fractionalProgress = Math.max(0.0D, accumulated - gained);
        if (fractionalProgress >= 1.0D) {
            fractionalProgress -= 1.0D;
        }
        return gained;
    }

    public void reset() {
        fractionalProgress = 0.0D;
    }

    public double fractionalProgress() {
        return fractionalProgress;
    }
}
