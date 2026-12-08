package com.privtrace.core;

/** One published public-health report: the private real count and the noisy public count. */
public record Release(int index, long real, long noisy, double epsilon) {}
