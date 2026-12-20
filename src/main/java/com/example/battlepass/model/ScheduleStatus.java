package com.example.battlepass.model;

import java.time.Duration;

public record ScheduleStatus(
        State state,
        int currentDay,
        Duration timeRemaining
) {
    public enum State {
        NOT_STARTED,
        ACTIVE,
        ENDED
    }

    public String formattedTimeRemaining() {
        long totalSeconds = Math.max(0L, timeRemaining.getSeconds());
        long days = totalSeconds / 86400;
        long hours = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        return days + "д " + hours + "ч " + minutes + "м";
    }
}
