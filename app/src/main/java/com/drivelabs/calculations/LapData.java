package com.drivelabs.calculations;

public class LapData {

    private final int lapNumber;
    private final double lapTime;

    public LapData(int lapNumber, double lapTime) {
        this.lapNumber = lapNumber;
        this.lapTime = lapTime;
    }

    public int getLapNumber() {
        return lapNumber;
    }

    public double getLapTime() {
        return lapTime;
    }

    @Override
    public String toString() {
        int minutes = (int) (lapTime / 60);
        double seconds = lapTime % 60;

        return String.format(
            "Lap %d - %d:%06.3f",
            lapNumber,
            minutes,
            seconds
        );
    }
}