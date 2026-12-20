package com.example.battlepass.service;

import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.model.ScheduleStatus;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

public final class ScheduleCalculator {

    private ScheduleCalculator() {
    }

    public static ScheduleStatus evaluate(OffsetDateTime startTime, Instant now) {
        Instant startInstant = startTime.toInstant();
        if (now.isBefore(startInstant)) {
            return new ScheduleStatus(ScheduleStatus.State.NOT_STARTED, 0, Duration.between(now, startInstant));
        }

        Duration elapsed = Duration.between(startInstant, now);
        long dayIndex = (elapsed.toSeconds() / 86400L) + 1L;
        Instant seasonEnd = startInstant.plus(Duration.ofDays(BattlePassConfig.TOTAL_DAYS));

        if (dayIndex > BattlePassConfig.TOTAL_DAYS) {
            return new ScheduleStatus(ScheduleStatus.State.ENDED, BattlePassConfig.TOTAL_DAYS, Duration.ZERO);
        }

        Duration remaining = Duration.between(now, seasonEnd);
        if (remaining.isNegative()) {
            remaining = Duration.ZERO;
        }
        return new ScheduleStatus(ScheduleStatus.State.ACTIVE, (int) dayIndex, remaining);
    }
}
