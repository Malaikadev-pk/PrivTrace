package com.privtrace.privacy;

import java.security.SecureRandom;

/** Laplacian differential-privacy engine for count queries (sensitivity = 1). */
public class LaplaceMechanism {
    public static final double SENSITIVITY = 1.0;
    private final SecureRandom rng = new SecureRandom();
    private double epsilonSpent;

    /** Draws from Laplace(0, scale) using inverse-CDF sampling. */
    public double sample(double scale) {
        double u = rng.nextDouble() - 0.5;
        if (Math.abs(u) >= 0.5) u = 0.4999999999;
        return -scale * Math.signum(u) * Math.log(1.0 - 2.0 * Math.abs(u));
    }

    /** Returns count + Laplace(sensitivity/epsilon) noise, rounded and clamped at 0. */
    public long privatize(long trueCount, double epsilon) {
        if (epsilon <= 0) throw new IllegalArgumentException("Epsilon must be positive.");
        double noisy = trueCount + sample(SENSITIVITY / epsilon);
        epsilonSpent += epsilon;
        return Math.max(0, Math.round(noisy));
    }

    public double expectedError(double epsilon) { return SENSITIVITY / epsilon; }
    public double epsilonSpent() { return epsilonSpent; }
    public void resetBudget() { epsilonSpent = 0; }
}
