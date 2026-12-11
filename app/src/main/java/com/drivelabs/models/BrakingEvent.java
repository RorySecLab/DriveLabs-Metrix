package com.drivelabs.models;

public class BrakingEvent {

    private final int eventNumber;
    private final double startTime;
    private final double duration;
    private final double startSpeed;
    private final double endSpeed;
    private final double speedLost;
    private final double averageDeceleration;

    public BrakingEvent(
        int eventNumber,
        double startTime,
        double duration,
        double startSpeed,
        double endSpeed,
        double speedLost,
        double averageDeceleration
    ) {
        this.eventNumber = eventNumber;
        this.startTime = startTime;
        this.duration = duration;
        this.startSpeed = startSpeed;
        this.endSpeed = endSpeed;
        this.speedLost = speedLost;
        this.averageDeceleration = averageDeceleration;
    }

    public int getEventNumber() { return eventNumber; }
    public double getStartTime() { return startTime; }
    public double getDuration() { return duration; }
    public double getStartSpeed() { return startSpeed; }
    public double getEndSpeed() { return endSpeed; }
    public double getSpeedLost() { return speedLost; }
    public double getAverageDeceleration() { return averageDeceleration; }
}
