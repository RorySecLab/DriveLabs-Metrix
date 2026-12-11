package com.drivelabs.calculations;

public class BrakingCalculator {

    public static double calculateSpeedLost(
        double startSpeed,
        double endSpeed
    ) {
        return startSpeed - endSpeed;
    }

    public static double calculateAverageDeceleration(
        double startSpeed,
        double endSpeed,
        double duration
    ) {

        if (duration <= 0) {
            throw new IllegalArgumentException(
                "Duration must be greater than zero."
            );
        }

        double startSpeedMs = startSpeed / 3.6;
        double endSpeedMs = endSpeed / 3.6;

        return (startSpeedMs - endSpeedMs) / duration;
    }
}