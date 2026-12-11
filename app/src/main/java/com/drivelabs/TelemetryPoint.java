package com.drivelabs;

public class TelemetryPoint {

    private final double distance;
    private final double brake;

    public TelemetryPoint(double distance, double brake) {
        this.distance = distance;
        this.brake = brake;
    }

    public double getDistance() {
        return distance;
    }

    public double getBrake() {
        return brake;
    }
}