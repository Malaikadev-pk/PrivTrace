package com.privtrace.core;

/** An exposure alert. Risk = contact duration x 1.5 (as defined in the proposal). */
public record ExposureAlert(String deviceId, int minutes, double risk) implements Comparable<ExposureAlert> {

    public static ExposureAlert of(String deviceId, int minutes) {
        return new ExposureAlert(deviceId, minutes, minutes * 1.5);
    }

    public String level() {
        if (risk >= 45) return "HIGH";
        if (risk >= 22.5) return "MEDIUM";
        return "LOW";
    }

    @Override
    public int compareTo(ExposureAlert o) {
        int c = Double.compare(risk, o.risk);
        return c != 0 ? c : deviceId.compareTo(o.deviceId);
    }
}
